package com.etudiantsdroitmaroc.app.data.remote

import android.content.Context
import com.etudiantsdroitmaroc.app.data.local.AppDatabase
import com.etudiantsdroitmaroc.app.data.local.DownloadedPdfEntity
import com.etudiantsdroitmaroc.app.data.model.PdfDocument
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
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
 *
 * قاعدة مهمة: معرف الملف ديما هو معرف الوثيقة فـFirestore، ماشي الحقل "id" اللي داخلها.
 * هاد الحقل يقدر يكون ناقص (وثيقة قديمة، ولا نسخة قديمة محفوظة فالكاش بلا انترنت)،
 * وساعتها كل الملفات كياخدو نفس المعرف الفارغ: كل بطاقة كتحل نفس PDF، وكل التحميلات
 * كتتكتب فنفس الملف.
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
        // المعرف كيتاخد من الوثيقة نفسها، والمعرفات الفارغة كتتطيح
        return snapshot.documents
            .mapNotNull { doc -> doc.toObject(PdfDocument::class.java)?.also { it.id = doc.id } }
            .filter { !it.hidden && it.id.isNotBlank() }
    }

    /**
     * آخر الملفات المضافة فجميع المواد (collection group على uploadedAt).
     * كيرجع غير الملفات الظاهرة واللي ماشي روابط خارجية.
     */
    suspend fun getLatestPdfs(limit: Long = 12): List<PdfDocument> {
        val snapshot = firestore.collectionGroup("pdfs")
            .orderBy("uploadedAt", Query.Direction.DESCENDING)
            .limit(limit)
            .get()
            .await()
        // نفس القاعدة: المعرف كيتاخد من الوثيقة، باش كل بطاقة تحل الملف ديالها
        return snapshot.documents
            .mapNotNull { doc -> doc.toObject(PdfDocument::class.java)?.also { it.id = doc.id } }
            .filter { !it.hidden && !it.linkOnly && it.id.isNotBlank() }
    }

    suspend fun isDownloaded(pdfId: String): Boolean {
        return db.downloadedPdfDao().getById(pdfId) != null
    }

    suspend fun getLocalPath(pdfId: String): String? {
        return db.downloadedPdfDao().getById(pdfId)?.localFilePath
    }

    /** الملف المحلي خاصو يكون ديال هاد الملف بالضبط: سميتو = المعرف ديالو */
    fun isOwnLocalCopy(pdfId: String, path: String): Boolean =
        pdfId.isNotBlank() && File(path).name == "$pdfId.pdf"

    /** واش هاد الملف عندو نسخة محلية صحيحة فالهاتف */
    suspend fun hasLocalCopy(pdf: PdfDocument): Boolean {
        val path = getLocalPath(pdf.id) ?: return false
        if (!isOwnLocalCopy(pdf.id, path)) return false
        val f = File(path)
        return f.isFile && f.length() > 0
    }

    /**
     * تنظيف السطور الخايبة: اللي تسجلو بلا معرف (كل الملفات كانو كيتسجلو فنفس الملف)،
     * واللي الملف ديالهم تمسح ولا بقا خاوي. من بعد التنظيف الملف كيبان "ما تحملش"
     * وكيتم تحميلو من جديد، عوض ما يتحل ملف غالط.
     */
    suspend fun cleanupBrokenDownloads() = withContext(Dispatchers.IO) {
        db.downloadedPdfDao().getAllOnce().forEach { entity ->
            val f = File(entity.localFilePath)
            if (entity.pdfId.isBlank() || !isOwnLocalCopy(entity.pdfId, entity.localFilePath) ||
                !f.isFile || f.length() == 0L
            ) {
                try { f.delete() } catch (_: Exception) {}
                db.downloadedPdfDao().deleteById(entity.pdfId)
            }
        }
        // بقايا النسخة القديمة اللي كانت كتتسجل بلا معرف
        try { File(File(context.filesDir, "offline_pdfs"), ".pdf").delete() } catch (_: Exception) {}
    }

    /** تحميل PDF من Firebase Storage وتخزينه محليا باش يتقرا بلا انترنت */
    suspend fun downloadForOffline(
        pdf: PdfDocument,
        /** نسبة التحميل 0..100، كتتنادى من الخيط ديال الخلفية */
        onProgress: ((Int) -> Unit)? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // بلا معرف ما نقدروش نخزنو الملف فبلاصتو: كل الملفات غادي تتخلط
            if (pdf.id.isBlank()) {
                return@withContext Result.failure(Exception("معرف الملف ناقص"))
            }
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
            val partFile = File(pdfDir, "${pdf.id}.pdf.part")

            val body = response.body
            val total = body?.contentLength() ?: -1L
            body?.byteStream()?.use { input ->
                partFile.outputStream().use { output ->
                    val buf = ByteArray(16 * 1024)
                    var done = 0L
                    var lastPct = -1
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        output.write(buf, 0, read)
                        done += read
                        if (onProgress != null && total > 0L) {
                            val pct = ((done * 100L) / total).toInt().coerceIn(0, 99)
                            if (pct != lastPct) {
                                lastPct = pct
                                onProgress(pct)
                            }
                        }
                    }
                }
            }
            onProgress?.invoke(100)

            // كنتأكدو بلي الملف PDF قبل ما نسجلو السطر فالقاعدة
            if (!isRealPdf(partFile.absolutePath)) {
                partFile.delete()
                return@withContext Result.failure(Exception("الملف ماشي PDF"))
            }
            if (localFile.exists()) localFile.delete()
            if (!partFile.renameTo(localFile)) {
                partFile.delete()
                return@withContext Result.failure(Exception("تعذر تخزين الملف"))
            }

            db.downloadedPdfDao().insert(
                DownloadedPdfEntity(
                    pdfId = pdf.id,
                    subjectId = pdf.subjectId,
                    title = pdf.title,
                    localFilePath = localFile.absolutePath
                )
            )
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
