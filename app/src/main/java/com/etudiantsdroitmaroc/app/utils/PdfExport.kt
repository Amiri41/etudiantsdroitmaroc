package com.etudiantsdroitmaroc.app.utils

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.IOException

/**
 * كنحفظو نسخة من الـPDF فبلاصة كيشوفها المستعمل (مجلد Downloads)، ماشي غير فالذاكرة الخاصة ديال التطبيق.
 * النسخة الخاصة (offline_pdfs) كتبقى كيف ما هي، هي اللي كتخلي القارئ يخدم بلا انترنت.
 */
object PdfExport {

    private const val FOLDER = "EtudiantsDroitMaroc"

    /**
     * اسم ملف نقي: كنحيدو الحروف اللي ما كتقبلش فأنظمة الملفات، كنقصو الطول، وكنخليو اللاحقة .pdf
     * مرة وحدة. إلا كان العنوان خاوي كنستعملو المعرف.
     */
    fun fileName(title: String, fallback: String): String {
        val cleaned = title.trim()
            .replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_")
            .replace(Regex("\\s+"), " ")
            .trim()
            .trimEnd('.')
            .take(80)
        val base = cleaned.ifEmpty { fallback.trim().ifEmpty { "document" } }
            .trimEnd('.')
            .ifEmpty { "document" }
        return if (base.endsWith(".pdf", ignoreCase = true)) base else "$base.pdf"
    }

    /** كيرجع الـUri ديال الملف اللي تحفظ، ولا null إلا فشل */
    fun saveToDownloads(context: Context, source: File, displayName: String): Uri? {
        if (!source.exists() || source.length() <= 0) return null
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveWithMediaStore(context, source, displayName)
            } else {
                saveToPublicDownloads(source, displayName)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun saveWithMediaStore(context: Context, source: File, displayName: String): Uri? {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, displayName)
            put(MediaStore.Downloads.MIME_TYPE, MIME)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
        try {
            resolver.openOutputStream(uri)?.use { out ->
                source.inputStream().use { it.copyTo(out) }
            } ?: throw IOException("openOutputStream")
            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
            return uri
        } catch (e: Exception) {
            // ما كنخليوش ملف ناقص معلق فالمعرض
            try { resolver.delete(uri, null, null) } catch (_: Exception) {}
            throw e
        }
    }

    @Suppress("DEPRECATION")
    private fun saveToPublicDownloads(source: File, displayName: String): Uri? {
        val dir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            FOLDER
        )
        if (!dir.exists() && !dir.mkdirs()) return null
        val target = File(dir, displayName)
        source.inputStream().use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        return Uri.fromFile(target)
    }

    /** المسار اللي كنوريو للمستعمل فالتوست */
    fun displayLocation(displayName: String): String = "Download/$FOLDER/$displayName"

    private const val MIME = "application/pdf"
}
