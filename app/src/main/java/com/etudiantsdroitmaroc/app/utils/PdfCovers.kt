package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import com.google.firebase.FirebaseApp

/**
 * أغلفة الملفات: الرابط كيتولد من معرّف الملف، بلا ما نكتبو حتى وثيقة فـFirestore.
 *
 * المسار: covers/{pdfId}/cover.jpg فـFirebase Storage.
 * القراية عامة (storage.rules كتسمح بقراية الصور)، فحتى واحد كيقدر يشوف الغلاف بالرابط.
 * إلا ما كانتش الصورة، Glide كيفشل والكارط كترجع بلا غلاف. وكنسجلو الفشل باش ما نعاودوش
 * نطلبو نفس الغلاف فكل مرة.
 */
object PdfCovers {

    private const val PREFS = "pdf_covers"
    private const val KEY_MISSING = "missing"

    /** رابط الغلاف المشتق من معرّف الملف */
    fun derivedUrl(pdfId: String): String {
        if (pdfId.isBlank()) return ""
        val bucket = try {
            FirebaseApp.getInstance().options.storageBucket
        } catch (e: Exception) {
            null
        } ?: "etudiants-droit-maroc.firebasestorage.app"
        val path = "covers/" + pdfId + "/cover.jpg"
        val encoded = try {
            java.net.URLEncoder.encode(path, "UTF-8")
        } catch (e: Exception) {
            return ""
        }
        return "https://firebasestorage.googleapis.com/v0/b/$bucket/o/$encoded?alt=media"
    }

    /** واش جربنا هاد الغلاف قبل وما لقيناهش */
    fun isMissing(context: Context, pdfId: String): Boolean =
        prefs(context).getStringSet(KEY_MISSING, emptySet())?.contains(pdfId) == true

    fun markMissing(context: Context, pdfId: String) {
        if (pdfId.isBlank()) return
        try {
            val p = prefs(context)
            val set = HashSet(p.getStringSet(KEY_MISSING, emptySet()) ?: emptySet())
            if (set.add(pdfId)) p.edit().putStringSet(KEY_MISSING, set).apply()
        } catch (e: Exception) {
        }
    }

    fun forgetMissing(context: Context, pdfId: String) {
        try {
            val p = prefs(context)
            val set = HashSet(p.getStringSet(KEY_MISSING, emptySet()) ?: emptySet())
            if (set.remove(pdfId)) p.edit().putStringSet(KEY_MISSING, set).apply()
        } catch (e: Exception) {
        }
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
