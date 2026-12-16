package com.etudiantsdroitmaroc.app.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

/**
 * إعدادات المحادثة ديال المستعمل نفسه: الكتم، الخلفية، وقت المسح، والإخفاء من اللائحة.
 * كلشي كيتخزن تحت users/{uid}/chat_settings/{threadId}، وصاحب الحساب وحدو كيقراه ويكتبو،
 * باش الخلفية والكتم ديالك ما يتبدلوش عند الطرف الآخر.
 */
data class ChatSettings(
    val muted: Boolean = false,
    val background: String = "",
    val clearedAt: Long = 0L,
    val hidden: Boolean = false
)

class ChatSettingsRepository {

    private val firestore = Firebase.firestore
    private val myUid get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    private fun doc(threadId: String) = firestore.collection("users").document(myUid)
        .collection("chat_settings").document(threadId)

    suspend fun get(threadId: String): ChatSettings = try {
        fromDoc(doc(threadId).get().await())
    } catch (e: Exception) {
        if (e is kotlinx.coroutines.CancellationException) throw e
        ChatSettings()
    }

    /** إعدادات كل المحادثات مرة وحدة: كنستعملوها باش نخبيو المحادثات المحذوفة من اللائحة */
    suspend fun getAll(): Map<String, ChatSettings> = try {
        firestore.collection("users").document(myUid).collection("chat_settings")
            .get().await().documents.associate { it.id to fromDoc(it) }
    } catch (e: Exception) {
        if (e is kotlinx.coroutines.CancellationException) throw e
        emptyMap()
    }

    suspend fun setMuted(threadId: String, muted: Boolean) =
        patch(threadId, mapOf("muted" to muted))

    suspend fun setBackground(threadId: String, key: String) =
        patch(threadId, mapOf("background" to key))

    suspend fun setClearedAt(threadId: String, at: Long) =
        patch(threadId, mapOf("clearedAt" to at))

    suspend fun setHidden(threadId: String, hidden: Boolean) =
        patch(threadId, mapOf("hidden" to hidden))

    /** كتابة حقل ولا جوج بلا ما نمسحو الباقي */
    private suspend fun patch(threadId: String, fields: Map<String, Any>) {
        doc(threadId).set(fields, SetOptions.merge()).await()
    }

    private fun fromDoc(d: com.google.firebase.firestore.DocumentSnapshot) = ChatSettings(
        muted = d.getBoolean("muted") ?: false,
        background = d.getString("background").orEmpty(),
        clearedAt = d.getLong("clearedAt") ?: 0L,
        hidden = d.getBoolean("hidden") ?: false
    )
}
