package com.etudiantsdroitmaroc.app.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

/**
 * طلبات ترويج الخدمات: كل طلب كيتسجل فـ promotion_requests، والأدمين وحدو هو اللي كيقراها
 * وكيبدل الحالة ديالها. الإيميل بقى كطريق ثاني إلا فشل التسجيل.
 */
class PromotionRepository {

    private val firestore = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()

    companion object {
        const val COLLECTION = "promotion_requests"

        /** الحالة الأولى ديال أي طلب جديد */
        const val STATUS_NEW = "جديد"
    }

    /**
     * كيسجل الطلب فـ Firestore وكيرجع الـ id ديال الوثيقة.
     * إلا فشل التسجيل كيرمي exception، باش الشاشة ما تقولش للمستخدم "تصيفط" وهو ما تصيفط والو.
     */
    suspend fun create(serviceName: String, description: String, contact: String): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("ما كاينش حساب مسجل")
        val doc = firestore.collection(COLLECTION).document()
        val data = mapOf(
            "serviceName" to serviceName,
            "description" to description,
            "contact" to contact,
            "authorUid" to user.uid,
            "authorName" to myName(user.uid),
            "createdAt" to FieldValue.serverTimestamp(),
            "status" to STATUS_NEW
        )
        doc.set(data).await()
        return doc.id
    }

    /** اسم صاحب الطلب، وإلا ما لقيناهش كنخليو الخانة خاوية */
    private suspend fun myName(uid: String): String {
        return try {
            val snap = firestore.collection("users").document(uid).get().await()
            snap.getString("name")?.takeIf { it.isNotBlank() } ?: ""
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            ""
        }
    }
}
