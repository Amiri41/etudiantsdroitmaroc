package com.etudiantsdroitmaroc.app.data.local

import android.content.Context
import java.io.File
import java.security.MessageDigest

/**
 * كاش دائم لملفات PDF اللي تفتحو مرة وحدة: كيتخزنو فـ filesDir (أندرويد ما كيمسحوش وحدو)
 * باش يتفتحو بلا انترنت. كنحافظو على آخر ~800 ميغا (الأقدم كيتمسح)، وكاين زر "مسح" فحسابي.
 */
object PdfCache {
    const val LIMIT_BYTES = 800L * 1024 * 1024

    private fun dir(context: Context): File =
        File(context.applicationContext.filesDir, "pdf_cache").also { if (!it.exists()) it.mkdirs() }

    private fun legacyDir(context: Context): File = File(context.applicationContext.cacheDir, "remote_pdfs")

    private fun name(url: String): String =
        MessageDigest.getInstance("SHA-1").digest(url.toByteArray()).joinToString("") { "%02x".format(it) } + ".pdf"

    fun fileFor(context: Context, url: String): File = File(dir(context), name(url))

    /** الملف المخزن لهاد الرابط (فالمكان الجديد أو القديم)، أو null */
    fun find(context: Context, url: String): File? {
        val f = fileFor(context, url)
        if (f.isFile && f.length() > 0) return f
        val old = File(legacyDir(context), name(url))
        if (old.isFile && old.length() > 0) return old
        return null
    }

    fun touch(f: File) { f.setLastModified(System.currentTimeMillis()) }

    /** نمسحو الأقدم حتى يرجع الحجم تحت الحد، ونمسحو بقايا .part */
    fun trim(context: Context, keep: File?) {
        val dir = dir(context)
        dir.listFiles()?.filter { it.name.endsWith(".part") && it != keep }?.forEach { it.delete() }
        val files = dir.listFiles()?.filter { it.name.endsWith(".pdf") && it != keep }?.sortedBy { it.lastModified() } ?: return
        var total = files.sumOf { it.length() } + (keep?.length() ?: 0L)
        for (f in files) {
            if (total <= LIMIT_BYTES) break
            total -= f.length()
            f.delete()
        }
    }

    fun sizeBytes(context: Context): Long =
        (dir(context).listFiles()?.sumOf { it.length() } ?: 0L) +
            (legacyDir(context).listFiles()?.sumOf { it.length() } ?: 0L)

    /** كيمسح الكاش فقط (الملفات المحملة بزر التحميل ما كتمسحش) */
    fun clear(context: Context) {
        dir(context).listFiles()?.forEach { it.delete() }
        legacyDir(context).listFiles()?.forEach { it.delete() }
    }
}
