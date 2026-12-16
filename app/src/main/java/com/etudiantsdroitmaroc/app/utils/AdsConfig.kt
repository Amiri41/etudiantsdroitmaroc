package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * إعدادات الإعلانات اللي كتجي من لوحة التحكم (app_config/ads) وكتتخزن فـ ad_prefs فاش
 * التطبيق كيتفتح. كل قراية عندها قيمة افتراضية آمنة: الإعلانات خدامة، إعلان فالخلاصة
 * كل 10 منشورات، وإلا كان المستند ماشي مقروء ولا ناقص التطبيق كيخدم عادي.
 */
/** إعلان مخصص كيصنعو الأدمين من لوحة التحكم: صورة + رابط + سطر نص */
data class CustomAd(
    val id: String,
    val title: String,
    val imageUrl: String,
    val linkUrl: String
)

object AdsConfig {

    const val DEFAULT_POSTS_BETWEEN_ADS = 10
    const val DEFAULT_INTERSTITIAL_INTERVAL_MIN = 8
    const val DEFAULT_INTERSTITIAL_MAX_PER_DAY = 10
    const val DEFAULT_ROTATE_SECONDS = 6
    private const val PREFS = "ad_prefs"

    private fun prefs(c: Context): SharedPreferences =
        c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun bannerEnabled(c: Context): Boolean = prefs(c).getBoolean("banner_on", true)

    /** تشغيل/توقيف إعلان الشاشة الكاملة من لوحة التحكم */
    fun interstitialEnabled(c: Context): Boolean = prefs(c).getBoolean("interstitial_on", true)

    /**
     * شحال من دقيقة استعمال فعلي قبل ما يولي الإعلان البيني مستحق.
     * أي قيمة خايبة (ناقصة، نص، خارج المدى) كترجع للافتراضي 8.
     */
    fun interstitialIntervalMinutes(c: Context): Int {
        val v = prefs(c).getInt("interstitial_interval_min", DEFAULT_INTERSTITIAL_INTERVAL_MIN)
        return if (v in 1..120) v else DEFAULT_INTERSTITIAL_INTERVAL_MIN
    }

    /**
     * أقصى عدد إعلانات بينية فالنهار. 0 = بلا حد.
     * أي قيمة خايبة كترجع للافتراضي، باش ما تزيدش الإعلانات بالغلط.
     */
    fun interstitialMaxPerDay(c: Context): Int {
        val v = prefs(c).getInt("interstitial_max_per_day", DEFAULT_INTERSTITIAL_MAX_PER_DAY)
        return if (v in 0..50) v else DEFAULT_INTERSTITIAL_MAX_PER_DAY
    }

    fun feedAdEnabled(c: Context): Boolean = prefs(c).getBoolean("feed_ad_on", true)

    // المجموعات: مطفية افتراضيا، حيت التطبيق ما كانش فيه إعلانات داخل المجموعات
    fun groupsAdEnabled(c: Context): Boolean = prefs(c).getBoolean("groups_ad_on", false)

    /** شحال من منشور بين كل إعلان فالخلاصة (3 حتى 50) */
    fun postsBetweenAds(c: Context): Int =
        prefs(c).getInt("posts_between_ads", DEFAULT_POSTS_BETWEEN_ADS).coerceIn(3, 50)

    fun bannerUnitId(c: Context): String =
        prefs(c).getString("banner_unit_id", null)?.takeIf { isValidUnit(it) } ?: AdIds.banner()

    fun nativeUnitId(c: Context): String =
        prefs(c).getString("native_unit_id", null)?.takeIf { isValidUnit(it) } ?: AdIds.NATIVE_ADVANCED

    /** حركة دخول أسطر الرئيسية (مفعّلة افتراضيا، وكتطفى من لوحة التحكم) */
    fun homeAnimEnabled(c: Context): Boolean = prefs(c).getBoolean("home_anim_on", true)

    /** شحال من ثانية بين كل تبديل للإعلان المخصص (4 حتى 20) */
    fun customRotateSeconds(c: Context): Int =
        prefs(c).getInt("custom_rotate_sec", DEFAULT_ROTATE_SECONDS).coerceIn(4, 20)

