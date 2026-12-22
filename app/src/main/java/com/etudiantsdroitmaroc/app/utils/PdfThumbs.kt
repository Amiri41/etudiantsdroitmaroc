package com.etudiantsdroitmaroc.app.utils

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import java.io.File

/**
 * غلاف الملف: صفحة الملف الأولى كتترسم محليا بـPdfRenderer (بلا سيرفر وبلا صورة بعيدة)،
 * وكتتخزن فالذاكرة بمعرّف الملف باش السكرول ما يعاودش يرسمها.
 * ما كتترسمش إلا من نسخة محلية (ملف محمل)؛ الملفات اللي غير أونلاين كتبان بلا غلاف.
 */
object PdfThumbs {

    private val cache = LruCache<String, Bitmap>(24)

    fun cached(pdfId: String): Bitmap? = if (pdfId.isBlank()) null else cache.get(pdfId)

    /** كيرسم الصفحة الأولى. كيرجع null إلا ما قدرش (ملف ناقص، ولا ماشي PDF). */
    fun render(pdfId: String, localPath: String, widthPx: Int, heightPx: Int): Bitmap? {
        cached(pdfId)?.let { return it }
        if (pdfId.isBlank() || localPath.isBlank()) return null
        val file = File(localPath)
        if (!file.exists() || file.length() == 0L) return null
        var descriptor: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        return try {
            descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(descriptor)
            if (renderer.pageCount <= 0) return null
            renderer.openPage(0).use { page ->
                val w = widthPx.coerceAtLeast(1)
                val h = heightPx.coerceAtLeast(1)
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                // خلفية بيضا: صفحة PDF شفافة فالأصل
                bmp.eraseColor(Color.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                cache.put(pdfId, bmp)
                bmp
            }
        } catch (e: Exception) {
            null
        } finally {
            try { renderer?.close() } catch (_: Exception) {}
            try { descriptor?.close() } catch (_: Exception) {}
        }
    }
}
