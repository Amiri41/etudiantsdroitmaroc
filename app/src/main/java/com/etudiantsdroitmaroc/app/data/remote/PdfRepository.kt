package com.etudiantsdroitmaroc.app.data.remote

import android.content.Context
import com.etudiantsdroitmaroc.app.data.local.AppDatabase
import com.etudiantsdroitmaroc.app.data.local.DownloadedPdfEntity
import com.etudiantsdroitmaroc.app.data.model.PdfDocument
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

/**
 * كيدير join بين Firestore (لائحة PDFs الأونلاين) و Room (الملفات المحملة أوفلاين).
 * - PDF ما تحملش بعد: كيتقرا مباشرة من storageUrl (يحتاج انترنت)
 * - PDF متحمل: كيتفتح من الملف المحلي (بلا انترنت)
 */
class PdfRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val firestore = Firebase.firestore
    private val httpClient = OkHttpClient()

    suspend fun getPdfsForSubject(subjectId: String, source: Source = Source.DEFAULT): List<PdfDocument> {
        val snapshot = firestore.collection("subjects")
            .document(subjectId)
            .collection("pdfs")
            .get(source)
            .await()
        return snapshot.toObjects<PdfDocument>().filter { !it.hidden }
    }

    suspend fun isDownloaded(pdfId: String): Boolean {
        return db.downloadedPdfDao().getById(pdfId) != null
    }

    suspend fun getLocalPath(pdfId: String): String? {
        return db.downloadedPdfDao().getById(pdfId)?.localFilePath
    }

    /** تحميل PDF من Firebase Storage وتخزينه محليا باش يتقرا بلا انترنت */
    suspend fun downloadForOffline(pdf: PdfDocument): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(pdf.storageUrl).build()
            val response = httpClient.newCall(request).execute()

            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("فشل التحميل: ${response.code}"))
            }

            val ct = response.header("Content-Type") ?: ""
            if (ct.startsWith("text/html")) {
                return@withContext Result.failure(Exception("رابط صفحة ويب، ماشي PDF"))
            }
            val pdfDir = File(context.filesDir, "offline_pdfs")
            if (!pdfDir.exists()) pdfDir.mkdirs()
            val localFile = File(pdfDir, "${pdf.id}.pdf")

            response.body?.byteStream()?.use { input ->
                localFile.outputStream().use { output -> input.copyTo(output) }
            }

            db.downloadedPdfDao().insert(
                DownloadedPdfEntity(
                    pdfId = pdf.id,
                    subjectId = pdf.subjectId,
                    title = pdf.title,
                    localFilePath = localFile.absolutePath
                )
            )

            if (!isRealPdf(localFile.absolutePath)) {
                localFile.delete()
                db.downloadedPdfDao().deleteById(pdf.id)
                return@withContext Result.failure(Exception("الملف ماشي PDF"))
            }
            Result.success(localFile.absolutePath)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Result.failure(e)
        }
    }

    fun isRealPdf(path: String): Boolean = try {
        File(path).inputStream().use { val b = ByteArray(5); it.read(b) == 5 && String(b, Charsets.ISO_8859_1) == "%PDF-" }
    } catch (_: Exception) { false }

    suspend fun deleteOfflineCopy(pdfId: String) = withContext(Dispatchers.IO) {
        db.downloadedPdfDao().getById(pdfId)?.let { entity ->
            File(entity.localFilePath).delete()
            db.downloadedPdfDao().deleteById(pdfId)
        }
    }
}
