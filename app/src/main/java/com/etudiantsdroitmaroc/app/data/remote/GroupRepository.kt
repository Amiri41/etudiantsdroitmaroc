package com.etudiantsdroitmaroc.app.data.remote

import com.etudiantsdroitmaroc.app.data.model.ForumGroup
import com.etudiantsdroitmaroc.app.data.model.GroupMessage
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import com.etudiantsdroitmaroc.app.utils.PushNotifier
import com.etudiantsdroitmaroc.app.utils.getFast
import kotlinx.coroutines.tasks.await

class GroupRepository {

    private val firestore = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()
    private val myUid get() = auth.currentUser?.uid.orEmpty()

    /**
     * [manualJoin] = true: الانضمام بموافقة أدمين المجموعة (طلب)، وإلا كيدخل الطالب مباشرة.
     * المجموعة كتبقى باينة للجميع فهاد الحالتين — هادشي هو المهم عند صاحب التطبيق.
     */
    suspend fun createGroup(
        name: String,
        description: String,
        iconUrl: String,
        manualJoin: Boolean = true
    ): String {
        val docRef = firestore.collection("forum_groups").document()
        val group = ForumGroup(
            id = docRef.id,
            name = name,
            description = description,
            iconUrl = iconUrl,
            creatorUid = myUid,
            creatorName = auth.currentUser?.displayName ?: "",
            memberUids = listOf(myUid),
            joinMode = if (manualJoin) ForumGroup.JOIN_MODE_MANUAL else ForumGroup.JOIN_MODE_AUTO,
            isPrivate = false
        )
        docRef.set(group).await()
        return docRef.id
    }

    /**
     * المجموعات: الكاش أولا (بلا قراءات)، وإلا السيرفر.
     *
     * استعلام واحد على كل المجموعات: كل مجموعة كتبان للطالب باش يشوفها ويطلب الانضمام،
     * ماشي غير اللي هو عضو فيها. القواعد كتسمح بالقراية لأي حساب مسجل، والرسائل كتبقى
     * محمية (غير الأعضاء كيقراوها).
     *
     * إلا رفض السيرفر الاستعلام كامل (قواعد قديمة/وثيقة ممنوعة)، كنرجعو للطريقة القديمة:
     * مجموعتين، العامة واللي أنا عضو فيها، باش الشاشة ما تبقاش خاوية.
     */
    suspend fun getGroups(source: com.google.firebase.firestore.Source? = null): List<ForumGroup> {
        val allQ = firestore.collection("forum_groups")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(GROUPS_LIMIT)
        val docs: List<com.google.firebase.firestore.DocumentSnapshot> = try {
            if (source != null) allQ.get(source).await().documents else allQ.getFast().documents
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            legacyGroupDocs(source)
        }
        // المعرّف كيتاخد من الوثيقة نفسها إلا كان الحقل id ناقص.
        // بلا هادشي كل المجموعات اللي بلا id كتولي "" وdistinctBy كتخلي وحدة بركة فالشاشة.
        return docs
            .mapNotNull { doc ->
                doc.toObject(ForumGroup::class.java)?.also { if (it.id.isBlank()) it.id = doc.id }
            }
            // المخفية (من لوحة التحكم) ما كتبانش فاللائحة، لكن كتبان لعضوها باش ما يضيعش
            .filter { !it.hidden || it.memberUids.contains(myUid) }
            .distinctBy { it.id }
            .sortedByDescending { it.createdAt }
    }

