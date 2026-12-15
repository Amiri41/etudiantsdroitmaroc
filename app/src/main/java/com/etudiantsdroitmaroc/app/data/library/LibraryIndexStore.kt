package com.etudiantsdroitmaroc.app.data.library

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * مخزن فهرس المكتبة:
 * - كيتقرا من ملف محلي (filesDir/library/index.json)، وإلا من داخل التطبيق (assets).
 * - كيتحدث فـ الخلفية غير إلا تبدلت النسخة عند السيرفر ولا دازت 24 ساعة.
 * - التنقل فالدروس والملفات كيتقرا من هنا: صفر قراية فـ Firestore.
 */
object LibraryIndexStore {

    /** الفهرس كيتنشر مع الموقع (GitHub Pages) - ملف ثابت، بلا Firestore */
    const val BASE_URL = "https://amiri41.github.io/etudiantsdroitmaroc/library"
    private const val INDEX_URL = "$BASE_URL/index.json"
    private const val VERSION_URL = "$BASE_URL/version.json"

    private const val PREFS = "library_index"
    private const val KEY_VERSION = "version"
    private const val KEY_LAST_CHECK = "last_check"

    /** مدة صلاحية النسخة المحلية: 24 ساعة */
    private const val TTL_MS = 24L * 60 * 60 * 1000
    /** إلا فشل الاتصال: كنعاودو نحاولو من بعد ساعة */
    private const val RETRY_MS = 60L * 60 * 1000

    private const val ASSET_NAME = "library_index.json"
    private const val DIR_NAME = "library"

    @Volatile
    private var cached: LibraryIndex? = null

    private val mutex = Mutex()

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    /** كيرجع الفهرس المحلي، وإلا كيحاول ينزلو دابا (أول مرة) */
    suspend fun getOrFetch(context: Context): LibraryIndex? {
        get(context)?.let { return it }
        refresh(context, force = true)
        return get(context)
    }

    /** الفهرس من الذاكرة، وإلا من الملف، وإلا من داخل التطبيق */
    suspend fun get(context: Context): LibraryIndex? {
        cached?.let { return it }
        val app = context.applicationContext
        return mutex.withLock {
            cached ?: withContext(Dispatchers.IO) { readLocal(app)?.also { cached = it } }
        }
    }

    /**
     * تحديث النسخة المحلية فـ الخلفية. ما كيتسناش المستخدم:
     * كيتصل بملف النسخة الصغير، وإلا تبدلت النسخة كينزل الفهرس كامل.
     */
    suspend fun refresh(context: Context, force: Boolean = false) {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (!force && now - prefs.getLong(KEY_LAST_CHECK, 0L) < TTL_MS) return

        val current = get(app)
        val remoteVersion = fetchVersion()
        if (remoteVersion <= 0L) {
            // ما قدرناش نتأكدو: نعاودو نحاولو من بعد ساعة بلا ما نضيعو النسخة المحلية
            prefs.edit().putLong(KEY_LAST_CHECK, now - TTL_MS + RETRY_MS).apply()
            return
        }
        if (current != null && current.version == remoteVersion) {
            prefs.edit().putLong(KEY_LAST_CHECK, now).putLong(KEY_VERSION, current.version).apply()
            return
        }
        val text = fetchText(INDEX_URL)
        if (text == null) {
            prefs.edit().putLong(KEY_LAST_CHECK, now - TTL_MS + RETRY_MS).apply()
            return
        }
        val parsed = LibraryIndex.parse(text)
        if (parsed == null) {
            prefs.edit().putLong(KEY_LAST_CHECK, now - TTL_MS + RETRY_MS).apply()
            return
        }
        withContext(Dispatchers.IO) { writeLocal(app, text) }
        cached = parsed
        prefs.edit().putLong(KEY_LAST_CHECK, now).putLong(KEY_VERSION, parsed.version).apply()
    }

    /** مسح النسخة المحلية (استعملو الأدمين ولا التشخيص) */
    suspend fun clear(context: Context) {
        val app = context.applicationContext
        cached = null
        withContext(Dispatchers.IO) { indexFile(app).delete() }
        app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    private fun indexFile(context: Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "index.json")
    }

    private fun readLocal(context: Context): LibraryIndex? {
        val file = indexFile(context)
        val fromFile = if (file.exists()) {
            try {
                LibraryIndex.parse(file.readText())
            } catch (e: Exception) {
                null
            }
        } else null
        if (fromFile != null && file.exists()) {
            // نسخة داخل التطبيق أحدث (بعد تحديث التطبيق)؟ كنخدو هي
            val fromAsset = readAsset(context)
            if (fromAsset != null && fromAsset.version > fromFile.version) {
                try { writeLocal(context, fromAsset.raw) } catch (_: Exception) {}
                return fromAsset
            }
            return fromFile
        }
        if (file.exists() && fromFile == null) {
            // ملف خايب (مقطوع مثلا): نمسحوه ونرجعو للنسخة اللي فالتطبيق
            file.delete()
        }
        return readAsset(context)
    }

    private fun readAsset(context: Context): LibraryIndex? = try {
        context.assets.open(ASSET_NAME).bufferedReader().use { LibraryIndex.parse(it.readText()) }
    } catch (e: Exception) {
        null
    }

    private fun writeLocal(context: Context, text: String) {
        val file = indexFile(context)
        val tmp = File(file.parentFile, "index.json.tmp")
        tmp.writeText(text)
        if (file.exists()) file.delete()
        if (!tmp.renameTo(file)) {
            file.writeText(text)
            tmp.delete()
        }
    }

    private fun fetchVersion(): Long {
        val text = fetchText(VERSION_URL) ?: return 0L
        return try {
            JSONObject(text).optLong("v", 0L)
        } catch (e: Exception) {
            0L
        }
    }

    private fun fetchText(url: String): String? = try {
        val request = Request.Builder().url(url).header("Cache-Control", "no-cache").build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) null else response.body?.string()
        }
    } catch (e: Exception) {
        null
    }

    /** آخر مرة تأكدنا من النسخة (للتشخيص) */
    fun lastCheck(context: Context): Long =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_CHECK, 0L)

    fun savedVersion(context: Context): Long =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_VERSION, 0L)

    @Suppress("unused")
    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
