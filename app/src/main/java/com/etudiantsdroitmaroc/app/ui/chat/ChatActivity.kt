package com.etudiantsdroitmaroc.app.ui.chat

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.etudiantsdroitmaroc.app.data.local.toChatMessage
import com.etudiantsdroitmaroc.app.data.local.toLocal
import kotlinx.coroutines.Dispatchers
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.DialogChatBackgroundBinding
import com.etudiantsdroitmaroc.app.ui.common.AppDialog
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.data.model.ChatMessage
import com.etudiantsdroitmaroc.app.data.remote.ChatRepository
import com.etudiantsdroitmaroc.app.data.remote.ChatSettings
import com.etudiantsdroitmaroc.app.data.remote.ChatSettingsRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityChatBinding
import com.etudiantsdroitmaroc.app.ui.moderation.ReportDialog
import com.etudiantsdroitmaroc.app.utils.ImageUploader
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private val repository = ChatRepository()
    private val settingsRepo = ChatSettingsRepository()
    private var chatSettings = ChatSettings()
    private var clearedAt = 0L
    private lateinit var adapter: MessageAdapter
    private lateinit var threadId: String
    private var otherUid: String = ""
    private var messagesListener: ListenerRegistration? = null
    private var statusListener: ListenerRegistration? = null
    private var lastMessages: List<ChatMessage> = emptyList()
    private var inForeground = false
    private var replyTo: ChatMessage? = null
    private var lastTypingSent = 0L
    private var typingListener: ListenerRegistration? = null
    private var otherTyping = false
    private var presenceText: String? = null
    private var firstUnreadId: String? = null      // فاصل "رسائل جديدة"
    private var dividerCaptured = false
    private var hiddenIds: MutableSet<String> = mutableSetOf()   // حذف عندي (محلي)
    private var searchQuery = ""                                // البحث داخل المحادثة

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) sendImage(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // بلا معرّف ما كاين حتى محادثة تتحل: ما كنخليوش الشاشة تبقى فارغة ولا تتكسر
        val incomingThreadId = intent.getStringExtra("threadId").orEmpty()
        if (incomingThreadId.isEmpty()) { finish(); return }
        threadId = incomingThreadId
        hiddenIds = HiddenMessages.ids(this, threadId)
        otherUid = intent.getStringExtra("otherUid") ?: ""
        binding.tvOtherName.text = intent.getStringExtra("otherName") ?: ""
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnChatMenu.setOnClickListener { showChatMenu() }

        lifecycleScope.launch { repository.markThreadAsRead(threadId) }

        // صورة البروفيل فالرأس: الضغط عليها كيحل بروفيل الطرف الآخر
        binding.ivOtherAvatar.setOnClickListener { openOtherProfile() }
        binding.tvOtherName.setOnClickListener { openOtherProfile() }

        if (otherUid.isNotEmpty()) {
            Firebase.firestore.collection("users").document(otherUid).get()
                .addOnSuccessListener { doc ->
                    val photoUrl = doc.getString("photoUrl")
                    if (!photoUrl.isNullOrEmpty()) {
                        com.bumptech.glide.Glide.with(this).load(photoUrl).into(binding.ivOtherAvatar)
                    }
                }
        }

        adapter = MessageAdapter(
            emptyList(),
            onReportClick = { message ->
                ReportDialog.show(
                    this, lifecycleScope,
                    targetType = "message", targetId = message.id,
                    targetOwnerUid = otherUid, targetOwnerName = binding.tvOtherName.text.toString(),
                    targetPath = "chat_threads/$threadId/messages/${message.id}"
                )
            },
            onInfoClick = { message -> showMessageInfo(message) },
            onLongPress = { v, message, mine -> showMessageMenu(v, message, mine) },
            onImageClick = { message -> openFullImage(message.imageUrl) }
        ).apply {
            onRetry = { message -> retrySend(message) }
            showReadState = com.etudiantsdroitmaroc.app.utils.ChatPrefs.readReceiptsEnabled(this@ChatActivity)
        }
        binding.rvMessages.layoutManager = LinearLayoutManager(this)
        binding.rvMessages.setHasFixedSize(true)
        binding.rvMessages.adapter = adapter

        // سحب الرسالة (يمين ولا يسار) = رد عليها، بحال واتساب. القائمة المطولة كتبقى كتخدم.
        val swipeToReply = object : androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(
            0,
            androidx.recyclerview.widget.ItemTouchHelper.LEFT or androidx.recyclerview.widget.ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: androidx.recyclerview.widget.RecyclerView,
                viewHolder: androidx.recyclerview.widget.RecyclerView.ViewHolder,
                target: androidx.recyclerview.widget.RecyclerView.ViewHolder
            ) = false

            override fun getSwipeDirs(
                recyclerView: androidx.recyclerview.widget.RecyclerView,
                viewHolder: androidx.recyclerview.widget.RecyclerView.ViewHolder
            ): Int = if (searchQuery.isNotEmpty()) 0 else super.getSwipeDirs(recyclerView, viewHolder)

            override fun onSwiped(viewHolder: androidx.recyclerview.widget.RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                val message = adapter.itemAt(position) ?: return
                adapter.notifyItemChanged(position)   // الفقاعة كترجع لبلاصتها
                startReply(message)
            }
        }
        androidx.recyclerview.widget.ItemTouchHelper(swipeToReply).attachToRecyclerView(binding.rvMessages)

        binding.fabSend.setOnClickListener { sendMessage() }
        binding.btnAttachImage.setOnClickListener { pickImageLauncher.launch("image/*") }
        binding.btnEmoji.setOnClickListener { EmojiPicker.show(this, binding.etMessage) { emoji -> insertEmoji(emoji) } }

        // البحث داخل المحادثة
        binding.btnChatSearch.setOnClickListener { openSearch() }
        binding.btnCloseSearch.setOnClickListener { closeSearch() }
        binding.etChatSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                searchQuery = s?.toString().orEmpty()
                renderMessages()
            }
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        })

        binding.btnCancelReply.setOnClickListener { clearReply() }
        // خانة الكتابة: خاصها تقبل الضغط والتركيز ديما، وكتحل الكيبورد ملي كتضغط عليها
        // (كانت كتمنع الكتابة فبعض الحالات ملي كانت الشاشة كتفقد التركيز).
        binding.etMessage.isFocusable = true
        binding.etMessage.isFocusableInTouchMode = true
        binding.etMessage.isClickable = true
        binding.etMessage.setOnClickListener {
            binding.etMessage.requestFocus()
            val imm = getSystemService(INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
            imm?.showSoftInput(binding.etMessage, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
        }
        binding.etMessage.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val now = System.currentTimeMillis()
                if (!s.isNullOrEmpty() && now - lastTypingSent > 3000L) {
                    lastTypingSent = now
                    try { repository.setTyping(threadId) } catch (_: Exception) { }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        })
        applySavedBackground()
        observeLocalMessages()
        loadSettings()
        // الـ listeners كيتشدو فـ onStart وكيتفكو فـ onStop (شوف تحت): ما كتبقاش كتقرا والسكريين مسدود
    }

    private val localDao by lazy {
        com.etudiantsdroitmaroc.app.data.local.ChatLocalDatabase.getInstance(applicationContext).messageDao()
    }
    private var listenerErrorShown = false

    /** الواجهة كتقرا الرسائل من التخزين المحلي (بحال واتساب): ما كتختافاش إلا فشل السيرفر */
    private fun observeLocalMessages() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                localDao.observeThread(threadId).collect { rows ->
                    lastMessages = rows.map { it.toChatMessage() }
                    renderMessages()
                }
            }
        }
    }

    /**
     * Real-time listener: كيزيد/كيحدث الرسائل فالتخزين المحلي فقط.
     * - الفلتر array-contains ضروري: القاعدة كتشترط participantUids، وبلا فلتر السيرفر كيرفض الاستعلام
     *   (PERMISSION_DENIED) وكان كيمسح اللائحة: الرسائل كتبان من الكاش وتختافى.
     * - ما كنمسحوش رسالة محلية غير بسبب غياب الرسالة فالسيرفر، إلا إلا كانت "قيد الإرسال" وفشلات.
     */
    private fun listenForMessages() {
        // كنشوفو آخر رسالة محفوظة فالهاتف، ونقراو من السيرفر غير اللي بعدها
        lifecycleScope.launch {
            val last = try {
                withContext(Dispatchers.IO) { localDao.lastSentAt(threadId) }
            } catch (_: Exception) {
                null
            }
            attachMessagesListener(last?.takeIf { it > 0L })
        }
    }

    /** [since] = آخر رسالة محفوظة. null = قراية كاملة (أول مرة، ولا الاستعلام الجديد ما خدمش) */
    private fun attachMessagesListener(since: Long?) {
        messagesListener?.remove()
        val base = Firebase.firestore.collection("chat_threads").document(threadId)
            .collection("messages")
            .whereArrayContains("participantUids", currentUid())
        val incremental = since != null
        val query = if (since != null) base.whereGreaterThan("sentAt", since) else base
        messagesListener = query.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // بلا index للاستعلام الجديد: نرجعو نقراو كل الرسائل مرة وحدة
                    if (incremental &&
                        error.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION
                    ) {
                        attachMessagesListener(null)
                        return@addSnapshotListener
                    }
                    android.util.Log.e("EDM", "messages listener failed: ${error.code} - ${error.message}", error)
                    if (!listenerErrorShown) {
                        listenerErrorShown = true
                        Toast.makeText(this, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(error), Toast.LENGTH_LONG).show()
                    }
                    return@addSnapshotListener
                }
                val docs = snapshot ?: return@addSnapshotListener
                val rows = docs.documents.mapNotNull { d ->
                    val m = d.toObject(ChatMessage::class.java) ?: return@mapNotNull null
                    m.id = d.id
                    m.toLocal(threadId, pending = d.metadata.hasPendingWrites())
                }
                val removed = docs.documentChanges
                    .filter { it.type == com.google.firebase.firestore.DocumentChange.Type.REMOVED }
                    .map { it.document.id }
                if (removed.isNotEmpty() && !docs.metadata.isFromCache) {
                    // غير السطور المؤكدة: الرسالة اللي رفضها السيرفر كتبقى محليا بحالة failed
                    lifecycleScope.launch(Dispatchers.IO) { localDao.deleteSyncedByIds(removed) }
                }
                val serverConfirmed = !docs.metadata.isFromCache
                lifecycleScope.launch(Dispatchers.IO) {
                    localDao.upsertAll(rows)
                    if (serverConfirmed) localDao.deleteFailedPending(threadId, rows.map { it.id })
                }
            }
    }

    /**
     * فاصل "رسائل جديدة": كنتسجلو أول رسالة ما قراتش مرة وحدة، قبل ما نعلموها مقروءة.
     * ما كيتبدلش فهاد الشاشة، ومنين كتحل المحادثة مرة أخرى بلا رسائل جديدة ما كيبانش.
     */
    private fun captureNewDivider(messages: List<ChatMessage>) {
        if (dividerCaptured) return
        dividerCaptured = true
        firstUnreadId = messages.firstOrNull { it.senderUid != currentUid() && !it.seen }?.id
        if (::adapter.isInitialized) adapter.firstUnreadId = firstUnreadId
    }

    /** ملي المستخدم كيشوف المحادثة: كنعلمو الرسائل الواردة بـ "تمت قراءتها" (✓✓ زرقاء عند المرسل) */
    private fun markSeenIfVisible(messages: List<ChatMessage> = lastMessages) {
        captureNewDivider(messages)
        if (!inForeground) return
        // إشعارات القراية مطفية: ما كنكتبوش "تقرات" فحتى رسالة
        if (!com.etudiantsdroitmaroc.app.utils.ChatPrefs.readReceiptsEnabled(this)) return
        if (messages.none { it.senderUid != currentUid() && !it.seen }) return
        val snapshot = messages
        lifecycleScope.launch { repository.markIncomingMessagesSeen(threadId, snapshot) }
    }

    private fun currentUid() = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    /** حالة الطرف الآخر فالهيدر: "متصل الآن" ولا "آخر ظهور ..." */
    private fun listenOtherStatus() {
        if (otherUid.isEmpty()) return
        // كتبان غير إلا كنتو أصدقاء وما خباهاش صاحبها (القواعد كترفض غيرهم)
        statusListener = Firebase.firestore.collection("presence").document(otherUid)
            .addSnapshotListener { doc, error ->
                if (error != null || doc == null || !doc.exists()) {
                    binding.tvOtherStatus.visibility = View.GONE
                    return@addSnapshotListener
                }
                val online = doc.getBoolean("isOnline") == true
                val lastSeen = doc.getLong("lastSeen") ?: 0L
                presenceText = statusText(online, lastSeen)
                renderStatus()
            }
    }

    private fun renderStatus() {
        val text = if (otherTyping) "كيكتب..." else presenceText
        binding.tvOtherStatus.visibility = if (text == null) View.GONE else View.VISIBLE
        binding.tvOtherStatus.text = text
    }

    /** كنتابعو وثيقة المحادثة باش نبانو "كيكتب..." (آخر كتابة أقل من 5 ثواني) */
    private fun listenTyping() {
        if (otherUid.isEmpty()) return
        typingListener = Firebase.firestore.collection("chat_threads").document(threadId)
            .addSnapshotListener { doc, error ->
                if (error != null || doc == null) return@addSnapshotListener
                @Suppress("UNCHECKED_CAST")
                val typing = doc.get("typing") as? Map<String, Any?>
                val ts = (typing?.get(otherUid) as? Number)?.toLong() ?: 0L
                val now = System.currentTimeMillis()
                val active = now - ts < 5000L
                if (active != otherTyping) { otherTyping = active; renderStatus() }
                if (active) binding.tvOtherStatus.postDelayed({
                    if (otherTyping && System.currentTimeMillis() - ts >= 5000L) { otherTyping = false; renderStatus() }
                }, 5200L)
            }
    }

    private fun showMessageMenu(anchor: View, message: ChatMessage, mine: Boolean) {
        val popup = android.widget.PopupMenu(this, anchor)
        popup.menu.add("رد")
        popup.menu.add("تحويل")
        popup.menu.add("حذف عندي")
        if (mine) { popup.menu.add("حذف للجميع"); popup.menu.add("معلومات") } else popup.menu.add("إبلاغ")
        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "رد" -> startReply(message)
                "تحويل" -> forwardMessage(message)
                "حذف عندي" -> hideForMe(message)
                "حذف للجميع" -> confirmDeleteMessage(message)
                "معلومات" -> showMessageInfo(message)
                "إبلاغ" -> ReportDialog.show(
                    this, lifecycleScope,
                    targetType = "message", targetId = message.id,
                    targetOwnerUid = otherUid, targetOwnerName = binding.tvOtherName.text.toString(),
                    targetPath = "chat_threads/$threadId/messages/${message.id}"
                )
            }
            true
        }
        popup.show()
    }

    private fun startReply(message: ChatMessage) {
        replyTo = message
        val preview = if (message.type == "image") "📷 صورة" else message.text
        binding.tvReplyPreview.text = preview
        binding.replyBar.visibility = View.VISIBLE
        binding.etMessage.requestFocus()
    }

    private fun clearReply() {
        replyTo = null
        binding.replyBar.visibility = View.GONE
    }

    /** تحويل الرسالة لمحادثة أخرى: نفس النص ولا نفس الصورة، وعليها علامة "محوّل" */
    private fun forwardMessage(message: ChatMessage) {
        lifecycleScope.launch {
            val profiles = try {
                val uids = repository.getMyFriendsUids().toList()
                if (uids.isEmpty()) emptyList() else repository.getProfiles(uids, null)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                emptyList()
            }
            if (profiles.isEmpty()) {
                Toast.makeText(this@ChatActivity, "زيد شي صديق باش تحوّل الرسالة", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val names = profiles.map { it.name }.toTypedArray()
            android.app.AlertDialog.Builder(this@ChatActivity)
                .setTitle("تحويل إلى")
                .setItems(names) { _, which ->
                    val target = profiles[which]
                    lifecycleScope.launch {
                        try {
                            val targetThread = repository.getOrCreateThread(target.uid, target.name)
                            if (message.type == "image" && message.imageUrl.isNotEmpty()) {
                                repository.sendImageMessage(targetThread, message.imageUrl, forwarded = true)
                            } else {
                                repository.sendMessage(targetThread, message.text, forwarded = true)
                            }
                            Toast.makeText(this@ChatActivity, "تحوّلات لـ ${target.name}", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            Toast.makeText(
                                this@ChatActivity,
                                com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
                .show()
        }
    }

    /** حذف عندي: كتختفي غير عندي، بلا ما تتحيد من السيرفر ولا عند الطرف الآخر */
    private fun hideForMe(message: ChatMessage) {
        if (message.id.isEmpty()) return
        hiddenIds.add(message.id)
        HiddenMessages.hide(this, threadId, message.id)
        renderMessages()
        Toast.makeText(this, "تحيدات عندك", Toast.LENGTH_SHORT).show()
    }

    private fun confirmDeleteMessage(message: ChatMessage) {
        AppDialog.Builder(this)
            .setTitle("حذف الرسالة")
            .setMessage("غادي تتحيد هاد الرسالة عند الجميع. متأكد؟")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repository.deleteMessage(threadId, message.id)
                        withContext(Dispatchers.IO) { localDao.deleteByIds(listOf(message.id)) }
                    } catch (e: Exception) {
                        Toast.makeText(this@ChatActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun statusText(online: Boolean, lastSeen: Long): String? {
        val now = System.currentTimeMillis()
        if (online && now - lastSeen < 2 * 60 * 1000L) return "متصل الآن"
        if (lastSeen <= 0L) return null
        return "آخر ظهور " + whenText(lastSeen)
    }

    /** "اليوم الساعة 09:11" / "أمس الساعة 21:03" / "17 أكتوبر 2026 الساعة 14:50" */
    private fun whenText(ts: Long): String {
        val time = SimpleDateFormat("HH:mm", Locale.US).format(Date(ts))
        val c = Calendar.getInstance().apply { timeInMillis = ts }
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        fun same(a: Calendar, b: Calendar) =
            a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
        return when {
            same(c, today) -> "اليوم الساعة $time"
            same(c, yesterday) -> "أمس الساعة $time"
            else -> SimpleDateFormat("d MMMM yyyy", Locale("ar")).format(Date(ts)) + " الساعة $time"
        }
    }

    /** بروفيل الطرف الآخر: إلا ما كانش الـuid (إشعار ولا intent قديم) كنجيبوه من المحادثة */
    private fun openOtherProfile() {
        if (otherUid.isNotEmpty()) {
            startActivity(otherProfileIntent(otherUid))
            return
        }
        if (threadId.isEmpty()) return
        Firebase.firestore.collection("chat_threads").document(threadId).get()
            .addOnSuccessListener { doc ->
                val myUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
                val uid = (doc.get("participantUids") as? List<*>)
                    ?.mapNotNull { it as? String }
                    ?.firstOrNull { it != myUid }
                if (!uid.isNullOrEmpty()) {
                    otherUid = uid
                    startActivity(otherProfileIntent(uid))
                }
            }
    }

    private fun otherProfileIntent(uid: String) = Intent(
        this, com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity::class.java
    ).putExtra("uid", uid)

    /** معلومات الرسالة (ضغطة مطولة على رسالة ديالي): وقت التسليم والقراءة */
    private fun showMessageInfo(message: ChatMessage) {
        val sent = whenText(message.sentAt)
        val delivered = if (message.deliveredAt > 0L) whenText(message.deliveredAt) else "—"
        val seen = if (message.seen && message.seenAt > 0L) whenText(message.seenAt) else if (message.seen) "تمت" else "—"
        AppDialog.Builder(this)
            .setTitle("معلومات الرسالة")
            .setMessage("✓ تبعتات: $sent\n\n✓✓ وصلات: $delivered\n\n✓✓ تقراات: $seen")
            .setPositiveButton("تمام")
            .show()
    }

    /** كتزيد الرمز فخانة الكتابة فالموضع ديال المؤشر */
    private fun insertEmoji(emoji: String) {
        val et = binding.etMessage
        val text = et.text
        if (text == null) {
            et.setText(emoji)
            et.setSelection(emoji.length)
            return
        }
        // إلا ما كانش المؤشر داخل فالخانة، الرمز كيتزاد فآخر النص
        val start = if (et.selectionStart < 0) text.length else et.selectionStart
        val end = if (et.selectionEnd < 0) text.length else et.selectionEnd
        val from = minOf(start, end)
        val to = maxOf(start, end)
        text.replace(from, to, emoji)
        et.requestFocus()
        et.setSelection((from + emoji.length).coerceAtMost(et.text?.length ?: 0))
    }

    private fun sendMessage() {
        val text = binding.etMessage.text?.toString()?.trim().orEmpty()
        if (text.isEmpty()) return
        binding.etMessage.setText("")
        val r = replyTo
        clearReply()
        lifecycleScope.launch {
            sendTextMessage(
                text,
                r?.id.orEmpty(),
                r?.let { (if (it.type == "image") "📷 صورة" else it.text).take(120) }.orEmpty()
            )
        }
    }

    /**
     * الإرسال، وإلا فشل (رفض من السيرفر، صلاحيات، بلا شبكة فالكتابة الأولى) كنسجلو الرسالة
     * محليا بحالة "ما صيفطاتش" بنفس المعرّف، باش تبان بالعلامة الحمرا وبلا نجمة.
     * الضغط على العلامة كيعاود يرسل نفس الوثيقة (ما كيتزادش تكرار).
     */
    private suspend fun sendTextMessage(text: String, replyToId: String, replyText: String, messageId: String = "") {
        val id = messageId.ifEmpty { repository.newMessageId(threadId) }
        try {
            repository.sendMessage(
                threadId, text, replyToId, replyText,
                messageId = id
            )
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            android.util.Log.e("EDM", "send failed: ${e.message}", e)
            val row = com.etudiantsdroitmaroc.app.data.local.LocalMessage(
                id = id,
                threadId = threadId,
                senderUid = currentUid(),
                text = text,
                type = "text",
                imageUrl = "",
                sentAt = System.currentTimeMillis(),
                seen = false,
                deliveredAt = 0L,
                seenAt = 0L,
                replyToId = replyToId,
                replyText = replyText,
                pending = false,
                failed = true,
                participantUids = listOfNotNull(currentUid().ifEmpty { null }, otherUid.ifEmpty { null }).joinToString(",")
            )
            try {
                localDao.upsertAll(listOf(row))
            } catch (dbError: Exception) {
                if (dbError is kotlinx.coroutines.CancellationException) throw dbError
                android.util.Log.w("EDM", "failed message not stored locally", dbError)
            }
            Toast.makeText(this, "ما تصيفطاتش، اضغط على العلامة الحمرا باش تعاود", Toast.LENGTH_LONG).show()
        }
    }

    /** الضغط على العلامة الحمرا: كنحيدو السطر الفاشل ونعاودو الإرسال بنفس معرّف الرسالة */
    private fun retrySend(message: com.etudiantsdroitmaroc.app.data.model.ChatMessage) {
        lifecycleScope.launch {
            localDao.deleteByIds(listOf(message.id))
            sendTextMessage(message.text, message.replyToId, message.replyText, messageId = message.id)
        }
    }

    private fun sendImage(uri: android.net.Uri) {
        Toast.makeText(this, "جاري رفع الصورة…", Toast.LENGTH_SHORT).show()
        lifecycleScope.launch {
            val result = ImageUploader.uploadImage(this@ChatActivity, uri)
            if (result.isSuccess) {
                repository.sendImageMessage(threadId, result.getOrNull() ?: "")
            } else {
                Toast.makeText(this@ChatActivity, "فشل رفع الصورة", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** الصورة بالحجم الكامل، بالتزوم والسحب */
    private fun openFullImage(url: String) {
        if (url.isEmpty()) return
        startActivity(
            Intent(this, com.etudiantsdroitmaroc.app.ui.common.ImageFullscreenActivity::class.java)
                .putExtra("url", url)
        )
    }

    /** الرسائل اللي قبل المسح ما كتبانش، والمسح كيخصني أنا وحدي */
    private fun renderMessages() {
        if (!::adapter.isInitialized) return
        captureNewDivider(lastMessages)
        val visible = lastMessages.filter { it.sentAt > clearedAt && !hiddenIds.contains(it.id) }
        val query = searchQuery.trim()
        if (query.isEmpty()) {
            adapter.onRowClick = null
            binding.tvSearchCount.visibility = View.GONE
            adapter.updateData(visible)
            if (visible.isNotEmpty()) {
                binding.rvMessages.scrollToPosition(visible.size - 1)
            }
        } else {
            val hits = visible.filter { it.text.contains(query, ignoreCase = true) }
            adapter.onRowClick = { message -> jumpToMessage(message) }
            adapter.updateData(hits)
            binding.tvSearchCount.visibility = View.VISIBLE
            binding.tvSearchCount.text =
                if (hits.isEmpty()) "بلا نتيجة"
                else "${hits.size} " + com.etudiantsdroitmaroc.app.utils.Plural.label(hits.size, "نتيجة", "نتائج")
            if (hits.isNotEmpty()) binding.rvMessages.scrollToPosition(hits.size - 1)
        }
        markSeenIfVisible(visible)
    }

    private fun openSearch() {
        binding.searchBar.visibility = View.VISIBLE
        binding.etChatSearch.requestFocus()
        binding.etChatSearch.post {
            (getSystemService(INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager)
                ?.showSoftInput(binding.etChatSearch, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun closeSearch() {
        searchQuery = ""
        binding.etChatSearch.setText("")
        binding.searchBar.visibility = View.GONE
        binding.tvSearchCount.visibility = View.GONE
        (getSystemService(INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager)
            ?.hideSoftInputFromWindow(binding.etChatSearch.windowToken, 0)
        if (::adapter.isInitialized) {
            adapter.onRowClick = null
            renderMessages()
        }
    }

    /** من نتيجة البحث للرسالة نفسها فالقائمة الكاملة */
    private fun jumpToMessage(message: ChatMessage) {
        val id = message.id
        closeSearch()
        binding.rvMessages.post {
            val full = lastMessages.filter { it.sentAt > clearedAt && !hiddenIds.contains(it.id) }
            val index = full.indexOfFirst { it.id == id }
            if (index >= 0) binding.rvMessages.scrollToPosition(index)
        }
    }

    /** إعدادات المحادثة ديالي: الكتم، الخلفية، وقت المسح */
    private fun loadSettings() {
        lifecycleScope.launch {
            chatSettings = settingsRepo.get(threadId)
            clearedAt = chatSettings.clearedAt
            if (chatSettings.background.isNotBlank()) {
                getSharedPreferences("chat_prefs", MODE_PRIVATE).edit()
                    .putString(prefsKey(), chatSettings.background).apply()
            }
            applySavedBackground()
            renderMessages()
        }
    }

    /** إشعارات القراية: ملي تطفي، ما كتكتبش "تقرات" وما كتبانش نجمة القراية عندك */
    private fun toggleReadReceipts() {
        val next = !com.etudiantsdroitmaroc.app.utils.ChatPrefs.readReceiptsEnabled(this)
        com.etudiantsdroitmaroc.app.utils.ChatPrefs.setReadReceiptsEnabled(this, next)
        if (::adapter.isInitialized) adapter.showReadState = next
        renderMessages()
        Toast.makeText(
            this,
            if (next) "إشعارات القراية مفعّلة" else "إشعارات القراية مطفية",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun toggleMute() {
        val next = !chatSettings.muted
        chatSettings = chatSettings.copy(muted = next)
        lifecycleScope.launch {
            try {
                settingsRepo.setMuted(threadId, next)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
            }
            Toast.makeText(
                this@ChatActivity,
                if (next) "تم كتم إشعارات هاد المحادثة" else "رجعت الإشعارات ديال هاد المحادثة",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun reportConversation() {
        ReportDialog.show(
            this, lifecycleScope,
            targetType = "chat", targetId = threadId,
            targetOwnerUid = otherUid, targetOwnerName = binding.tvOtherName.text.toString(),
            targetPath = "chat_threads/$threadId"
        )
    }

    private fun confirmDeleteConversation() {
        AppDialog.Builder(this)
            .setTitle("حذف المحادثة")
            .setIcon(R.drawable.ic_delete_forever)
            .setMessage("غادي تتحيد المحادثة من لائحتك أنت. إلا صيفط ليك الطرف الآخر شي رسالة جديدة غادي ترجع.")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    try {
                        settingsRepo.setHidden(threadId, true)
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(this@ChatActivity, "ما قدرناش نحيدو المحادثة", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    finish()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun showChatMenu() {
        ChatOptionsSheet.show(
            activity = this,
            name = binding.tvOtherName.text.toString(),
            muted = chatSettings.muted,
            backgroundLabel = ChatWallpapers.find(chatSettings.background)?.label ?: "الأصلية",
            readReceipts = com.etudiantsdroitmaroc.app.utils.ChatPrefs.readReceiptsEnabled(this),
            onBackground = { showBackgroundPicker() },
            onMute = { toggleMute() },
            onReadReceipts = { toggleReadReceipts() },
            onMedia = { ChatMediaSheet.show(this, threadId, lastMessages) },
            onClear = { confirmClearChat() },
            onReport = { reportConversation() },
            onBlock = { confirmBlockUser() },
            onDelete = { confirmDeleteConversation() }
        )
    }

    private fun confirmBlockUser() {
        AppDialog.Builder(this)
            .setTitle("حظر المستخدم")
            .setIcon(R.drawable.ic_block)
            .setMessage("ملي تحظرو، ما غاديش يبان ليك فلوائح المتصلين ولا المحادثات. متأكد؟")
            .setPositiveButton("حظر") { _, _ ->
                lifecycleScope.launch {
                    repository.blockUser(otherUid)
                    Toast.makeText(this@ChatActivity, "تم حظر المستخدم", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun confirmClearChat() {
        AppDialog.Builder(this)
            .setTitle("مسح محتوى الدردشة")
            .setNavyHeader(true)
            .setIcon(R.drawable.ic_trash)
            .setMessage("غادي يتمسح محتوى المحادثة عندك أنت وحدك، الطرف الآخر ما كيتأثرش. متأكد؟")
            .setPositiveButton("مسح") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repository.clearChatForMe(threadId)
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(this@ChatActivity, "ما قدرناش نمسحو المحادثة", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    clearedAt = System.currentTimeMillis()
                    HiddenMessages.clear(this@ChatActivity, threadId)
                    hiddenIds.clear()
                    localDao.clearThread(threadId) // ومن الهاتف أيضا
                    renderMessages()
                    Toast.makeText(this@ChatActivity, "تمسح محتوى المحادثة عندك", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun showBackgroundPicker() {
        ChatBackgroundSheet.show(this, chatSettings.background) { key -> saveBackground(key) }
    }

    private fun prefsKey() = "chat_bg_$threadId"

    private fun saveBackground(key: String) {
        chatSettings = chatSettings.copy(background = key)
        // كاش محلي باش تبان دغيا، والسيرفر باش تبقى معاك فكل جهاز
        getSharedPreferences("chat_prefs", MODE_PRIVATE).edit()
            .putString(prefsKey(), key).apply()
        applySavedBackground()
        lifecycleScope.launch {
            try {
                settingsRepo.setBackground(threadId, key)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
            }
        }
    }

    private fun isNightMode() =
        (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES

    /** كنطبقو الخلفية المحفوظة (نقش أو لون قديم) وكنعلمو الـ adapter واش الخلفية داكنة باش تتبدل ألوان الفقاعات */
    private fun applySavedBackground() {
        val saved = getSharedPreferences("chat_prefs", MODE_PRIVATE).getString(prefsKey(), null)
        val wp = ChatWallpapers.find(saved)
        var dark = false
        when {
            wp != null && wp.drawableRes != 0 -> {
                binding.rvMessages.background = ContextCompat.getDrawable(this, wp.drawableRes)
                dark = wp.dark
            }
            saved != null && saved.startsWith("#") -> {
                // خلفية بلون قديم (من النسخ السابقة)
                try {
                    val color = android.graphics.Color.parseColor(saved)
                    binding.rvMessages.setBackgroundColor(color)
                    dark = androidx.core.graphics.ColorUtils.calculateLuminance(color) < 0.4
                } catch (_: Exception) {
                    binding.rvMessages.setBackgroundColor(ContextCompat.getColor(this, R.color.off_white))
                    dark = isNightMode()
                }
            }
            else -> {
                binding.rvMessages.setBackgroundColor(ContextCompat.getColor(this, R.color.off_white))
                dark = isNightMode()
            }
        }
        if (::adapter.isInitialized) adapter.setDarkBackground(dark)
    }

    override fun onStart() {
        super.onStart()
        // كنشدو الـ listeners غير ملي الشاشة كتبان
        if (::threadId.isInitialized && messagesListener == null) {
            listenForMessages()
            listenOtherStatus()
            listenTyping()
        }
    }

    override fun onStop() {
        detachListeners()
        super.onStop()
    }

    /** كنفكو الـ listeners باش ما يبقاوش كيقراو من Firestore والسكريين مسدود */
    private fun detachListeners() {
        messagesListener?.remove(); messagesListener = null
        statusListener?.remove(); statusListener = null
        typingListener?.remove(); typingListener = null
    }

    override fun onResume() {
        super.onResume()
        inForeground = true
        if (::threadId.isInitialized) com.etudiantsdroitmaroc.app.utils.ActiveChat.threadId = threadId
        markSeenIfVisible()
    }

    override fun onPause() {
        super.onPause()
        inForeground = false
        com.etudiantsdroitmaroc.app.utils.ActiveChat.threadId = null
    }

    override fun onDestroy() {
        detachListeners()
        super.onDestroy()
    }
}