    /** الطريقة القديمة: المجموعات العامة + اللي أنا عضو فيها (استعلامين). */
    private suspend fun legacyGroupDocs(
        source: com.google.firebase.firestore.Source? = null
    ): List<com.google.firebase.firestore.DocumentSnapshot> {
        val publicQ = firestore.collection("forum_groups")
            .whereEqualTo("isPrivate", false)
            .orderBy("createdAt", Query.Direction.DESCENDING)
        val mineQ = firestore.collection("forum_groups")
            .whereArrayContains("memberUids", myUid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
        val publicDocs = if (source != null) publicQ.get(source).await() else publicQ.getFast()
        val mineDocs = if (source != null) mineQ.get(source).await() else mineQ.getFast()
        return publicDocs.documents + mineDocs.documents
    }

    /** أول تحميل: كاش، وإلا سيرفر */
    suspend fun getGroupsCachedFirst(): List<ForumGroup> {
        val cached = try {
            getGroups(com.google.firebase.firestore.Source.CACHE)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            emptyList()
        }
        return if (cached.isNotEmpty()) cached else getGroups(com.google.firebase.firestore.Source.SERVER)
    }

    /** نتيجة محاولة الانضمام: دخل مباشرة، ولا تصيفط طلب، ولا كان ديجا عضو/طالب */
    enum class JoinOutcome { JOINED, REQUESTED, ALREADY_MEMBER, ALREADY_REQUESTED }

    /**
     * زر الانضمام: كيتصرف حسب طريقة انضمام المجموعة.
     * تلقائي = كيزيد راسو فالأعضاء، بموافقة = كيزيد راسو فالطلبات وكيتسنى الأدمين.
     */
    suspend fun joinOrRequest(group: ForumGroup): JoinOutcome {
        if (isMember(group)) return JoinOutcome.ALREADY_MEMBER
        if (group.pendingUids.contains(myUid)) return JoinOutcome.ALREADY_REQUESTED
        return if (group.manualJoin) {
            requestJoin(group.id)
            JoinOutcome.REQUESTED
        } else {
            joinGroup(group.id)
            JoinOutcome.JOINED
        }
    }

    suspend fun joinGroup(groupId: String) {
        firestore.collection("forum_groups").document(groupId)
            .update("memberUids", FieldValue.arrayUnion(myUid))
            .await()
    }

    /** طلب انضمام: كيمشي لأدمين المجموعة باش يقبل ولا يرفض */
    suspend fun requestJoin(groupId: String) {
        firestore.collection("forum_groups").document(groupId)
            .update("pendingUids", FieldValue.arrayUnion(myUid))
            .await()
    }

    /** الطالب كيسحب طلبو (زر «طلب مرسل» كيتكليكى عليه) */
    suspend fun cancelJoinRequest(groupId: String) {
        firestore.collection("forum_groups").document(groupId)
            .update("pendingUids", FieldValue.arrayRemove(myUid))
            .await()
    }

    /** طريقة الانضمام: الأدمين فقط (القواعد كتتحقق من هادشي) */
    suspend fun setJoinMode(groupId: String, manualJoin: Boolean) {
        firestore.collection("forum_groups").document(groupId)
            .update(
                "joinMode",
                if (manualJoin) ForumGroup.JOIN_MODE_MANUAL else ForumGroup.JOIN_MODE_AUTO
            )
            .await()
    }

    /** بروفيلات اللي طالبين الانضمام (باش الأدمين يشوف شكون قبل ما يقبل) */
    suspend fun getPendingProfiles(group: ForumGroup): List<UserProfile> =
        group.pendingUids.take(PENDING_PROFILES_LIMIT).mapNotNull { uid ->
            try {
                firestore.collection("users").document(uid).getFast()
                    .toObject(UserProfile::class.java)?.also { if (it.uid.isBlank()) it.uid = uid }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                null
            }
        }

    suspend fun approveMember(groupId: String, uid: String) {
        firestore.collection("forum_groups").document(groupId)
            .update(
                "memberUids", FieldValue.arrayUnion(uid),
                "pendingUids", FieldValue.arrayRemove(uid)
            )
            .await()
    }

    suspend fun rejectMember(groupId: String, uid: String) {
        firestore.collection("forum_groups").document(groupId)
            .update("pendingUids", FieldValue.arrayRemove(uid))
            .await()
    }

    /** ترقية عضو لأدمين */
    suspend fun promoteToAdmin(groupId: String, uid: String) {
        firestore.collection("forum_groups").document(groupId)
            .update("adminUids", FieldValue.arrayUnion(uid))
            .await()
    }

    suspend fun leaveGroup(groupId: String) {
        firestore.collection("forum_groups").document(groupId)
            .update("memberUids", FieldValue.arrayRemove(myUid))
            .await()
    }

    fun isMember(group: ForumGroup): Boolean = group.memberUids.contains(myUid)

    /** آخر [limit] رسالة (الأحدث من التحت)، مرتّبة من القديم للجديد */
    suspend fun getGroupMessages(groupId: String, limit: Long = 80L): List<GroupMessage> {
        val snapshot = firestore.collection("forum_groups").document(groupId)
            .collection("messages")
            .orderBy("sentAt", Query.Direction.DESCENDING)
            .limit(limit)
            .getFast()
        return snapshot.toObjects<GroupMessage>().sortedBy { it.sentAt }
    }

    suspend fun sendGroupTextMessage(
        groupId: String,
        text: String,
        replyToId: String = "",
        replyText: String = ""
    ) {
        val user = auth.currentUser ?: return
        val docRef = firestore.collection("forum_groups").document(groupId)
            .collection("messages").document()
        val message = GroupMessage(
            id = docRef.id,
            senderUid = user.uid,
            senderName = user.displayName ?: "",
            senderPhoto = user.photoUrl?.toString() ?: "",
            text = text,
            type = "text",
            replyToId = replyToId,
            replyText = replyText
        )
        docRef.set(message).await()
        touchGroup(groupId, text)
        notifyGroup(groupId, text)
    }

    suspend fun sendGroupImageMessage(
        groupId: String,
        imageUrl: String,
        replyToId: String = "",
        replyText: String = ""
    ) {
        val user = auth.currentUser ?: return
        val docRef = firestore.collection("forum_groups").document(groupId)
            .collection("messages").document()
        val message = GroupMessage(
            id = docRef.id,
            senderUid = user.uid,
            senderName = user.displayName ?: "",
            senderPhoto = user.photoUrl?.toString() ?: "",
            type = "image",
            imageUrl = imageUrl,
            replyToId = replyToId,
            replyText = replyText
        )
        docRef.set(message).await()
        touchGroup(groupId, "📷 صورة")
        notifyGroup(groupId, "📷 صورة")
    }

    /** كيحدث آخر رسالة فالوثيقة ديال المجموعة وكيزيد عداد غير مقروء عند كل عضو آخر */
    private suspend fun touchGroup(groupId: String, preview: String) {
        val group = getGroup(groupId) ?: return
        // المجموعات الخاصة: ما كنكتبوش نص آخر رسالة فالوثيقة العمومية، حيت أي واحد مسجل
        // كيقراها. الأعضاء كيشوفو عوضها وصف المجموعة فالسطر، والعداد كيبقى خدام.
        val publicPreview = if (group.isPrivate) "" else preview
        val updates = mutableMapOf<String, Any>(
            "lastMessage" to publicPreview,
            "lastMessageAt" to System.currentTimeMillis(),
            "lastSenderUid" to myUid
        )
        group.memberUids.filter { it != myUid }.forEach { uid ->
            updates["unreadCounts.$uid"] = FieldValue.increment(1)
        }
        firestore.collection("forum_groups").document(groupId).update(updates).await()
    }

    /** مؤشر "كيكتب..." فالمجموعة: وقت آخر كتابة + الاسم */
    fun setTyping(groupId: String) {
        val name = auth.currentUser?.displayName.orEmpty()
        firestore.collection("forum_groups").document(groupId)
            .update(
                mapOf(
                    "typing.$myUid" to System.currentTimeMillis(),
                    "typingNames.$myUid" to name
                )
            )
    }

    /** ملي كيحل العضو المجموعة: العداد ديالو كيصفر */
    suspend fun markGroupRead(groupId: String) {
        try {
            firestore.collection("forum_groups").document(groupId)
                .update(
                    mapOf(
                        "unreadCounts.$myUid" to 0L,
                        "readAt.$myUid" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                ).await()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            // ما كنكسرش الشاشة إلا فشل تصفير العداد
        }
    }

    /** إشعار للأعضاء الآخرين: كيتصيفط للـ Worker اللي كيتأكد من العضوية وكيجيب التوكنات */
    private suspend fun notifyGroup(groupId: String, preview: String) {
        try {
            PushNotifier.sendGroup(groupId, auth.currentUser?.displayName ?: "", preview)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            // الإشعار ماشي ضروري: ما كنكسرش الإرسال
        }
    }

    suspend fun deleteGroupMessage(groupId: String, messageId: String) {
        firestore.collection("forum_groups").document(groupId)
            .collection("messages").document(messageId).delete().await()
    }

    fun isGroupAdmin(group: ForumGroup): Boolean =
        group.creatorUid == myUid || group.adminUids.contains(myUid)

    /** وثيقة المجموعة. إلا كانت المجموعة خاصة وأنا ماشي عضو، القواعد كترفض القراية:
     *  كنرجعو null عوض ما نرميو استثناء ونكسرو الشاشة. */
    suspend fun getGroup(groupId: String): ForumGroup? {
        return try {
            firestore.collection("forum_groups").document(groupId).getFast()
                .toObject(ForumGroup::class.java)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            null
        }
    }

    suspend fun getGroupMembers(groupId: String): List<UserProfile> {
        val group = getGroup(groupId) ?: return emptyList()
        return group.memberUids.mapNotNull { uid ->
            try {
                firestore.collection("users").document(uid).getFast()
                    .toObject(UserProfile::class.java)
            } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
                null
            }
        }
    }

    /** الأدمين (منشئ المجموعة) فقط يقدر يعدل الاسم/الوصف/الصورة */
    suspend fun updateGroupInfo(groupId: String, name: String, description: String, iconUrl: String) {
        val updates = mutableMapOf<String, Any>(
            "name" to name,
            "description" to description
        )
        if (iconUrl.isNotEmpty()) updates["iconUrl"] = iconUrl
        firestore.collection("forum_groups").document(groupId).update(updates).await()
    }

    /** الأدمين كيقدر يحيد أي عضو (حظر من المجموعة) */
    suspend fun removeMember(groupId: String, uid: String) {
        firestore.collection("forum_groups").document(groupId)
            .update("memberUids", FieldValue.arrayRemove(uid))
            .await()
    }

    /** حذف المجموعة كاملة (الأدمين فقط) - كيمسح الرسائل والمجموعة نفسها */
    suspend fun deleteGroup(groupId: String) {
        val messages = firestore.collection("forum_groups").document(groupId)
            .collection("messages").get().await()
        val batch = firestore.batch()
        messages.documents.forEach { batch.delete(it.reference) }
        batch.delete(firestore.collection("forum_groups").document(groupId))
        batch.commit().await()
    }

    companion object {
        /** سقف لائحة المجموعات: قراية واحدة محدودة، ماشي المجموعة كاملة */
        private const val GROUPS_LIMIT = 200L
        private const val PENDING_PROFILES_LIMIT = 50
    }
}
