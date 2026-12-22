package com.etudiantsdroitmaroc.app.data.remote

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import com.etudiantsdroitmaroc.app.data.model.ChatMessage
import com.etudiantsdroitmaroc.app.data.model.ChatThread
import com.etudiantsdroitmaroc.app.data.model.FriendRequest
import com.etudiantsdroitmaroc.app.data.model.SentRequest
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.utils.PushNotifier
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import com.etudiantsdroitmaroc.app.data.local.toLocal
import com.etudiantsdroitmaroc.app.utils.getFast
import com.etudiantsdroitmaroc.app.utils.getFastStrict
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class ChatRepository {

    private val firestore = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()

    private val myUid get() = auth.currentUser?.uid.orEmpty()

    suspend fun getMyThreads(): List<ChatThread> {
        val blocked = getBlockedUids()
        // المحادثات اللي حيدها المستخدم من عندو (حذف المحادثة) ما كتبانش ف اللائحة
        val settings = ChatSettingsRepository().getAll()
        val snapshot = firestore.collection("chat_threads")
            .whereArrayContains("participantUids", myUid)
            .orderBy("lastMessageAt", Query.Direction.DESCENDING)
            .getFastStrict() // ما كنخبيوش أخطاء الصلاحيات/الـ index: كتبان للمستخدم عوض لائحة فارغة
        // المعرّف كيتاخد من الوثيقة نفسها: بعض المحادثات القديمة ما فيهاش خانة "id"،
        // وكانت كتولي عندها معرّف فارغ (الضغط على الصف ما كيحلش المحادثة، والإخفاء ما كيتطبقش).
        return snapshot.documents.mapNotNull { d ->
            val thread = d.toObject(ChatThread::class.java) ?: return@mapNotNull null
            if (thread.id.isEmpty()) thread.id = d.id
            thread
        }.filter { thread ->
            val otherUid = thread.participantUids.firstOrNull { it != myUid }
            val hidden = settings[thread.id]?.hidden == true
            !hidden && (otherUid == null || !blocked.contains(otherUid))
        }
    }

    suspend fun getUserProfile(uid: String): UserProfile? {
        val doc = firestore.collection("users").document(uid).getFast()
        return doc.toObject<UserProfile>()
    }

    suspend fun isFriend(otherUid: String): Boolean {
        val doc = firestore.collection("users").document(myUid)
            .collection("friends").document(otherUid).getFast()
        return doc.exists()
    }

    /** إضافة صداقة متبادلة (كتنعمل غير من داخل acceptFriendRequest بعد القبول) */
    suspend fun addFriend(otherUid: String) {
        val batch = firestore.batch()
        batch.set(
            firestore.collection("users").document(myUid).collection("friends").document(otherUid),
            mapOf("addedAt" to System.currentTimeMillis())
        )
        batch.set(
            firestore.collection("users").document(otherUid).collection("friends").document(myUid),
            mapOf("addedAt" to System.currentTimeMillis())
        )
        batch.commit().await()
    }

    /** بحال فيسبوك: كنبعتو طلب صداقة، ماشي صداقة مباشرة */
    suspend fun sendFriendRequest(otherUid: String) {
        val myProfile = getUserProfile(myUid)
        val request = FriendRequest(
            fromUid = myUid,
            fromName = myProfile?.name ?: (auth.currentUser?.displayName ?: ""),
            fromPhoto = myProfile?.photoUrl ?: ""
        )
        firestore.collection("users").document(otherUid)
            .collection("incoming_requests").document(myUid)
            .set(request).await()

        try {
            PushNotifier.sendFriendRequest(otherUid, request.fromName, "بعث ليك طلب صداقة 👋")
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
        }
    }

    /** واش كاين طلب صداقة معلق مني للشخص هادا */
    suspend fun hasPendingRequestTo(otherUid: String): Boolean {
        return try {
            firestore.collection("users").document(otherUid)
                .collection("incoming_requests").document(myUid).getFast().exists()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            false
        }
    }

    suspend fun getIncomingRequests(): List<FriendRequest> {
        val snapshot = firestore.collection("users").document(myUid)
            .collection("incoming_requests")
            .getFast()
        return snapshot.toObjects()
    }

    suspend fun acceptFriendRequest(fromUid: String) {
        addFriend(fromUid)
        firestore.collection("users").document(myUid)
            .collection("incoming_requests").document(fromUid).delete().await()
    }

    suspend fun declineFriendRequest(fromUid: String) {
        firestore.collection("users").document(myUid)
            .collection("incoming_requests").document(fromUid).delete().await()
    }

    /** كنلغيو طلب الصداقة اللي بعتناه (من جهة المُرسل) - الدردشة كتبقى ممكنة فأي وقت بحال واتساب */
    suspend fun cancelFriendRequest(otherUid: String) {
        firestore.collection("users").document(otherUid)
            .collection("incoming_requests").document(myUid).delete().await()
    }

    /**
     * الطلبات اللي بعتها المستخدم ومازال ما تجاوبو عليهاش.
     * كل طلب مخزن تحت users/{toUid}/incoming_requests/{myUid}، حيتاش كنقراوه بـ collection group
     * وناخدو toUid من مسار الوثيقة. خاص هاد الاستعلام: rules match للـ collection group
     * و index على fromUid.
     */
    suspend fun getSentRequests(): List<SentRequest> {
        return try {
            val snap = firestore.collectionGroup("incoming_requests")
                .whereEqualTo("fromUid", myUid)
                .getFast()
            snap.documents.mapNotNull { doc ->
                val toUid = doc.reference.parent.parent?.id ?: return@mapNotNull null
                SentRequest(
                    toUid = toUid,
                    timestamp = doc.getLong("timestamp") ?: 0L
                )
            }.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            android.util.Log.e("EDM", "sent requests failed: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun getIncomingRequestsCount(): Int {
        return try {
            firestore.collection("users").document(myUid)
                .collection("incoming_requests").getFast().size()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            0
        }
    }

    suspend fun removeFriend(otherUid: String) {
        val batch = firestore.batch()
        batch.delete(firestore.collection("users").document(myUid).collection("friends").document(otherUid))
        batch.delete(firestore.collection("users").document(otherUid).collection("friends").document(myUid))
        batch.commit().await()
    }

    /** حجم صفحة الأشخاص (اقتراحات/أصدقاء) */
    private val peoplePageSize = 20L

    data class UsersPage(val users: List<UserProfile>, val cursor: DocumentSnapshot?, val hasMore: Boolean)
    data class UidsPage(val uids: List<String>, val cursor: DocumentSnapshot?, val hasMore: Boolean)

    /**
     * صفحة من 20 مستعمل (اقتراحات)، من بعد [cursor].
     * [source] = CACHE كتقرا من الكاش (بلا قراءات)، وإلا getFast.
     */
    suspend fun getUsersPage(
        cursor: DocumentSnapshot? = null,
        source: Source? = null
    ): UsersPage {
        var q = firestore.collection("users")
            .orderBy(FieldPath.documentId())
            .limit(peoplePageSize + 1)
        cursor?.let { q = q.startAfter(it) }
        val docs = (if (source != null) q.get(source).await() else q.getFast()).documents
        val blocked = getBlockedUids()
        val page = docs.take(peoplePageSize.toInt())
        val users = page.mapNotNull { it.toObject(UserProfile::class.java) }
            .filter { it.uid != myUid && !blocked.contains(it.uid) }
        return UsersPage(users, page.lastOrNull(), docs.size > peoplePageSize)
    }

    /** صفحة من 20 صديق (معرّفات)، من بعد [cursor] */
    suspend fun getFriendUidsPage(
        cursor: DocumentSnapshot? = null,
        source: Source? = null
    ): UidsPage {
        var q = firestore.collection("users").document(myUid)
            .collection("friends")
            .orderBy(FieldPath.documentId())
            .limit(peoplePageSize + 1)
        cursor?.let { q = q.startAfter(it) }
        val docs = (if (source != null) q.get(source).await() else q.getFast()).documents
        val page = docs.take(peoplePageSize.toInt())
        return UidsPage(page.map { it.id }, page.lastOrNull(), docs.size > peoplePageSize)
    }

    /** بروفايلات صفحة من الأصدقاء (قراءة لكل واحد) */
    suspend fun getProfiles(uids: List<String>, source: Source? = null): List<UserProfile> {
        if (uids.isEmpty()) return emptyList()
        return coroutineScope {
            uids.map { uid ->
                async {
                    try {
                        val ref = firestore.collection("users").document(uid)
                        (if (source != null) ref.get(source).await() else ref.getFast())
                            .toObject(UserProfile::class.java)
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        null
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }

    suspend fun getMyFriendsUids(): Set<String> {
        val snapshot = firestore.collection("users").document(myUid)
            .collection("friends").getFast()
        return snapshot.documents.map { it.id }.toSet()
    }

    suspend fun blockUser(otherUid: String) {
        firestore.collection("users").document(myUid)
            .collection("blocked").document(otherUid)
            .set(mapOf("blockedAt" to System.currentTimeMillis())).await()
    }

    suspend fun unblockUser(otherUid: String) {
        firestore.collection("users").document(myUid)
            .collection("blocked").document(otherUid).delete().await()
    }

    suspend fun getBlockedUids(): Set<String> {
        val snapshot = firestore.collection("users").document(myUid)
            .collection("blocked").getFast()
        return snapshot.documents.map { it.id }.toSet()
    }

    /**
     * مسح محتوى المحادثة عندي أنا وحدي: كنحطو وقت المسح فإعداداتي،
     * والرسائل اللي قبل هاد الوقت ما بقاتش كتبان ليا. الطرف الآخر ما كيتأثرش.
     */
    suspend fun clearChatForMe(threadId: String) {
        ChatSettingsRepository().setClearedAt(threadId, System.currentTimeMillis())
    }

    suspend fun getOrCreateThread(otherUid: String, otherName: String): String {
        val threadId = listOf(myUid, otherUid).sorted().joinToString("_")
        val docRef = firestore.collection("chat_threads").document(threadId)
        // قراءة مضمونة من السيرفر. قبل، فالمهلة كنرجعو لكاش فارغ ونكتبو المحادثة من جديد (كنمسحو lastMessage والعدادات)
        val existing = try {
            docRef.getFastStrict()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            null // ما قدرناش نتأكدو
        }
        if (existing?.exists() == true) return threadId

        val myName = auth.currentUser?.displayName ?: ""
        if (existing != null) {
            // السيرفر أكد بلي المحادثة ما كايناش: إنشاء كامل
            val thread = ChatThread(
                id = threadId,
                participantUids = listOf(myUid, otherUid),
                participantNames = mapOf(myUid to myName, otherUid to otherName)
            )
            docRef.set(thread).await()
        } else {
            // ما تأكدناش: كنكتبو غير بيانات التعريف (merge) باش ما نمسحو محادثة موجودة
            docRef.set(
                mapOf(
                    "id" to threadId,
                    "participantUids" to listOf(myUid, otherUid),
                    "participantNames" to mapOf(myUid to myName, otherUid to otherName)
                ),
                SetOptions.merge()
            ).await()
        }
        return threadId
    }

    private suspend fun notifyOtherParticipant(threadId: String, previewText: String, messageId: String = "") {
        try {
            val myName = auth.currentUser?.displayName ?: "رسالة جديدة"
            // الـ Worker كيتحقق من المحادثة ويجيب توكن الطرف الآخر بنفسو
            PushNotifier.sendChat(threadId, myName, previewText, messageId)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            // الإشعار ماشي ضروري: نتجاهلو الخطأ
        }
    }

    /** حذف رسالة للجميع (القواعد كتسمح لمشارك فالمحادثة) */
    suspend fun deleteMessage(threadId: String, messageId: String) {
        firestore.collection("chat_threads").document(threadId)
            .collection("messages").document(messageId).delete().await()
    }

    /** مؤشر "كيكتب..." كيتخزن فوثيقة المحادثة بوقت آخر كتابة */
    fun setTyping(threadId: String) {
        firestore.collection("chat_threads").document(threadId)
            .update("typing.$myUid", System.currentTimeMillis())
    }

    suspend fun sendImageMessage(threadId: String, imageUrl: String, forwarded: Boolean = false) {
        val otherUid = getOtherParticipantUid(threadId)
        val message = ChatMessage(
            senderUid = myUid,
            type = "image",
            imageUrl = imageUrl,
            forwarded = forwarded,
            participantUids = listOfNotNull(myUid, otherUid)
        )
        val docRef = firestore.collection("chat_threads").document(threadId)
            .collection("messages").document()
        message.id = docRef.id
        docRef.set(message).await()

        val updates = mutableMapOf<String, Any>(
            "lastMessage" to "📷 صورة",
            "lastMessageAt" to System.currentTimeMillis(),
            "lastSenderUid" to myUid
        )
        if (otherUid != null) {
            updates["unreadCounts.$otherUid"] = com.google.firebase.firestore.FieldValue.increment(1)
        }
        firestore.collection("chat_threads").document(threadId).update(updates).await()

        notifyOtherParticipant(threadId, "📷 صورة", message.id)
    }

    /**
     * معرّف رسالة جديدة قبل الكتابة، باش الواجهة تقدر تخزن الرسالة محليا بحالة "ما صيفطاتش"
     * بنفس المعرّف وإلا فشل الإرسال (وإلا عاودات، كتبقى نفس الوثيقة، بلا تكرار).
     */
    fun newMessageId(threadId: String): String =
        firestore.collection("chat_threads").document(threadId)
            .collection("messages").document().id

    /**
     * إرسال نص. [messageId] فارغ = معرّف جديد.
     * ملي كتكون الشبكة مقطوعة، Firestore كيحط الكتابة فالطابور ديالو ويعاود يرسلها بوحدو ملي ترجع،
     * بنفس المعرّف: ما كيتزادش تكرار. اللي كيرجع بخطأ هو غير الرفض (صلاحيات، بيانات) وهادشي
     * اللي كيتسجل بحالة failed فالتخزين المحلي.
     */
    suspend fun sendMessage(
        threadId: String,
        text: String,
        replyToId: String = "",
        replyText: String = "",
        forwarded: Boolean = false,
        messageId: String = ""
    ): String {
        val otherUid = getOtherParticipantUid(threadId)
        val message = ChatMessage(
            senderUid = myUid,
            text = text,
            replyToId = replyToId,
            replyText = replyText,
            forwarded = forwarded,
            participantUids = listOfNotNull(myUid, otherUid)
        )
        val collection = firestore.collection("chat_threads").document(threadId).collection("messages")
        val docRef = if (messageId.isEmpty()) collection.document() else collection.document(messageId)
        message.id = docRef.id
        docRef.set(message).await()

        // الرسالة تسجلت: هاد الخطوات (آخر رسالة، العداد، الإشعار) ما خاصهاش تعتبر الرسالة فاشلة
        try {
            val updates = mutableMapOf<String, Any>(
                "lastMessage" to text,
                "lastMessageAt" to System.currentTimeMillis(),
                "lastSenderUid" to myUid
            )
            if (otherUid != null) {
                updates["unreadCounts.$otherUid"] = com.google.firebase.firestore.FieldValue.increment(1)
            }
            firestore.collection("chat_threads").document(threadId).update(updates).await()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            android.util.Log.w("EDM", "thread update after send failed", e)
        }

        notifyOtherParticipant(threadId, text, message.id)
        return docRef.id
    }

    /**
     * ملي المستخدم كيشوف المحادثة: الرسائل الواردة كتولي "تمت قراءتها" (✓✓ زرقاء عند المرسل).
     * كنحدثو غير الرسائل اللي ما تقراوش (وكنزيدو وقت الوصول إلا ما كانش).
     */
    suspend fun markIncomingMessagesSeen(threadId: String, messages: List<ChatMessage>) {
        val pending = messages.filter { it.senderUid != myUid && !it.seen && it.id.isNotEmpty() }
        if (pending.isEmpty()) return
        try {
            val now = System.currentTimeMillis()
            val batch = firestore.batch()
            pending.forEach { m ->
                val ref = firestore.collection("chat_threads").document(threadId)
                    .collection("messages").document(m.id)
                val updates = mutableMapOf<String, Any>("seen" to true, "seenAt" to now)
                if (m.deliveredAt == 0L) updates["deliveredAt"] = now
                batch.update(ref, updates)
            }
            batch.commit().await()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            // ما نكسروش الدردشة إلا فشل التحديث (مثلا القواعد مازال ما تنشراتش)
        }
    }

    /**
     * رسالة وصلات عبر الإشعار: كنجيبوها من السيرفر ونخزنوها فالهاتف (بحال واتساب) وكنعلمو المرسل بـ "وصلات".
     * كتخدم حتى إلا كان التطبيق مسدود (ما كاينش مستمع).
     */
    suspend fun storeIncomingMessageLocally(context: android.content.Context, threadId: String, messageId: String) {
        if (threadId.isEmpty() || messageId.isEmpty()) return
        try {
            val doc = firestore.collection("chat_threads").document(threadId)
                .collection("messages").document(messageId)
                .get(com.google.firebase.firestore.Source.SERVER).await()
            val message = doc.toObject<ChatMessage>()
            if (message != null && message.senderUid != myUid) {
                message.id = doc.id
                com.etudiantsdroitmaroc.app.data.local.ChatLocalDatabase.getInstance(context).messageDao()
                    .upsertAll(listOf(message.toLocal(threadId, pending = false)))
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            android.util.Log.w("EDM", "store incoming message failed", e)
        }
        markMessageDelivered(threadId, messageId)
    }

    /** وصلات الرسالة لتطبيق المستقبل (كيتنادى من استقبال الإشعار): ✓✓ رمادية عند المرسل */
    suspend fun markMessageDelivered(threadId: String, messageId: String) {
        if (threadId.isEmpty() || messageId.isEmpty()) return
        try {
            val ref = firestore.collection("chat_threads").document(threadId)
                .collection("messages").document(messageId)
            ref.update("deliveredAt", System.currentTimeMillis()).await()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
        }
    }

    private suspend fun getOtherParticipantUid(threadId: String): String? {
        // معرّف المحادثة = UID جوج مرتبين بينهم "_" (شوف getOrCreateThread): كنستخرجو الآخر بلا شبكة.
        // قبل، كنقراو الوثيقة بـ getFast وفغياب الكاش كنرجعو null، والرسالة كتتسجل بلا الطرف الآخر فـ participantUids
        // (يعني ما يقدرش يقراها حسب القواعد، وما كيتزادش عداد ولا إشعار).
        val parts = threadId.split("_")
        if (parts.size == 2 && myUid in parts) {
            val other = if (parts[0] == myUid) parts[1] else parts[0]
            if (other.isNotEmpty() && other != myUid) return other
        }
        val doc = firestore.collection("chat_threads").document(threadId).getFastStrict()
        val thread = doc.toObject<ChatThread>() ?: return null
        return thread.participantUids.firstOrNull { it != myUid }
    }

    /** كنصفرو العداد ملي المستخدم يفتح المحادثة */
    suspend fun markThreadAsRead(threadId: String) {
        try {
            firestore.collection("chat_threads").document(threadId)
                .update("unreadCounts.$myUid", 0L).await()
        } catch (_: Exception) { }
    }

    /**
     * مجموع غير المقروء. كيتنادى من onResume ديال MainActivity، فما خاصوش يقرا
     * كل المحادثات من السيرفر فكل مرة: الكاش أولا، والسيرفر مرة فالدقيقة بركة.
     */
    suspend fun getTotalUnreadCount(): Int {
        return try {
            val key = "unread:$myUid"
            val source = if (com.etudiantsdroitmaroc.app.utils.ReadThrottle.shouldHitServer(key, 60_000L))
                com.google.firebase.firestore.Source.SERVER
            else com.google.firebase.firestore.Source.CACHE
            val query = firestore.collection("chat_threads")
                .whereArrayContains("participantUids", myUid)
            val snapshot = try {
                query.get(source).await()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                if (source == com.google.firebase.firestore.Source.CACHE) query.get().await() else throw e
            }
            snapshot.toObjects<ChatThread>().sumOf { (it.unreadCounts[myUid] ?: 0L).toInt() }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            0
        }
    }

    suspend fun getMessages(threadId: String): List<ChatMessage> {
        val snapshot = firestore.collection("chat_threads").document(threadId)
            .collection("messages")
            .whereArrayContains("participantUids", myUid) // القاعدة كتشترط participantUids: بلا هاد الفلتر الاستعلام كيتمنع
            .getFast()
        return snapshot.toObjects<ChatMessage>().sortedBy { it.sentAt }
    }

    /** الأصدقاء المتصلين فقط (حالة الاتصال خاصة بالأصدقاء) */
    suspend fun getOnlineUsers(): List<UserProfile> {
        // فحالة انهيار التطبيق (بلا onStop)، isOnline يقدر يبقى true غلط -
        // فنزيدو فلترة زيادة بـ lastSeen (آخر 90 ثانية) كحماية إضافية
        val recentThreshold = System.currentTimeMillis() - 90_000L
        val blocked = getBlockedUids()
        val friendIds = firestore.collection("users").document(myUid).collection("friends")
            .get().await().documents.map { it.id }
            .filter { !blocked.contains(it) }
            .take(60)
        val onlineIds = kotlinx.coroutines.coroutineScope {
            friendIds.map { id ->
                async {
                    try {
                        val d = firestore.collection("presence").document(id).get().await()
                        val online = d.getBoolean("isOnline") == true &&
                            (d.getLong("lastSeen") ?: 0L) >= recentThreshold
                        if (online) id else null
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        null
                    }
                }
            }.awaitAll().filterNotNull()
        }
        return kotlinx.coroutines.coroutineScope {
            onlineIds.map { id ->
                async {
                    try {
                        firestore.collection("users").document(id).get().await().toObject<UserProfile>()
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        null
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }
}
