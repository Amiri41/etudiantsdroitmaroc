package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/**
 * بوّابة النسخة: كتمنع الدخول للتطبيق إلا كانت النسخة قديمة على الحد الأدنى اللي كيحددو
 * الأدمين من لوحة التحكم.
 *
 * القاعدة الأولى والأخيرة: **إلا كان أي شي ما واضح، البوابة ما كتبانش**. الطالب ما كيتسدش
 * عليه التطبيق حيت Firestore كان مشغول ولا الكوطا كملات. القرار كيتاخد غير إلا كان
 * الحد الأدنى موجود، رقم، وأكبر من صفر.
 *
 * وثيقة الإعدادات: app_config/version
 *   minVersionCode: رقم (مثلا 157)   ← الحد الأدنى ديال versionCode
 *   message: نص اختياري كيبان تحت العنوان
 */
object VersionGate {

    const val DOC_COLLECTION = "app_config"
    const val DOC_ID = "version"
    const val FIELD_MIN = "minVersionCode"
    const val FIELD_MESSAGE = "message"

    /** أقصى وقت كنسناو فيه الإعدادات قبل ما نكملو بلا بوابة */
    private const val READ_TIMEOUT_MS = 2000L

    data class Decision(val minVersionCode: Long, val message: String)

    /**
     * القرار الصافي بلا شبكة: كيرجع الحد الأدنى إلا كانت النسخة قديمة، وإلا null.
     * null فكل الحالات اللي ما عرفناش فيها: قيمة ناقصة، ماشي رقم، صفر، سالبة.
     */
    fun decide(raw: Any?, messageRaw: Any?, currentVersionCode: Int): Decision? {
        val min = when (raw) {
            is Long -> raw
            is Int -> raw.toLong()
            is Number -> raw.toLong()
            is String -> raw.trim().toLongOrNull()
            else -> null
        } ?: return null
        if (min <= 0L) return null
        if (currentVersionCode.toLong() >= min) return null
        val msg = (messageRaw as? String)?.trim().orEmpty()
        return Decision(min, msg)
    }

    /**
     * قراية الإعدادات من الكاش أولا، ومن السيرفر بمهلة قصيرة.
     * أي خطأ (كوطا، شبكة، صلاحيات، وثيقة ناقصة) = null، يعني ما كاين حتى بوابة.
     */
    suspend fun check(context: Context): Decision? = withContext(Dispatchers.IO) {
        try {
            val doc = Firebase.firestore.collection(DOC_COLLECTION).document(DOC_ID)
            val cached = try {
                doc.get(Source.CACHE).await()
            } catch (_: Exception) {
                null
            }
            val snap = if (cached != null && cached.exists()) cached else {
                withTimeoutOrNull(READ_TIMEOUT_MS) {
                    try {
                        doc.get(Source.SERVER).await()
                    } catch (_: Exception) {
                        null
                    }
                } ?: cached
            }
            if (snap == null || !snap.exists()) return@withContext null
            decide(snap.get(FIELD_MIN), snap.get(FIELD_MESSAGE), currentVersionCode(context))
        } catch (_: Throwable) {
            // أي شي آخر: ما كنقفلوش التطبيق
            null
        }
    }

    fun currentVersionCode(context: Context): Int = try {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (android.os.Build.VERSION.SDK_INT >= 28) info.longVersionCode.toInt()
        else @Suppress("DEPRECATION") info.versionCode
    } catch (_: Exception) {
        0
    }

    /** رابط صفحة التطبيق فـGoogle Play */
    const val PLAY_URL = "https://play.google.com/store/apps/details?id=com.etudiantsdroitmaroc.app"
}