    /**
     * الإعلانات المخصصة اللي كتبعتهم لوحة التحكم، بلا قراية زايدة من Firestore:
     * كيتخزنو JSON فـ ad_prefs فاش التطبيق كيتفتح (نفس قراية app_config/ads).
     */
    fun customAds(c: Context): List<CustomAd> {
        val raw = prefs(c).getString("custom_ads_json", null) ?: return emptyList()
        return try {
            val arr = org.json.JSONArray(raw)
            val out = ArrayList<CustomAd>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val image = o.optString("imageUrl", "").trim()
                if (image.isEmpty()) continue
                out.add(
                    CustomAd(
                        id = o.optString("id", "").ifBlank { "custom$i" },
                        title = o.optString("title", "").trim(),
                        imageUrl = image,
                        linkUrl = o.optString("linkUrl", "").trim()
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * إعلان واحد من المخصصين، كيتبدل بالدور فكل مرة كتتحل فيها لائحة المحتوى.
     * إلا ما كان حتى إعلان كترجع null، والسطر ما كيبانش.
     */
    fun nextCustomAd(c: Context): CustomAd? {
        val ads = customAds(c)
        if (ads.isEmpty()) return null
        val p = prefs(c)
        val n = p.getInt("custom_pick", 0)
        p.edit().putInt("custom_pick", if (n >= 1_000_000) 0 else n + 1).apply()
        return ads[Math.floorMod(n, ads.size)]
    }

    /**
     * قراية app_config/ads من السيرفر وتخزينها فـ ad_prefs.
     * كتتسمى فاش التطبيق كيتفتح، ومن بعد عند الرجوع ليه بفاصل زمني (ReadThrottle)،
     * باش إعلان جديد يبان بلا ما يعاود يحل التطبيق.
     */
    fun syncFromServer(c: Context, onDone: (() -> Unit)? = null) {
        val ctx = c.applicationContext
        try {
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("app_config").document("ads").get()
                .addOnSuccessListener { d ->
                    if (d != null && d.exists()) {
                        val e = prefs(ctx).edit()
                        d.getLong("gapMinutes")?.let { e.putInt("gap_min", it.toInt()) }
                        d.getLong("everyN")?.let { e.putInt("every_n", it.toInt()) }
                        d.getLong("skipSessions")?.let { e.putInt("skip_sessions", it.toInt()) }
                        d.getBoolean("interstitialEnabled")?.let { e.putBoolean("interstitial_on", it) }
                        d.getLong("interstitialIntervalMinutes")?.let { e.putInt("interstitial_interval_min", it.toInt()) }
                        d.getLong("interstitialMaxPerDay")?.let { e.putInt("interstitial_max_per_day", it.toInt()) }
                        d.getBoolean("bannerEnabled")?.let { e.putBoolean("banner_on", it) }
                        d.getBoolean("feedAdEnabled")?.let { e.putBoolean("feed_ad_on", it) }
                        d.getBoolean("groupsAdEnabled")?.let { e.putBoolean("groups_ad_on", it) }
                        d.getLong("postsBetweenAds")?.let { e.putInt("posts_between_ads", it.toInt()) }
                        d.getString("bannerUnitId")?.let { if (it.isNotBlank()) e.putString("banner_unit_id", it) }
                        d.getString("nativeUnitId")?.let { if (it.isNotBlank()) e.putString("native_unit_id", it) }
                        d.getBoolean("homeAnimEnabled")?.let { e.putBoolean("home_anim_on", it) }
                        d.getLong("customRotateSeconds")?.let { e.putInt("custom_rotate_sec", it.toInt()) }
                        // الإعلانات المخصصة (صورة + رابط + سطر نص) كيتخزنو JSON فنفس الـ prefs
                        val customRows = d.get("customAds") as? List<*>
                        if (customRows != null) {
                            val arr = org.json.JSONArray()
                            customRows.forEach { row ->
                                val m = row as? Map<*, *> ?: return@forEach
                                if (m["active"] == false) return@forEach
                                val image = (m["imageUrl"] as? String)?.trim().orEmpty()
                                if (image.isEmpty()) return@forEach
                                arr.put(
                                    org.json.JSONObject()
                                        .put("id", (m["id"] as? String).orEmpty())
                                        .put("title", (m["title"] as? String).orEmpty())
                                        .put("imageUrl", image)
                                        .put("linkUrl", (m["linkUrl"] as? String).orEmpty())
                                )
                            }
                            e.putString("custom_ads_json", arr.toString())
                        }
                        e.apply()
                    }
                    onDone?.invoke()
                }
                .addOnFailureListener { onDone?.invoke() }
        } catch (_: Exception) {
            onDone?.invoke()
        }
    }

    private fun isValidUnit(id: String): Boolean =
        id.startsWith("ca-app-pub-") && id.contains("/") && id.length >= 25
}
