package com.etudiantsdroitmaroc.app.utils

import android.content.Context

/**
 * أغلفة الملفات: الرابط كيتولد من معرّف الملف، بلا ما نكتبو حتى وثيقة فـFirestore.
 *
 * المسار: covers/{pdfId}.jpg فـCloudflare R2، كيتقرا من الدومين العام ديال البوكت.
 * إلا ما كانتش الصورة، Glide كيفشل والكارط كترجع بلا غلاف، وكنسجلو الفشل باش ما نعاودوش
 * نطلبو نفس الغلاف فكل مرة.
 * العنوان قابل للتبديل بلا build جديد: users كيقدر يبدلو من الإعدادات (pdf_covers/base_url).
 */
object PdfCovers {

    private const val PREFS = "pdf_covers"
    private const val KEY_MISSING = "missing"
    private const val KEY_BASE = "base_url"

    /** الدومين العام ديال بوكت R2، والأغلفة كل واحدة فـcovers/{pdfId}.jpg */
    const val DEFAULT_BASE = "https://pub-cb1a0eecde4c405ea08b8fc664e71c11.r2.dev/covers"

    /** رابط الغلاف المشتق من معرّف الملف: {base}/{pdfId}.jpg */
    fun derivedUrl(pdfId: String): String = derivedUrl(null, pdfId)

    /** نفس الشي ولكن كيقرا العنوان من الإعدادات إلا كان محطوط (بلا build جديد) */
    fun derivedUrl(context: Context?, pdfId: String): String {
        if (pdfId.isBlank()) return ""
        val base = try {
            context?.let { prefs(it).getString(KEY_BASE, null) }?.takeIf { it.isNotBlank() } ?: DEFAULT_BASE
        } catch (e: Exception) {
            DEFAULT_BASE
        }
        val id = try {
            java.net.URLEncoder.encode(pdfId, "UTF-8")
        } catch (e: Exception) {
            pdfId
        }
        return base.trimEnd('/') + "/" + id + ".jpg"
    }

    /**
     * غلاف الملف مشتق من مفتاح الملف نفسو فـR2: نفس المسار، والاسم كياخد .cover.jpg
     * بدل .pdf. هكا ما كنحتاجو حتى حقل جديد فـFirestore ولا حتى قراية زايدة،
     * والخدمة اللي كتوجد الأغلفة كتكتب فنفس المفتاح.
     * كترجع "" إلا كان الرابط ماشي من الدومين العام ديال البوكت (رابط خارجي مثلا).
     */
    fun coverUrlForStorage(context: Context?, storageUrl: String): String {
        val url = storageUrl.trim()
        if (url.isEmpty()) return ""
        val base = try {
            context?.let { prefs(it).getString(KEY_BASE, null) }?.takeIf { it.isNotBlank() }
                ?.substringBefore("/covers", "") ?: DEFAULT_BASE.substringBefore("/covers")
        } catch (e: Exception) {
            DEFAULT_BASE.substringBefore("/covers")
        }
        val host = base.trimEnd('/')
        if (!url.startsWith(host + "/", ignoreCase = true)) return ""
        val path = url.substring(host.length)
        val query = path.indexOf('?')
        val clean = if (query >= 0) path.substring(0, query) else path
        if (!clean.lowercase().endsWith(".pdf")) return ""
        return host + clean.dropLast(4) + ".cover.jpg"
    }

    /** تبديل العنوان (من الإعدادات ولا من الأدمين): خاصو يكون https */
    fun setBaseUrl(context: Context, url: String?) {
        try {
            val p = prefs(context)
            if (url.isNullOrBlank()) p.edit().remove(KEY_BASE).apply()
            else p.edit().putString(KEY_BASE, url).apply()
        } catch (e: Exception) {
        }
    }

    /** واش جربنا هاد الرابط قبل وما لقيناهش (كنسجلو الرابط، ماشي المعرّف) */
    fun isMissing(context: Context, url: String): Boolean =
        url.isNotBlank() && prefs(context).getStringSet(KEY_MISSING, emptySet())?.contains(url) == true

    fun markMissing(context: Context, url: String) {
        if (url.isBlank()) return
        try {
            val p = prefs(context)
            val set = HashSet(p.getStringSet(KEY_MISSING, emptySet()) ?: emptySet())
            if (set.add(url)) p.edit().putStringSet(KEY_MISSING, set).apply()
        } catch (e: Exception) {
        }
    }

    fun forgetMissing(context: Context, url: String) {
        try {
            val p = prefs(context)
            val set = HashSet(p.getStringSet(KEY_MISSING, emptySet()) ?: emptySet())
            if (set.remove(url)) p.edit().putStringSet(KEY_MISSING, set).apply()
        } catch (e: Exception) {
        }
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
