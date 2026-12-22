package com.etudiantsdroitmaroc.app.ui.forum

import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.GroupMessage
import com.etudiantsdroitmaroc.app.data.model.Post
import com.etudiantsdroitmaroc.app.data.remote.ForumRepository
import com.etudiantsdroitmaroc.app.data.remote.GroupRepository
import com.etudiantsdroitmaroc.app.databinding.DialogNewPostBinding
import com.etudiantsdroitmaroc.app.databinding.ActivityGroupChatBinding
import com.etudiantsdroitmaroc.app.ui.moderation.ReportDialog
import com.etudiantsdroitmaroc.app.utils.BadWordFilter
import com.etudiantsdroitmaroc.app.utils.ImageUploader
import kotlinx.coroutines.launch

class GroupChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGroupChatBinding
    private val repository = GroupRepository()
    private lateinit var adapter: GroupMessageAdapter
    private lateinit var groupId: String
    private var isAdmin = false
    private var messagesListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var listenerErrorShown = false
    private var isCreator = false
    private var replyTo: com.etudiantsdroitmaroc.app.data.model.GroupMessage? = null
    private val settingsRepo = com.etudiantsdroitmaroc.app.data.remote.ChatSettingsRepository()
    private var chatSettings = com.etudiantsdroitmaroc.app.data.remote.ChatSettings()
    private var clearedAt = 0L
    private var searchQuery = ""
    private var pageSize = 80L   // شحال من رسالة كنقراو فالدورة
    private var hiddenIds: MutableSet<String> = mutableSetOf()   // حذف عندي (محلي)
    private var blockedUids: Set<String> = emptySet()            // المحظورين: رسائلهم ما كتبانش
    private var allMessages: List<com.etudiantsdroitmaroc.app.data.model.GroupMessage> = emptyList()
    private var groupDocListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var lastTypingSent = 0L
    private var typingSnapshot: Map<String, Long> = emptyMap()
    private var typingNames: Map<String, String> = emptyMap()
    private var memberNames: Map<String, String> = emptyMap()

    private val forumRepository = ForumRepository()
    private lateinit var postsAdapter: ForumFeedAdapter
    private var groupPostImageUri: Uri? = null
    private var groupPostPreview: ((Uri) -> Unit)? = null

    private val pickGroupPostImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            groupPostImageUri = uri
            groupPostPreview?.invoke(uri)
        }
    }

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) sendImage(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        groupId = intent.getStringExtra("groupId") ?: return
        hiddenIds = com.etudiantsdroitmaroc.app.ui.chat.HiddenMessages.ids(this, groupId)
        lifecycleScope.launch {
            blockedUids = try {
                com.etudiantsdroitmaroc.app.data.remote.ChatRepository().getBlockedUids()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                emptySet()
            }
            applyMessages()
        }
        val groupName = intent.getStringExtra("groupName") ?: ""
        val groupIcon = intent.getStringExtra("groupIcon") ?: ""
        isAdmin = intent.getBooleanExtra("isAdmin", false)

        binding.tvGroupName.text = groupName
        if (groupIcon.isNotEmpty()) {
            Glide.with(this).load(groupIcon).into(binding.ivGroupIcon)
        }
        binding.toolbar.setNavigationOnClickListener { finish() }

        // قائمة المجموعة: إعدادات (للأدمين)، ومغادرة ولا حذف
        binding.btnGroupSettings.visibility = android.view.View.VISIBLE
        binding.btnGroupSettings.setOnClickListener { showGroupMenu(it) }

        adapter = GroupMessageAdapter(
            emptyList(),
            isAdmin,
            onLongPress = { view, message, mine -> showMessageMenu(view, message, mine) },
            onClickAvatar = { message -> openSenderProfile(message) }
        )
        binding.rvMessages.layoutManager = LinearLayoutManager(this)
        binding.rvMessages.adapter = adapter

        binding.fabSend.setOnClickListener { sendText() }
        binding.btnAttachImage.setOnClickListener { pickImageLauncher.launch("image/*") }
        binding.btnCancelReply.setOnClickListener { clearReply() }
        binding.btnGroupEmoji.setOnClickListener {
            com.etudiantsdroitmaroc.app.ui.chat.EmojiPicker.show(this, binding.etMessage) { emoji -> insertEmoji(emoji) }
        }
        binding.btnGroupSearch.setOnClickListener { openSearch() }
        binding.btnCloseGroupSearch.setOnClickListener { closeSearch() }
        binding.etGroupSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(editable: android.text.Editable?) {
                searchQuery = editable?.toString().orEmpty()
                applyMessages()
            }
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        })

        // "كيكتب..." : كنتسجلو الكتابة كل 3 ثواني، وكنسمعو للي كيكتب
        // نفس حماية خانة الكتابة ديال الدردشة الفردية: تقبل الضغط والتركيز وكتحل الكيبورد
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
                    try { repository.setTyping(groupId) } catch (_: Exception) { }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        })

        // فاش يوصل لفوق القائمة: كنقراو شحال آخر من الرسائل القديمة
        binding.rvMessages.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                if (dy < 0 && !rv.canScrollVertically(-1) && allMessages.size >= pageSize) {
                    pageSize += 80L
                    messagesListener?.remove()
                    messagesListener = null
                    listenMessages()
                    loadMessages()
                }
            }
        })

        setupTabs()
        setupPosts()
        loadMessages()

        // إعدادات المجموعة عندي أنا: الكتم ووقت المسح (تحت users/{uid}/chat_settings/{groupId})
        lifecycleScope.launch {
            chatSettings = settingsRepo.get(groupId)
            clearedAt = chatSettings.clearedAt
            loadMessages()
        }

        // الأدمين كيتحسب من المجموعة نفسها: المنشئ ولا واحد مرفّع، ماشي من اللي جاب الشاشة
        lifecycleScope.launch {
            val group = repository.getGroup(groupId)
            val admin = group != null && repository.isGroupAdmin(group)
            isAdmin = admin
            isCreator = group != null && group.creatorUid == com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            adapter.setAdmin(admin)
        }
    }

    override fun onResume() {
        super.onResume()
        com.etudiantsdroitmaroc.app.utils.ActiveGroup.id = groupId
        lifecycleScope.launch { repository.markGroupRead(groupId) }
    }

    override fun onPause() {
        super.onPause()
        com.etudiantsdroitmaroc.app.utils.ActiveGroup.id = null
    }

    /** كتطبق البحث إلا كان، وإلا كتعرض القائمة الكاملة */
    private fun applyMessages() {
        if (!::adapter.isInitialized) return
        val query = searchQuery.trim()
        if (query.isEmpty()) {
            adapter.onRowClick = null
            binding.tvGroupSearchCount.visibility = android.view.View.GONE
            adapter.updateData(allMessages)
            return
        }
        val hits = allMessages.filter { it.text.contains(query, ignoreCase = true) }
        adapter.onRowClick = { message -> jumpToMessage(message) }
        adapter.updateData(hits)
        binding.tvGroupSearchCount.visibility = android.view.View.VISIBLE
        binding.tvGroupSearchCount.text =
            if (hits.isEmpty()) "بلا نتيجة"
            else "${hits.size} " + com.etudiantsdroitmaroc.app.utils.Plural.label(hits.size, "نتيجة", "نتائج")
        if (hits.isNotEmpty()) binding.rvMessages.scrollToPosition(hits.size - 1)
    }

    private fun openSearch() {
        binding.groupSearchBar.visibility = android.view.View.VISIBLE
        binding.etGroupSearch.requestFocus()
        binding.etGroupSearch.post {
            (getSystemService(INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager)
                ?.showSoftInput(binding.etGroupSearch, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun closeSearch() {
        searchQuery = ""
        binding.etGroupSearch.setText("")
        binding.groupSearchBar.visibility = android.view.View.GONE
        binding.tvGroupSearchCount.visibility = android.view.View.GONE
        (getSystemService(INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager)
            ?.hideSoftInputFromWindow(binding.etGroupSearch.windowToken, 0)
        applyMessages()
    }

    private fun jumpToMessage(message: com.etudiantsdroitmaroc.app.data.model.GroupMessage) {
        val id = message.id
        closeSearch()
        binding.rvMessages.post {
            val index = allMessages.indexOfFirst { it.id == id }
            if (index >= 0) binding.rvMessages.scrollToPosition(index)
        }
    }

    /** قائمة الرسالة: رد، وحذف (رسالتي ولا أنا أدمين)، وإبلاغ على رسائل الآخرين */
    private fun showMessageMenu(anchor: android.view.View, message: com.etudiantsdroitmaroc.app.data.model.GroupMessage, mine: Boolean) {
        val popup = android.widget.PopupMenu(this, anchor)
        popup.menu.add("رد")
        popup.menu.add("تحويل")
        popup.menu.add("حذف عندي")
        if (mine || isAdmin) popup.menu.add("حذف")
        if (!mine) popup.menu.add("إبلاغ")
        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "رد" -> startReply(message)
                "تحويل" -> forwardMessage(message)
                "حذف عندي" -> hideForMe(message)
                "حذف" -> confirmDelete(message)
                "إبلاغ" -> showReportMenu(message)
            }
            true
        }
        popup.show()
    }

    /** تحويل رسالة المجموعة لمحادثة خاصة مع صديق، وعليها علامة محوّل */
    private fun forwardMessage(message: com.etudiantsdroitmaroc.app.data.model.GroupMessage) {
        lifecycleScope.launch {
            val chatRepo = com.etudiantsdroitmaroc.app.data.remote.ChatRepository()
            val profiles = try {
                val uids = chatRepo.getMyFriendsUids().toList()
                if (uids.isEmpty()) emptyList() else chatRepo.getProfiles(uids, null)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                emptyList()
            }
            if (profiles.isEmpty()) {
                Toast.makeText(this@GroupChatActivity, "زيد شي صديق باش تحوّل الرسالة", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val names = profiles.map { it.name }.toTypedArray()
            android.app.AlertDialog.Builder(this@GroupChatActivity)
                .setTitle("تحويل إلى")
                .setItems(names) { _, which ->
                    val target = profiles[which]
                    lifecycleScope.launch {
                        try {
                            val targetThread = chatRepo.getOrCreateThread(target.uid, target.name)
                            if (message.type == "image" && message.imageUrl.isNotEmpty()) {
                                chatRepo.sendImageMessage(targetThread, message.imageUrl, forwarded = true)
                            } else {
                                chatRepo.sendMessage(targetThread, message.text, forwarded = true)
                            }
                            Toast.makeText(this@GroupChatActivity, "تحوّلات لـ ${target.name}", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            Toast.makeText(
                                this@GroupChatActivity,
                                com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
                .show()
        }
    }

    /** حذف عندي: كتختفي غير عندي، بلا ما تتحيد من السيرفر ولا عند الأعضاء الآخرين */
    private fun hideForMe(message: com.etudiantsdroitmaroc.app.data.model.GroupMessage) {
        if (message.id.isEmpty()) return
        hiddenIds.add(message.id)
        com.etudiantsdroitmaroc.app.ui.chat.HiddenMessages.hide(this, groupId, message.id)
        allMessages = allMessages.filter { it.id != message.id }
        applyMessages()
        Toast.makeText(this@GroupChatActivity, "تحيدات عندك", Toast.LENGTH_SHORT).show()
    }

    private fun showReportMenu(message: com.etudiantsdroitmaroc.app.data.model.GroupMessage) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setItems(arrayOf("إبلاغ عن الرسالة", "حظر ${message.senderName}")) { _, which ->
                if (which == 0) {
                    ReportDialog.show(
                        this, lifecycleScope,
                        targetType = "message", targetId = message.id,
                        targetOwnerUid = message.senderUid, targetOwnerName = message.senderName,
                        targetPath = "forum_groups/$groupId/messages/${message.id}"
                    )
                } else {
                    ReportDialog.confirmBlock(this, lifecycleScope, message.senderUid, message.senderName) {
                        loadMessages()
                    }
                }
            }
            .show()
    }

    private fun startReply(message: com.etudiantsdroitmaroc.app.data.model.GroupMessage) {
        replyTo = message
        binding.tvReplyPreview.text = if (message.type == "image") "📷 صورة" else message.text
        binding.replyBar.visibility = android.view.View.VISIBLE
        binding.etMessage.requestFocus()
    }

    private fun clearReply() {
        replyTo = null
        binding.replyBar.visibility = android.view.View.GONE
    }

    /** كتم إشعارات المجموعة: الـ Worker كيشوفها قبل ما يصيفط أي إشعار */
    private fun toggleMute() {
        val next = !chatSettings.muted
        chatSettings = chatSettings.copy(muted = next)
        lifecycleScope.launch {
            try {
                settingsRepo.setMuted(groupId, next)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
            }
            Toast.makeText(
                this@GroupChatActivity,
                if (next) "تم كتم إشعارات المجموعة" else "رجعت الإشعارات ديال المجموعة",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /** مسح المحادثة عندي أنا وحدي: الرسائل اللي قبل دابا ما بقاتش كتبان ليا */
    private fun confirmClearChat() {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("مسح المحادثة")
            .setMessage("غادي يتمسح محتوى المحادثة عندك أنت وحدك، الأعضاء الآخرين ما كيتأثروش. متأكد؟")
            .setPositiveButton("مسح") { _, _ ->
                lifecycleScope.launch {
                    try {
                        settingsRepo.setClearedAt(groupId, System.currentTimeMillis())
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(this@GroupChatActivity, "ما قدرناش نمسحو المحادثة", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    clearedAt = System.currentTimeMillis()
                    com.etudiantsdroitmaroc.app.ui.chat.HiddenMessages.clear(this@GroupChatActivity, groupId)
                    hiddenIds.clear()
                    loadMessages()
                    Toast.makeText(this@GroupChatActivity, "تمسح محتوى المحادثة عندك", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun openGroupSettings() {
        val intent = android.content.Intent(this, GroupSettingsActivity::class.java)
        intent.putExtra("groupId", groupId)
        startActivity(intent)
    }

    private fun showGroupMenu(anchor: android.view.View) {
        val popup = android.widget.PopupMenu(this, anchor)
        popup.menu.add("الأعضاء")
        popup.menu.add(if (chatSettings.muted) "إلغاء كتم الإشعارات" else "كتم الإشعارات")
        popup.menu.add("مسح المحادثة عندي")
        if (isAdmin) popup.menu.add("إعدادات المجموعة")
        if (isCreator) popup.menu.add("حذف المجموعة") else popup.menu.add("مغادرة المجموعة")
        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "الأعضاء" -> GroupMembersSheet.show(this, groupId)
                "كتم الإشعارات", "إلغاء كتم الإشعارات" -> toggleMute()
                "مسح المحادثة عندي" -> confirmClearChat()
                "إعدادات المجموعة" -> openGroupSettings()
                "حذف المجموعة" -> confirmDeleteGroup()
                "مغادرة المجموعة" -> confirmLeaveGroup()
            }
            true
        }
        popup.show()
    }

    /** مغادرة المجموعة: كتختفي من ليستة المجموعات ديالك، والرسائل القديمة كتبقى عندك فالهاتف */
    private fun confirmLeaveGroup() {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("مغادرة المجموعة")
            .setMessage("غادي تخرج من هاد المجموعة، وما غاديش توصلك رسائلها. تقدر ترجع تنضم ليها من بعد.")
            .setPositiveButton("مغادرة") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repository.leaveGroup(groupId)
                        Toast.makeText(this@GroupChatActivity, "خرجتي من المجموعة", Toast.LENGTH_SHORT).show()
                        finish()
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(
                            this@GroupChatActivity,
                            com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    /** المنشئ بوحدو كيقدر يحيد المجموعة كاملة بكل رسائلها */
    private fun confirmDeleteGroup() {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("حذف المجموعة")
            .setMessage("غادي تتحيد المجموعة وكل رسائلها نهائيا، بلا رجعة. متأكد؟")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repository.deleteGroup(groupId)
                        Toast.makeText(this@GroupChatActivity, "تحيدات المجموعة", Toast.LENGTH_SHORT).show()
                        finish()
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(
                            this@GroupChatActivity,
                            com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    /**
     * استماع مباشر لرسائل المجموعة: الرسائل كتوصل فحال ما تصيفطو، بلا ما يخرج المستخدم ويعاود يدخل.
     * كيتشد فـ onStart وكيتفك فـ onStop (بحال الدردشة الفردية) باش ما نبقاوش كنقراو والسكريين مسدود.
     */
    private fun listenMessages() {
        if (messagesListener != null) return
        messagesListener = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("forum_groups").document(groupId)
            .collection("messages")
            .orderBy("sentAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(pageSize)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    if (!listenerErrorShown) {
                        listenerErrorShown = true
                        Toast.makeText(
                            this@GroupChatActivity,
                            com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(error),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    return@addSnapshotListener
                }
                val docs = snapshot ?: return@addSnapshotListener
                val messages = docs.documents.mapNotNull { d ->
                    d.toObject(com.etudiantsdroitmaroc.app.data.model.GroupMessage::class.java)?.apply { id = d.id }
                }.sortedBy { it.sentAt }   // الاستعلام نازل، كنرجعوهم طالعين
                allMessages = messages.filter { it.sentAt > clearedAt && !hiddenIds.contains(it.id) && !blockedUids.contains(it.senderUid) }
                val grew = allMessages.size > adapter.itemCount
                applyMessages()
                if (grew && searchQuery.isEmpty() && allMessages.isNotEmpty()) {
                    binding.rvMessages.scrollToPosition(allMessages.size - 1)
                }
            }
    }

    /** مين كيكتب شي واحد آخر: سميتو كتبان تحت سميت المجموعة، وكتختفي من بعد 5 ثواني */
    private fun listenTyping() {
        if (groupDocListener != null) return
        groupDocListener = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("forum_groups").document(groupId)
            .addSnapshotListener { doc, error ->
                if (error != null || doc == null) return@addSnapshotListener
                @Suppress("UNCHECKED_CAST")
                val typing = (doc.get("typing") as? Map<String, Any?>).orEmpty()
                @Suppress("UNCHECKED_CAST")
                val names = (doc.get("typingNames") as? Map<String, Any?>).orEmpty()
                typingSnapshot = typing.mapNotNull { (k, value) ->
                    val ts = (value as? Number)?.toLong() ?: return@mapNotNull null
                    k to ts
                }.toMap()
                typingNames = names.mapNotNull { (k, value) -> (value as? String)?.let { k to it } }.toMap()
                renderTyping()

                // أوقات القراية: باش تبان ✓✓ ملي يقرا الجميع
                @Suppress("UNCHECKED_CAST")
                val readAt = (doc.get("readAt") as? Map<String, Any?>).orEmpty()
                @Suppress("UNCHECKED_CAST")
                val members = (doc.get("memberUids") as? List<Any?>).orEmpty()
                adapter.setReadTimes(
                    readAt.mapNotNull { (k, value) ->
                        val ms = when (value) {
                            is Number -> value.toLong()
                            is com.google.firebase.Timestamp -> value.toDate().time
                            else -> null
                        }
                        ms?.let { k to it }
                    }.toMap(),
                    members.size
                )
            }
    }

    private fun renderTyping() {
        val me = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        val now = System.currentTimeMillis()
        val who = typingSnapshot.entries
            .filter { (uid, ts) -> uid != me && now - ts < 5000L }
            .map { (uid, _) -> memberNames[uid].orEmpty().ifBlank { "شي واحد" } }
        binding.tvGroupTyping.visibility = if (who.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
        binding.tvGroupTyping.text = when {
            who.isEmpty() -> ""
            who.size == 1 -> "${who[0]} كيكتب..."
            else -> "${who.size} كيكتبو..."
        }
        if (who.isNotEmpty()) {
            binding.tvGroupTyping.postDelayed({ renderTyping() }, 5200L)
        }
    }

    override fun onStart() {
        super.onStart()
        listenMessages()
        loadMemberNames()
        listenTyping()
    }

    /** الأسماء كتبان من لائحة الأعضاء، ماشي من الحقل اللي كيكتبو المستخدم (حقل مفتوح للجميع) */
    private fun loadMemberNames() {
        if (memberNames.isNotEmpty()) return
        lifecycleScope.launch {
            try {
                memberNames = repository.getGroupMembers(groupId)
                    .associate { it.uid to it.name }
            } catch (_: Exception) { }
        }
    }

    override fun onStop() {
        messagesListener?.remove()
        messagesListener = null
        groupDocListener?.remove()
        groupDocListener = null
        super.onStop()
    }

    override fun onDestroy() {
        messagesListener?.remove()
        messagesListener = null
        groupDocListener?.remove()
        groupDocListener = null
        super.onDestroy()
    }

    private fun loadMessages() {
        lifecycleScope.launch {
            com.etudiantsdroitmaroc.app.utils.cacheThenServer(onError = { e ->
                Toast.makeText(this@GroupChatActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }) {
                allMessages = repository.getGroupMessages(groupId, pageSize)
                    .filter { it.sentAt > clearedAt && !hiddenIds.contains(it.id) && !blockedUids.contains(it.senderUid) }
                applyMessages()
                if (searchQuery.isEmpty()) binding.rvMessages.scrollToPosition(maxOf(0, allMessages.size - 1))
            }
        }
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

    private fun sendText() {
        val text = binding.etMessage.text?.toString()?.trim().orEmpty()
        if (text.isEmpty()) return
        com.etudiantsdroitmaroc.app.utils.BadWordFilter.firstHit(this, text)?.let { hit ->
            Toast.makeText(this, "فيه كلمة ماشي مناسبة: «$hit». بدلها باش تصيفط", Toast.LENGTH_SHORT).show()
            return
        }
        binding.etMessage.setText("")
        val r = replyTo
        clearReply()
        lifecycleScope.launch {
            repository.sendGroupTextMessage(
                groupId, text,
                r?.id.orEmpty(),
                r?.let { (if (it.type == "image") "📷 صورة" else it.text).take(120) }.orEmpty()
            )
            loadMessages()
        }
    }

    private fun sendImage(uri: Uri) {
        lifecycleScope.launch {
            Toast.makeText(this@GroupChatActivity, "كنرفعو الصورة...", Toast.LENGTH_SHORT).show()
            val result = ImageUploader.uploadImage(this@GroupChatActivity, uri)
            val url = result.getOrNull()
            if (url.isNullOrEmpty()) {
                Toast.makeText(this@GroupChatActivity, "فشل رفع الصورة", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val r = replyTo
            clearReply()
            repository.sendGroupImageMessage(
                groupId, url,
                r?.id.orEmpty(),
                r?.let { (if (it.type == "image") "📷 صورة" else it.text).take(120) }.orEmpty()
            )
            loadMessages()
        }
    }

    private fun openSenderProfile(message: com.etudiantsdroitmaroc.app.data.model.GroupMessage) {
        val intent = android.content.Intent(this, com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity::class.java)
        intent.putExtra("uid", message.senderUid)
        startActivity(intent)
    }

    // ---------- تبويب المنشورات ----------

    private fun setupTabs() {
        binding.tabPosts.setOnClickListener { selectTab(true) }
        binding.tabChat.setOnClickListener { selectTab(false) }
        // المجموعة كتحل على الدردشة، ماشي على المنشورات: هي الأساس
        selectTab(false)
    }

    private fun selectTab(posts: Boolean) {
        binding.postsContainer.visibility = if (posts) View.VISIBLE else View.GONE
        binding.chatContainer.visibility = if (posts) View.GONE else View.VISIBLE
        val on = ContextCompat.getColor(this, R.color.text_primary)
        val off = ContextCompat.getColor(this, R.color.text_secondary)
        val gold = ContextCompat.getColor(this, R.color.gold)
        binding.tvTabPosts.setTextColor(if (posts) on else off)
        binding.tvTabChat.setTextColor(if (posts) off else on)
        binding.tvTabPosts.setTypeface(null, if (posts) Typeface.BOLD else Typeface.NORMAL)
        binding.tvTabChat.setTypeface(null, if (posts) Typeface.NORMAL else Typeface.BOLD)
        binding.indicatorPosts.setBackgroundColor(if (posts) gold else Color.TRANSPARENT)
        binding.indicatorChat.setBackgroundColor(if (posts) Color.TRANSPARENT else gold)
        if (posts) loadGroupPosts()
    }

    private fun setupPosts() {
        postsAdapter = ForumFeedAdapter(
            this, emptyList(),
            onLikeClick = { post ->
                lifecycleScope.launch {
                    try {
                        forumRepository.toggleLike(post.id)
                        loadGroupPosts()
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                    }
                }
            },
            onEditClick = { post -> showEditPostDialog(post) },
            onDeleteClick = { post -> confirmDeletePost(post) },
            onReportClick = { post ->
                ReportDialog.show(
                    this, lifecycleScope,
                    targetType = "post", targetId = post.id,
                    targetOwnerUid = post.authorUid, targetOwnerName = post.authorName,
                    targetPath = "posts/${post.id}"
                )
            },
            onBlockClick = { post ->
                ReportDialog.confirmBlock(this, lifecycleScope, post.authorUid, post.authorName) {
                    loadGroupPosts()
                }
            },
            // إعلانات المجموعات كيتحكمو فيها من لوحة التحكم (مطفية افتراضيا فالمجموعة)
            showAds = com.etudiantsdroitmaroc.app.utils.AdsConfig.groupsAdEnabled(this)
        )
        binding.rvGroupPosts.layoutManager = LinearLayoutManager(this)
        binding.rvGroupPosts.adapter = postsAdapter
        binding.groupComposerBar.setOnClickListener { showNewGroupPostDialog() }
    }

    private fun loadGroupPosts() {
        lifecycleScope.launch {
            try {
                val posts = forumRepository.getGroupPosts(groupId)
                postsAdapter.updateData(posts)
                binding.tvGroupPostsEmpty.visibility =
                    if (posts.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(this@GroupChatActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showNewGroupPostDialog() {
        groupPostImageUri = null
        val dialogBinding = DialogNewPostBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()
        dialogBinding.btnCloseDialog.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnCancelDialog.setOnClickListener { dialog.dismiss() }
        dialogBinding.tvDialogTitle.setText("منشور جديد فالمجموعة")
        dialogBinding.tvDialogSubtitle.setText("سؤال، ملخص ولا صورة للزملاء فالمجموعة")

        var category = "سؤال"
        val chips = listOf(
            dialogBinding.chipCatQuestion to "سؤال",
            dialogBinding.chipCatSummary to "ملخص",
            dialogBinding.chipCatDiscuss to "نقاش"
        )
        fun styleChips() {
            chips.forEach { (chip, value) ->
                val on = category == value
                chip.setBackgroundResource(if (on) R.drawable.bg_chip_on else R.drawable.bg_chip)
                chip.setTextColor(ContextCompat.getColor(this, if (on) R.color.white else R.color.text_primary))
                chip.setTypeface(null, if (on) Typeface.BOLD else Typeface.NORMAL)
            }
        }
        chips.forEach { (chip, value) -> chip.setOnClickListener { category = value; styleChips() } }
        styleChips()

        groupPostPreview = { uri ->
            dialogBinding.previewContainer.visibility = View.VISIBLE
            Glide.with(this).load(uri).centerCrop().into(dialogBinding.ivPostImagePreview)
        }
        dialog.setOnDismissListener { groupPostPreview = null }
        dialogBinding.btnPickPostImage.setOnClickListener { pickGroupPostImage.launch("image/*") }
        dialogBinding.btnRemoveImage.setOnClickListener {
            groupPostImageUri = null
            dialogBinding.previewContainer.visibility = View.GONE
        }

        dialogBinding.btnPublish.setOnClickListener {
            val content = dialogBinding.etPostContent.text?.toString()?.trim().orEmpty()
            if (content.isEmpty() && groupPostImageUri == null) {
                Toast.makeText(this, "اكتب شي حاجة أو زيد صورة", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            BadWordFilter.firstHit(this, content)?.let { hit ->
                Toast.makeText(this, "فيه كلمة ماشي مناسبة: «$hit». بدلها باش تنشر", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            dialogBinding.btnPublish.isEnabled = false
            lifecycleScope.launch {
                var imageUrl = ""
                val uri = groupPostImageUri
                if (uri != null) {
                    imageUrl = ImageUploader.uploadImage(this@GroupChatActivity, uri).getOrNull().orEmpty()
                }
                val result = forumRepository.createPost(content, imageUrl, category, groupId)
                if (result.isSuccess) {
                    dialog.dismiss()
                    loadGroupPosts()
                } else {
                    dialogBinding.btnPublish.isEnabled = true
                    Toast.makeText(this@GroupChatActivity, "فشل النشر، تأكد من الانترنت", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }

    private fun showEditPostDialog(post: Post) {
        val input = android.widget.EditText(this).apply {
            setText(post.content)
            setPadding(48, 36, 48, 36)
        }
        AlertDialog.Builder(this)
            .setTitle("تعديل المنشور")
            .setView(input)
            .setPositiveButton("حفظ") { _, _ ->
                val text = input.text?.toString()?.trim().orEmpty()
                if (text.isEmpty()) return@setPositiveButton
                BadWordFilter.firstHit(this, text)?.let { hit ->
                    Toast.makeText(this, "فيه كلمة ماشي مناسبة: «$hit»", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                lifecycleScope.launch {
                    forumRepository.updatePost(post.id, text)
                    loadGroupPosts()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun confirmDeletePost(post: Post) {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("حذف المنشور")
            .setMessage("واش متأكد بغيتي تحيد هاد المنشور؟")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    forumRepository.deletePost(post.id)
                    loadGroupPosts()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun confirmDelete(message: GroupMessage) {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("حذف الرسالة")
            .setMessage("واش متأكد بغيتي تحيد هاد الرسالة؟")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    repository.deleteGroupMessage(groupId, message.id)
                    loadMessages()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }
}
