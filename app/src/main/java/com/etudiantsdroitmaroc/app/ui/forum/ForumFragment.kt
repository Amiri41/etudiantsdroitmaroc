package com.etudiantsdroitmaroc.app.ui.forum

import com.etudiantsdroitmaroc.app.utils.AdsConfig
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.etudiantsdroitmaroc.app.R
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.model.ForumGroup
import com.etudiantsdroitmaroc.app.data.model.Post
import com.etudiantsdroitmaroc.app.data.remote.ChatRepository
import com.etudiantsdroitmaroc.app.data.remote.ForumRepository
import com.etudiantsdroitmaroc.app.data.remote.GroupRepository
import com.etudiantsdroitmaroc.app.databinding.DialogCreateGroupBinding
import com.etudiantsdroitmaroc.app.databinding.DialogNewPostBinding
import com.etudiantsdroitmaroc.app.databinding.FragmentForumBinding
import com.etudiantsdroitmaroc.app.ui.moderation.ReportDialog
import com.etudiantsdroitmaroc.app.utils.ImageUploader
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class ForumFragment : Fragment() {

    private var _binding: FragmentForumBinding? = null
    private val binding get() = _binding!!

    private val repository = ForumRepository()
    private val groupRepository = GroupRepository()
    private val chatRepository = ChatRepository()
    private lateinit var adapter: ForumFeedAdapter
    private lateinit var groupAdapter: GroupAdapter
    private var allPosts: List<Post> = emptyList()
    private var allGroups: List<ForumGroup> = emptyList()
    private var friendUids: Set<String>? = null
    private var currentTab = TAB_PUBLIC
    private var categoryFilter = "الكل"
    private var postsLoaded = false
    private var groupsLoaded = false
    private var blockedUids: Set<String> = emptySet()
    private var pickedGroupIconUri: Uri? = null
    private var groupIconPreviewCallback: ((Uri) -> Unit)? = null
    private var pickedPostImageUri: Uri? = null
    private var postImagePreviewCallback: ((Uri) -> Unit)? = null

    private val pickPostImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedPostImageUri = uri
            postImagePreviewCallback?.invoke(uri)
        }
    }

    private val pickGroupIconLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedGroupIconUri = uri
            groupIconPreviewCallback?.invoke(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForumBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // هيدر موحد: العنوان + بحث + زيد مجموعة + كتب منشور
        binding.header.tvHeaderTitle.setText(R.string.forum_title)
        binding.header.btnHeaderSearch.setOnClickListener {
            startActivity(Intent(requireContext(), com.etudiantsdroitmaroc.app.ui.search.SearchActivity::class.java))
        }
        binding.header.btnHeaderAddGroup.visibility = View.VISIBLE
        binding.header.btnHeaderAddGroup.setOnClickListener { showCreateGroupDialog() }
        binding.header.btnHeaderCompose.visibility = View.VISIBLE
        binding.header.btnHeaderCompose.setOnClickListener { showNewPostDialog() }

        var wasOffline = false
        com.etudiantsdroitmaroc.app.utils.NetworkStatus.online.observe(viewLifecycleOwner) { on ->
            if (on) { if (wasOffline) { wasOffline = false; loadPosts(forceServer = true); loadGroups(forceServer = true) } } else wasOffline = true
        }

        adapter = ForumFeedAdapter(
            requireContext(), emptyList(),
            onLikeClick = { post ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        // بلا ما نعاودو نقراو الفيد: الإعجاب كيتبدل فورا فالشاشة (optimistic)
                        repository.toggleLike(post.id)
                    } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onReact = { post, emoji ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try { repository.setReaction(post.id, emoji) } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                    }
                }
            },
            onEditClick = { post -> showEditPostDialog(post) },
            onDeleteClick = { post -> confirmDeletePost(post) },
            onReportClick = { post ->
                ReportDialog.show(
                    requireContext(), lifecycleScope,
                    targetType = "post", targetId = post.id,
                    targetOwnerUid = post.authorUid, targetOwnerName = post.authorName,
                    targetPath = "posts/${post.id}"
                )
            },
            onBlockClick = { post ->
                ReportDialog.confirmBlock(
                    requireContext(), lifecycleScope, post.authorUid, post.authorName
                ) { loadPosts(forceServer = true) }
            },
            feedStyle = true
        )
        binding.rvPosts.layoutManager = LinearLayoutManager(context)
        binding.rvPosts.setHasFixedSize(true)
        binding.rvPosts.adapter = adapter
        // pull-to-refresh هو الوحيد اللي كيجبر قراءة من السيرفر
        binding.swipePosts.setOnRefreshListener { loadPosts(forceServer = true) }
        binding.btnLoadMorePosts.setOnClickListener { loadPosts(append = true) }

        groupAdapter = GroupAdapter(
            emptyList(),
            myUid = { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() },
            onOpen = { openGroupChat(it) },
            onJoin = { joinGroup(it) },
            onCancelRequest = { confirmCancelJoinRequest(it) }
        )
        binding.rvGroups.layoutManager = LinearLayoutManager(context)
        binding.rvGroups.adapter = groupAdapter
        setupTabs()
        setupComposerAndChips()
        // طلب من برا (سطر «المجموعات» فالرئيسية): كنحلو تاب المجموعات ديريكت
        if (requireActivity().intent?.getStringExtra(EXTRA_TAB) == TAB_GROUPS_EXTRA) {
            selectTab(TAB_GROUPS)
            // كنمسحو الطلب باش ما يبقاش كيتعاد فكل مرة كيتبنى هاد التاب
            requireActivity().intent?.removeExtra(EXTRA_TAB)
        }
        loadGroups()

        com.etudiantsdroitmaroc.app.utils.BannerAdHelper.attach(requireContext(), binding.bannerAdContainer, AdsConfig.SCREEN_FORUM)

        loadPosts()
    }

    // ---------- البحث (زر الهيدر) ----------
    private var searchQuery = ""

    /** بحث فالمنشورات اللي محملة: كيصفي اللائحة وأنت كتكتب، وكيرجع كلشي ملي تسد */

    // ---------- التبويبات الثلاثة ----------

    /** شريط الكتابة فوق المنشورات + شرائح الفئات */
    private fun setupComposerAndChips() {
        binding.chipAll.setOnClickListener { setCategory("الكل") }
        binding.chipAnnounce.setOnClickListener { setCategory("إعلانات") }
        binding.chipQuestion.setOnClickListener { setCategory("أسئلة") }
        binding.chipSummary.setOnClickListener { setCategory("ملخصات") }
        binding.chipDiscuss.setOnClickListener { setCategory("نقاش") }
        styleChips()
    }

    private fun setCategory(value: String) {
        categoryFilter = value
        styleChips()
        applyFilters()
    }

    private fun styleChips() {
        val ctx = requireContext()
        val chips = listOf(
            binding.chipAll to "الكل",
            binding.chipAnnounce to "إعلانات",
            binding.chipQuestion to "أسئلة",
            binding.chipSummary to "ملخصات",
            binding.chipDiscuss to "نقاش"
        )
        chips.forEach { (chip, value) ->
            val on = categoryFilter == value
            chip.setBackgroundResource(if (on) R.drawable.bg_chip_on else R.drawable.bg_chip)
            chip.setTextColor(ContextCompat.getColor(ctx, if (on) R.color.white else R.color.text_primary))
            chip.setTypeface(null, if (on) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
        }
    }

    private fun setupTabs() {
        binding.tabPublic.setOnClickListener { selectTab(TAB_PUBLIC) }
        binding.tabFriends.setOnClickListener { selectTab(TAB_FRIENDS) }
        binding.tabGroups.setOnClickListener { selectTab(TAB_GROUPS) }
        selectTab(TAB_PUBLIC)
    }

    private fun selectTab(tab: Int) {
        currentTab = tab
        styleTab(binding.tabPublicPill, binding.tabPublicIcon, binding.tabPublicLabel, tab == TAB_PUBLIC)
        styleTab(binding.tabFriendsPill, binding.tabFriendsIcon, binding.tabFriendsLabel, tab == TAB_FRIENDS)
        styleTab(binding.tabGroupsPill, binding.tabGroupsIcon, binding.tabGroupsLabel, tab == TAB_GROUPS)
        binding.composerBlock.visibility = if (tab == TAB_PUBLIC) View.VISIBLE else View.GONE
        if (tab == TAB_FRIENDS && friendUids == null) loadFriends() else applyFilters()
    }

    /** نفس لغة شريط التنقل السفلي: الأيقونة فحبة زرقاء فاتحة، والأيقونة والليبل بنفس اللون ملي يكون مختار */
    private fun styleTab(pill: View, icon: android.widget.ImageView, label: TextView, selected: Boolean) {
        val color = ContextCompat.getColor(
            requireContext(),
            if (selected) R.color.chip_text else R.color.text_secondary
        )
        pill.setBackgroundResource(if (selected) R.drawable.bg_tab_pill else 0)
        icon.setColorFilter(color)
        label.setTextColor(color)
    }

    // ---------- أعداد التبويبات: منشورات / أصدقاء / مجموعات ----------
    private var publicPostsCount: Long? = null
    private var friendsPostsCount: Long? = null
    private var publicCountAsked = false

    /** كيعمر الأعداد المعروفين دابا. المجموعات من اللائحة (كتحمّل كاملة)، الباقي من السيرفر. */
    private fun refreshTabCounts() {
        val b = _binding ?: return
        setTabCount(b.tabPublicCount, publicPostsCount)
        setTabCount(b.tabFriendsCount, friendsPostsCount)
        setTabCount(b.tabGroupsCount, if (groupsLoaded) allGroups.size.toLong() else null)
    }

    private fun setTabCount(badge: TextView, count: Long?) {
        if (count == null || count <= 0L) {
            badge.visibility = View.GONE
            return
        }
        badge.text = if (count > 99L) "99+" else count.toString()
        badge.visibility = View.VISIBLE
    }

    /** العدد الحقيقي للمنشورات (count aggregation: ما كيقراش المنشورات، قراءة وحدة لكل 1000 مستند) */
    private fun loadPublicCount(force: Boolean = false) {
        if (publicCountAsked && !force) return
        publicCountAsked = true
        viewLifecycleOwner.lifecycleScope.launch {
            publicPostsCount = repository.countPosts()
            refreshTabCounts()
        }
    }

    /** عدد منشورات الأصدقاء كيتحسب ملي تتحمل لائحة الأصدقاء، ماشي فكل فتحة للمنتدى (باش ما نزيدوش قراءات) */
    private fun loadFriendsCount() {
        val friends = friendUids ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            friendsPostsCount = repository.countPostsByAuthors(friends)
            refreshTabCounts()
        }
    }

    private fun loadFriends() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                friendUids = repository.getFriendUids()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                friendUids = emptySet()
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
            loadFriendsCount()
            applyFilters()
        }
    }

    /** كيطبق التبويب الحالي + البحث على المنشورات أو المجموعات */
    private fun applyFilters() {
        val b = _binding ?: return
        refreshTabCounts()
        val query = searchQuery.trim()

        if (currentTab == TAB_GROUPS) {
            val groups = if (query.isEmpty()) allGroups else allGroups.filter {
                it.name.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
            }
            groupAdapter.updateData(groups)
            b.rvPosts.visibility = View.GONE
            b.rvGroups.visibility = View.VISIBLE
            b.btnLoadMorePosts.visibility = View.GONE
            showEmpty(groupsLoaded && groups.isEmpty(), R.string.forum_empty_groups)
            return
        }

        var posts = allPosts
        if (currentTab == TAB_FRIENDS) {
            val friends = friendUids.orEmpty()
            posts = posts.filter { it.authorUid in friends }
        } else if (currentTab == TAB_PUBLIC) {
            // منشورات "الأصدقاء فقط" ما كتبانش للعامة، كتبان غير فتبويب الأصدقاء (وصاحبها كيشوفها)
            val myUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
            posts = posts.filter { it.visibility != "friends" || it.authorUid == myUid }
        }
        if (categoryFilter != "الكل") {
            posts = posts.filter { post ->
                val official = com.etudiantsdroitmaroc.app.utils.OfficialAccounts.isOfficial(post.authorUid)
                when (categoryFilter) {
                    "إعلانات" -> official
                    "أسئلة" -> !official && post.category == "سؤال"
                    "ملخصات" -> !official && post.category == "ملخص"
                    "نقاش" -> !official && post.category == "نقاش"
                    else -> true
                }
            }
        }
        if (query.isNotEmpty()) {
            posts = posts.filter {
                it.content.contains(query, ignoreCase = true) ||
                    it.authorName.contains(query, ignoreCase = true)
            }
        }
        adapter.updateData(posts)
        b.rvPosts.visibility = View.VISIBLE
        b.rvGroups.visibility = View.GONE
        updateLoadMore()
        showEmpty(
            postsLoaded && posts.isEmpty(),
            if (currentTab == TAB_FRIENDS) R.string.forum_empty_friends else R.string.forum_empty_posts
        )
    }

    private fun showEmpty(show: Boolean, messageRes: Int) {
        val b = _binding ?: return
        b.tvForumEmpty.setText(messageRes)
        b.tvForumEmpty.visibility = if (show) View.VISIBLE else View.GONE
    }

    // ---------- التصفح (pagination): 10 منشورات فالصفحة، والمؤشر كيمشي للأقدم ----------
    private var postCursor: com.google.firebase.firestore.DocumentSnapshot? = null
    private var hasMorePosts = true
    private var loadingPosts = false
    private var blockedLoaded = false

    /**
     * [forceServer] = قراءة من السيرفر (غير pull-to-refresh / رجوع الشبكة / بعد حذف).
     * [append] = الصفحة اللي من بعد المؤشر.
     * بلا [forceServer] و بلا [append]: الكاش أولا (بلا قراءات)، وإلا السيرفر.
     */
    private fun loadPosts(forceServer: Boolean = false, append: Boolean = false) {
        if (loadingPosts) return
        loadingPosts = true
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (!blockedLoaded || forceServer) {
                    blockedUids = chatRepository.getBlockedUids()
                    blockedLoaded = true
                }
                // تحديث صامت مرة فالنهار: أول فتح للمنتدى فالنهار كيجيب الجديد من السيرفر
                val daily = !forceServer && !append && com.etudiantsdroitmaroc.app.utils.DailyRefresh.claim(
                    requireContext(), "forum:first"
                )
                val page = if (append) {
                    repository.getPostsPage(postCursor, com.google.firebase.firestore.Source.SERVER)
                } else {
                    repository.getFirstPostsPage(forceServer || daily)
                }
                val visible = page.posts.filter { it.authorUid !in blockedUids }
                allPosts = if (append) (allPosts + visible).distinctBy { it.id } else visible
                postCursor = page.cursor
                hasMorePosts = page.hasMore
                postsLoaded = true
                loadPublicCount(force = !append)
                applyFilters()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), android.widget.Toast.LENGTH_LONG).show()
            } finally {
                loadingPosts = false
                _binding?.swipePosts?.isRefreshing = false
                updateLoadMore()
            }
        }
    }

    /** زر "شوف المزيد" كيبان غير إلا كان المزيد وكاين شي حاجة معروضة */
    private fun updateLoadMore() {
        val b = _binding ?: return
        b.btnLoadMorePosts.visibility =
            if (hasMorePosts && currentTab != TAB_GROUPS && adapter.itemCount > 0) View.VISIBLE else View.GONE
        b.btnLoadMorePosts.isEnabled = !loadingPosts
        b.btnLoadMorePosts.text = if (loadingPosts) "كنحملو..." else "شوف المزيد"
    }

    /** شاشة كتابة منشور (شاشة كاملة)، ومنين كترجع كنعاودو نحملو المنشورات */
    private val composeLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) loadPosts(forceServer = true)
    }

    private fun showNewPostDialog() {
        composeLauncher.launch(
            android.content.Intent(requireContext(), ComposePostActivity::class.java)
        )
    }

    private fun showEditPostDialog(post: Post) {
        val dialogBinding = DialogNewPostBinding.inflate(LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        bindPostDialogCommon(dialogBinding, dialog)
        dialogBinding.tvDialogTitle.setText(R.string.post_dialog_edit_title)
        dialogBinding.tvDialogSubtitle.setText(R.string.post_dialog_edit_subtitle)
        dialogBinding.imageSection.visibility = View.GONE
        dialogBinding.btnPublish.setText(R.string.post_dialog_save)
        dialogBinding.etPostContent.setText(post.content)

        dialogBinding.btnPublish.setOnClickListener {
            val content = dialogBinding.etPostContent.text?.toString()?.trim().orEmpty()
            if (content.isEmpty()) return@setOnClickListener
            com.etudiantsdroitmaroc.app.utils.BadWordFilter.firstHit(requireContext(), content)?.let { hit ->
                Toast.makeText(context, "فيه كلمة ماشي مناسبة: «$hit». بدلها باش تحفظ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            dialogBinding.btnPublish.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                val result = repository.updatePost(post.id, content)
                if (result.isSuccess) {
                    dialog.dismiss()
                    loadPosts()
                } else {
                    dialogBinding.btnPublish.isEnabled = true
                    Toast.makeText(context, "فشل التعديل", Toast.LENGTH_SHORT).show()
                }
            }
        }
        showStyledDialog(dialog)
    }

    /** أزرار الإغلاق/الإلغاء + عدّاد الحروف (0/1000) المشتركين بين نافذة الإنشاء والتعديل */
    private fun bindPostDialogCommon(dialogBinding: DialogNewPostBinding, dialog: AlertDialog) {
        dialogBinding.btnCloseDialog.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnCancelDialog.setOnClickListener { dialog.dismiss() }
        dialogBinding.etPostContent.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                dialogBinding.tvCounter.text = "${s?.length ?: 0}/1000"
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    /** خلفية شفافة (باش تبان الزوايا المدورة) وعرض 94% من الشاشة */
    private fun showStyledDialog(dialog: AlertDialog) {
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.94f).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun confirmDeletePost(post: Post) {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(requireContext())
            .setTitle("حذف المنشور")
            .setMessage("متأكد بغيتي تحذف هاد المنشور؟")
            .setPositiveButton("حذف") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    repository.deletePost(post.id)
                    loadPosts()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // ملي كيرجع من مجموعة: العدادات وآخر رسالة كيتحدثو
        if (::groupAdapter.isInitialized) loadGroups(forceServer = true)
    }

    private fun loadGroups(forceServer: Boolean = false) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // كاش أولا (بلا قراءات)، وإلا السيرفر
                allGroups = if (forceServer) groupRepository.getGroups(com.google.firebase.firestore.Source.SERVER)
                            else groupRepository.getGroupsCachedFirst()
                groupsLoaded = true
                applyFilters()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * زر الانضمام: المجموعة التلقائية كتدخلك ديريكت، واللي بموافقة كتصيفط طلب
     * كيتسنى أدمين المجموعة (فالتطبيق ولا فلوحة التحكم).
     */
    private fun joinGroup(group: ForumGroup) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                when (groupRepository.joinOrRequest(group)) {
                    GroupRepository.JoinOutcome.JOINED -> {
                        Toast.makeText(
                            context,
                            getString(R.string.group_joined_toast, group.name),
                            Toast.LENGTH_SHORT
                        ).show()
                        loadGroups(forceServer = true)
                        openGroupChat(group)
                    }
                    GroupRepository.JoinOutcome.REQUESTED -> {
                        Toast.makeText(
                            context,
                            getString(R.string.group_requested_toast, group.name),
                            Toast.LENGTH_SHORT
                        ).show()
                        loadGroups(forceServer = true)
                    }
                    GroupRepository.JoinOutcome.ALREADY_REQUESTED -> {
                        Toast.makeText(
                            context,
                            getString(R.string.group_already_requested_toast, group.name),
                            Toast.LENGTH_SHORT
                        ).show()
                        loadGroups(forceServer = true)
                    }
                    GroupRepository.JoinOutcome.ALREADY_MEMBER -> openGroupChat(group)
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** الطالب كيسحب طلبو (زر «طلب مرسل») */
    private fun confirmCancelJoinRequest(group: ForumGroup) {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(requireContext())
            .setTitle(getString(R.string.group_cancel_request_title))
            .setMessage(getString(R.string.group_cancel_request_message, group.name))
            .setPositiveButton(getString(R.string.group_cancel_request_confirm)) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        groupRepository.cancelJoinRequest(group.id)
                        Toast.makeText(
                            context,
                            R.string.group_request_cancelled_toast,
                            Toast.LENGTH_SHORT
                        ).show()
                        loadGroups(forceServer = true)
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(getString(R.string.post_dialog_cancel), null)
            .show()
    }

    private fun openGroupChat(group: ForumGroup) {
        val myUid = FirebaseAuth.getInstance().currentUser?.uid
        val intent = Intent(requireContext(), GroupChatActivity::class.java)
        intent.putExtra("groupId", group.id)
        intent.putExtra("groupName", group.name)
        intent.putExtra("groupIcon", group.iconUrl)
        intent.putExtra("isAdmin", groupRepository.isGroupAdmin(group))   // المنشئ والأدمينات المرفّعين
        startActivity(intent)
    }

    private fun showCreateGroupDialog() {
        pickedGroupIconUri = null
        val dialogBinding = DialogCreateGroupBinding.inflate(LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnCloseGroupDialog.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnCancelGroupDialog.setOnClickListener { dialog.dismiss() }

        groupIconPreviewCallback = { uri ->
            dialogBinding.ivGroupPlaceholder.visibility = View.GONE
            dialogBinding.ivGroupIconPreview.visibility = View.VISIBLE
            Glide.with(this).load(uri).centerCrop().into(dialogBinding.ivGroupIconPreview)
        }
        dialog.setOnDismissListener { groupIconPreviewCallback = null }

        dialogBinding.btnPickIcon.setOnClickListener { pickGroupIconLauncher.launch("image/*") }

        dialogBinding.btnCreateGroup.setOnClickListener {
            val name = dialogBinding.etGroupName.text?.toString()?.trim().orEmpty()
            val description = dialogBinding.etGroupDescription.text?.toString()?.trim().orEmpty()
            if (name.isEmpty() || description.isEmpty()) {
                Toast.makeText(context, "دخل اسم ووصف المجموعة", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            dialogBinding.btnCreateGroup.isEnabled = false
            dialogBinding.btnCreateGroup.setText(R.string.group_dialog_creating)
            viewLifecycleOwner.lifecycleScope.launch {
                var iconUrl = ""
                val iconUri = pickedGroupIconUri
                if (iconUri != null) {
                    val result = ImageUploader.uploadImage(requireContext(), iconUri)
                    iconUrl = result.getOrNull() ?: ""
                }
                try {
                    groupRepository.createGroup(
                        name, description, iconUrl,
                        manualJoin = dialogBinding.cbPrivateGroup.isChecked
                    )
                    dialog.dismiss()
                    Toast.makeText(context, "تم إنشاء المجموعة ✅", Toast.LENGTH_SHORT).show()
                    loadGroups()
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    dialogBinding.btnCreateGroup.isEnabled = true
                    dialogBinding.btnCreateGroup.setText(R.string.group_dialog_create)
                    Toast.makeText(context, "فشل إنشاء المجموعة: ${com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e)}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        showStyledDialog(dialog)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /** كيتقرا من الـ Intent: كنحلو تاب المجموعات (سطر «المجموعات» فالرئيسية) */
    fun showGroupsTab() {
        if (_binding == null) return
        selectTab(TAB_GROUPS)
    }

    companion object {
        private const val TAB_PUBLIC = 0
        private const val TAB_FRIENDS = 1
        private const val TAB_GROUPS = 2
        /** قيمة extra «tab» اللي كتحل تاب المجموعات */
        const val TAB_GROUPS_EXTRA = "groups"
        const val EXTRA_TAB = "tab"
    }
}
