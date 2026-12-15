package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import java.io.File
import java.security.MessageDigest

/**
 * الكاش المؤقت ديال الملفات: الملف اللي كيتحمل وحدو ملي كيتحل كيبقى فالهاتف **24 ساعة**،
 * من بعد كيتحيد وكيتنزل من جديد فالمرة الجاية.
 *
 * الملفات اللي كيحملهم المستخدم بيدو (زر التحميل) ما كيدخلوش هنا: دوك كيبقاو فـ
 * filesDir/offline_pdfs وكيتسجلو فقاعدة البيانات، وكيبقاو للأبد.
 */
object PdfTempCache {

    /** مدة صلاحية الملف المؤقت: 24 ساعة */
    const val TTL_MS = 24L * 60 * 60 * 1000

    /** أقصى حجم للكاش المؤقت كامل */
    private const val MAX_BYTES = 300L * 1024 * 1024

    fun dir(context: Context): File {
        val dir = File(context.cacheDir, "remote_pdfs")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /** ملف مؤقت لكل رابط: نفس الكتاب كيتحل مرة وحدة ف24 ساعة */
    fun fileFor(context: Context, url: String): File {
        val name = MessageDigest.getInstance("SHA-1")
            .digest(url.toByteArray()).joinToString("") { "%02x".format(it) }
        return File(dir(context), "$name.pdf")
    }

    /** واجد ومازال ما دازتش عليه 24 ساعة؟ */
    fun isFresh(file: File): Boolean =
        file.exists() && file.length() > 0 && System.currentTimeMillis() - file.lastModified() < TTL_MS

    fun isExpired(file: File): Boolean = file.exists() && !isFresh(file)

    /** كنخلي غير آخر ~300 ميغا، ونمسحو الأقدم */
    fun trim(keep: File) {
        val dir = keep.parentFile ?: return
        val files = dir.listFiles()?.filter { it != keep }?.sortedBy { it.lastModified() } ?: return
        var total = files.sumOf { it.length() } + keep.length()
        for (f in files) {
            if (total <= MAX_BYTES) break
            total -= f.length()
            f.delete()
        }
    }

    /** كيمسح الملفات المؤقتة اللي دازت عليهم 24 ساعة (كيتعيط ليه ملي يكون النت واجد) */
    fun purgeExpired(context: Context): Int {
        val files = dir(context).listFiles() ?: return 0
        var deleted = 0
        for (f in files) {
            if (isExpired(f) && f.delete()) deleted++
        }
        return deleted
    }
}
