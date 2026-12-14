package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import com.etudiantsdroitmaroc.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * مشاهدات ومدة الفيديوهات من YouTube Data API v3 (videos.list).
 *
 * - الكاش: كل فيديو كيتخزن محليا مع وقت الجلب، وصلاحيتو 3 سوايع. حلة الفيديوهات
 *   كتقرا من الكاش أولا، والسيرفر كيتضرب غير إلا فات الوقت ولا كانت شي وحدة ناقصة.
 * - كل نداء كياخد حتى 50 معرّف = 1 وحدة من الكوتا (10,000 فالنهار)، فحتى 3 سوايع
 *   كافية باش الاستعمال يبقى فالعشرات.
 * - بلا مفتاح (BuildConfig.YOUTUBE_API_KEY فارغ) كترجع الخريطة فارغة، والبطاقة كتبقى
 *   بالعمر بلا مشاهدات: ما كنخترعوش أرقام.
 */
object YouTubeStats {

    data class Stats(val views: Long, val durationSeconds: Long, val publishedAt: Long)

    private const val PREFS = "youtube_stats"
    private const val TTL_MS = 3 * 60 * 60 * 1000L
    private const val BATCH = 50

    /** SHA-1 ديال شهادة التوقيع ديال الإصدار (بلا نقطتين، بحال ما كتطلبها Google) */
    private const val ANDROID_CERT_SHA1 = "79D427AA1BC607E75AFF5B7D84A9CD5818868954"

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun key(id: String) = "s_$id"

    /** الكاش المحلي: غير اللي مازال صالح */
    fun cached(context: Context, ids: List<String>): Map<String, Stats> {
        val p = prefs(context)
        val now = System.currentTimeMillis()
        val out = mutableMapOf<String, Stats>()
        ids.forEach { id ->
            val raw = p.getString(key(id), null) ?: return@forEach
            val cachedAt = p.getLong("t_$id", 0L)
            if (now - cachedAt > TTL_MS) return@forEach
            parse(raw)?.let { out[id] = it }
        }
        return out
    }

    /** الكاش أولا، ومن بعد السيرفر لللي ناقص (ولا للكل إلا force) */
    suspend fun load(context: Context, ids: List<String>, force: Boolean = false): Map<String, Stats> {
        if (ids.isEmpty()) return emptyMap()
        val unique = ids.filter { it.isNotBlank() }.distinct()
        val cachedMap = cached(context, unique)
        val result = cachedMap.toMutableMap()
        val missing = if (force) unique else unique.filter { !result.containsKey(it) }
        if (missing.isEmpty()) return result
        if (BuildConfig.YOUTUBE_API_KEY.isBlank()) return result

        withContext(Dispatchers.IO) {
            missing.chunked(BATCH).forEach { batch ->
                try {
                    val url = "https://www.googleapis.com/youtube/v3/videos" +
                        "?part=statistics,contentDetails,snippet" +
                        "&id=" + batch.joinToString(",") +
                        "&key=" + BuildConfig.YOUTUBE_API_KEY
                    // مفتاح مقيّد على تطبيق أندرويد: Google كتتحقق من اسم الحزمة وبصمة الشهادة
                    // من هاد الجوج headers. بلاها السيرفر كيرفض النداء (403).
                    val request = Request.Builder()
                        .url(url)
                        .header("X-Android-Package", BuildConfig.APPLICATION_ID)
                        .header("X-Android-Cert", ANDROID_CERT_SHA1)
                        .build()
                    client.newCall(request).execute().use { response ->
                        val body = response.body?.string() ?: return@use
                        if (!response.isSuccessful) {
                            android.util.Log.w("EDM", "youtube stats http ${response.code}")
                            return@use
                        }
                        val items = JSONObject(body).optJSONArray("items") ?: return@use
                        val editor = prefs(context).edit()
                        for (i in 0 until items.length()) {
                            val item = items.optJSONObject(i) ?: continue
                            val id = item.optString("id")
                            if (id.isEmpty()) continue
                            val views = item.optJSONObject("statistics")?.optString("viewCount")
                                ?.toLongOrNull() ?: 0L
                            val seconds = parseIsoDuration(
                                item.optJSONObject("contentDetails")?.optString("duration").orEmpty()
                            )
                            val published = parseIsoDate(
                                item.optJSONObject("snippet")?.optString("publishedAt").orEmpty()
                            )
                            val stats = Stats(views, seconds, published)
                            result[id] = stats
                            editor.putString(key(id), toJson(stats))
                            editor.putLong("t_$id", System.currentTimeMillis())
                        }
                        editor.apply()
                    }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    android.util.Log.w("EDM", "youtube stats failed", e)
                }
            }
        }
        return result
    }

    private fun toJson(s: Stats) =
        JSONObject().put("v", s.views).put("d", s.durationSeconds).put("p", s.publishedAt).toString()

    private fun parse(raw: String): Stats? = try {
        val o = JSONObject(raw)
        Stats(o.optLong("v"), o.optLong("d"), o.optLong("p"))
    } catch (e: Exception) {
        null
    }

    /** ISO 8601 (PT1H2M10S) → ثواني */
    fun parseIsoDuration(iso: String): Long {
        if (iso.isEmpty()) return 0L
        val m = Regex("PT(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?").find(iso) ?: return 0L
        val h = m.groupValues[1].toLongOrNull() ?: 0L
        val min = m.groupValues[2].toLongOrNull() ?: 0L
        val sec = m.groupValues[3].toLongOrNull() ?: 0L
        return h * 3600 + min * 60 + sec
    }

    private fun parseIsoDate(iso: String): Long {
        if (iso.isEmpty()) return 0L
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            fmt.timeZone = TimeZone.getTimeZone("UTC")
            fmt.parse(iso)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    /** mm:ss ولا h:mm:ss */
    fun formatDuration(seconds: Long): String {
        if (seconds <= 0L) return ""
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
        else String.format(Locale.US, "%d:%02d", m, s)
    }

    /** 1.2 ألف مشاهدة / 15 ألف مشاهدة / 1.3 مليون مشاهدة */
    fun formatViews(views: Long): String = when {
        views <= 0L -> ""
        views < 1_000 -> "$views مشاهدة"
        views < 1_000_000 -> {
            val k = views / 1000.0
            val txt = if (k >= 100) k.toInt().toString() else String.format(Locale.US, "%.1f", k)
            "${txt.trimEnd('0').trimEnd('.')} ألف مشاهدة"
        }
        else -> {
            val m = views / 1_000_000.0
            val txt = if (m >= 100) m.toInt().toString() else String.format(Locale.US, "%.1f", m)
            "${txt.trimEnd('0').trimEnd('.')} مليون مشاهدة"
        }
    }
}
