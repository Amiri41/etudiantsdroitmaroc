package com.etudiantsdroitmaroc.app.ui.userprofile

import kotlinx.coroutines.tasks.await
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.model.Post
import com.etudiantsdroitmaroc.app.data.remote.ChatRepository
import com.etudiantsdroitmaroc.app.data.remote.ForumRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityUserProfileBinding
import com.etudiantsdroitmaroc.app.ui.chat.ChatActivity
import com.etudiantsdroitmaroc.app.ui.forum.ForumFeedAdapter
import com.etudiantsdroitmaroc.app.ui.moderation.ReportDialog
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class UserProfileActivity : AppCompatActivity() {

    // الغلاف: كيتبدل من هنا (البروفايل الكامل ديال صاحبو)، ماشي من تاب «حسابي»
    private val pickCoverLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { uploadCover(it) } }

    private lateinit var binding: ActivityUserProfileBinding
    private val repository = ChatRepository()
    private val forumRepository = ForumRepository()
    private lateinit var targetUid: String
    private var targetName: String = ""
    private lateinit var postsAdapter: ForumFeedAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        targetUid = intent.getStringExtra("uid") ?: return

        // هيدر موحد: رجوع + الاسم، والخيارات (إبلاغ/حظر) فالزر ديال النقط
        binding.header.btnHeaderBack.visibility = View.VISIBLE
        binding.header.btnHeaderBack.setOnClickListener { finish() }
        binding.header.btnHeaderSearch.visibility = View.GONE
        binding.header.tvHeaderTitle.text = "الملف الشخصي"

        val myUid = FirebaseAuth.getInstance().currentUser?.uid
        if (targetUid == myUid) {
            // ماشي منطقي تشوف "إضافة صديق" لراسك
            binding.rowActions.visibility = View.GONE
            binding.btnRowMutual.visibility = View.GONE
            binding.btnAddFriend.visibility = View.GONE
            binding.btnMessage.visibility = View.GONE
            binding.header.tvHeaderTitle.text = "حسابي الشخصي"
            binding.ivCameraBadge.visibility = View.VISIBLE
            binding.ivCameraBadge.setOnClickListener {
                startActivity(Intent(this, com.etudiantsdroitmaroc.app.ui.profile.EditProfileActivity::class.java))
            }
            // الغلاف كيتبدل بالكليك عليه (غير فحسابك)
            binding.coverBox.setOnClickListener { pickCoverLauncher.launch("image/*") }
            // صف الأصدقاء: كيحل لائحة الأصدقاء ديالك فالرئيسية
            binding.btnRowFriends.setOnClickListener {
                startActivity(
                    Intent(this, com.etudiantsdroitmaroc.app.ui.MainActivity::class.java)
                        .putExtra("tab", "friends")
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                )
                finish()
            }
            // زر واضح لتعديل البروفايل — التعديل بقى هنا، ماشي فتاب حسابي
            binding.btnEditProfileOwner.visibility = View.VISIBLE
            binding.btnEditProfileOwner.setOnClickListener {
                startActivity(Intent(this, com.etudiantsdroitmaroc.app.ui.profile.EditProfileActivity::class.java))
            }
            binding.tvNoPostsHint.visibility = View.VISIBLE
            binding.btnCreatePost.visibility = View.VISIBLE
            binding.btnCreatePost.setOnClickListener {
                // نمشيو للمنتدى فين كاين زر منشور جديد
                startActivity(
                    Intent(this, com.etudiantsdroitmaroc.app.ui.MainActivity::class.java)
                        .putExtra("tab", "forum")
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                )
                finish()
            }
        } else {
            // بروفيل شخص آخر: ما كايناش لائحة أصدقاء فالتطبيق، فكنخبيو الصف باش ما يبانش زر ميت،
            // وحالة خاوية محايدة بلا زر «إنشاء منشور»
            binding.btnRowFriends.visibility = View.GONE
            binding.tvNoPostsHint.text = "لم ينشر هذا الحساب أي منشور بعد"
            binding.btnCreatePost.visibility = View.GONE
            binding.header.btnHeaderMenu.visibility = View.VISIBLE
            binding.header.btnHeaderMenu.setOnClickListener { anchor ->
                val popup = android.widget.PopupMenu(this, anchor)
                popup.menu.add("الإبلاغ عن المستخدم")
                popup.menu.add("حظر المستخدم")
                popup.setOnMenuItemClickListener { item ->
                    when (item.title) {
                        "الإبلاغ عن المستخدم" -> {
                            ReportDialog.show(
                                this, lifecycleScope,
                                targetType = "user", targetId = targetUid,
                                targetOwnerUid = targetUid, targetOwnerName = targetName
                            )
                        }
                        else -> {
                            ReportDialog.confirmBlock(this, lifecycleScope, targetUid, targetName) { finish() }
                        }
                    }
                    true
                }
                popup.show()
            }
        }

        postsAdapter = ForumFeedAdapter(
            this,
            emptyList(),
            onLikeClick = { post -> toggleLike(post) },
            onEditClick = { post -> showEditPostDialog(post) },
            onDeleteClick = { post -> confirmDeletePost(post) },
            onReportClick = { post ->
                ReportDialog.show(
                    this, lifecycleScope,
                    targetType = "post", targetId = post.id,
                    targetOwnerUid = post.authorUid, targetOwnerName = post.authorName
                )
            },
            onBlockClick = { post ->
                ReportDialog.confirmBlock(this, lifecycleScope, post.authorUid, post.authorName) { loadUserPosts() }
            }
        )
        binding.rvUserPosts.layoutManager = LinearLayoutManager(this)
        binding.rvUserPosts.adapter = postsAdapter

        loadProfile()
        loadUserPosts()

        binding.btnRowPosts.setOnClickListener {
            binding.scroll.smoothScrollTo(0, binding.tvPostsTitle.top)
        }
        binding.btnAddFriend.setOnClickListener { addFriend() }
        binding.btnMessage.setOnClickListener { openChat() }
    }

    /** الغلاف: نفس مسار رفع صور المنشورات (ImageUploader -> Worker -> imgbb) */
    private fun uploadCover(uri: android.net.Uri) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        lifecycleScope.launch {
            Toast.makeText(this@UserProfileActivity, "كنرفعو الغلاف...", Toast.LENGTH_SHORT).show()
            com.etudiantsdroitmaroc.app.utils.ImageUploader.uploadImage(this@UserProfileActivity, uri)
                .onSuccess { url ->
                    try {
                        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                            .collection("users").document(user.uid)
                            .update("coverUrl", url).await()
                        Glide.with(this@UserProfileActivity).load(url).into(binding.ivCover)
                        Toast.makeText(this@UserProfileActivity, "تبدل الغلاف", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this@UserProfileActivity, "ماقدرناش نسجلو الغلاف", Toast.LENGTH_LONG).show()
                    }
                }
                .onFailure {
                    Toast.makeText(this@UserProfileActivity, "ماقدرناش نرفعو الصورة", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun loadUserPosts() {
        lifecycleScope.launch {
            com.etudiantsdroitmaroc.app.utils.cacheThenServer(onError = { e ->
                Toast.makeText(this@UserProfileActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }) {
                val posts = forumRepository.getPostsByUser(targetUid)
                postsAdapter.updateData(posts)
                binding.emptyState.visibility = if (posts.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun toggleLike(post: Post) {
        lifecycleScope.launch {
            forumRepository.toggleLike(post.id)
            loadUserPosts()
        }
    }

    private fun showEditPostDialog(post: Post) {
        val editText = android.widget.EditText(this)
        editText.setText(post.content)
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("تعديل المنشور")
            .setView(editText)
            .setPositiveButton("حفظ") { _, _ ->
                val newContent = editText.text.toString().trim()
                if (newContent.isNotEmpty()) {
                    lifecycleScope.launch {
                        forumRepository.updatePost(post.id, newContent)
                        loadUserPosts()
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun confirmDeletePost(post: Post) {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("حذف المنشور")
            .setMessage("متأكد بغيتي تحذف هاد المنشور؟")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    forumRepository.deletePost(post.id)
                    loadUserPosts()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun loadProfile() {
        lifecycleScope.launch {
            com.etudiantsdroitmaroc.app.utils.cacheThenServer(onError = { e ->
                Toast.makeText(this@UserProfileActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }) {
                val profile = repository.getUserProfile(targetUid)
                if (profile != null) {
                    targetName = profile.name
                    if (targetUid != FirebaseAuth.getInstance().currentUser?.uid) {
                        binding.header.tvHeaderTitle.text = profile.name
                    }
                    binding.tvName.text = profile.name
                    if (profile.coverUrl.isNotEmpty()) {
                        Glide.with(this@UserProfileActivity).load(profile.coverUrl).into(binding.ivCover)
                    } else {
                        binding.ivCover.setImageDrawable(null)
                    }
                    loadProfileStats(targetUid)
                    val parts = listOfNotNull(
                        profile.university.takeIf { it.isNotEmpty() },
                        profile.level.takeIf { it.isNotEmpty() }
                    )
                    binding.tvUniversityLevel.text = parts.joinToString(" · ")
                    binding.tvInfoState.text = parts.joinToString(" · ")
                    bindYoutubeLink(profile.youtubeUrl)
                    if (profile.photoUrl.isNotEmpty()) {
                        Glide.with(this@UserProfileActivity).load(profile.photoUrl).into(binding.ivPhoto)
                    }
                }
                updateFriendButtonState()
            }
        }
    }

    private var requestPending = false

    private fun updateFriendButtonState() {
        lifecycleScope.launch {
            val isFriend = repository.isFriend(targetUid)
            if (isFriend) {
                binding.btnAddFriend.text = "أصدقاء"
                binding.btnAddFriend.setIconResource(com.etudiantsdroitmaroc.app.R.drawable.ic_check)
                binding.btnAddFriend.isEnabled = false
                return@launch
            }
            requestPending = repository.hasPendingRequestTo(targetUid)
            binding.btnAddFriend.isEnabled = true
            binding.btnAddFriend.text = if (requestPending) "إلغاء طلب الصداقة" else "إضافة صديق"
            binding.btnAddFriend.setIconResource(
                if (requestPending) com.etudiantsdroitmaroc.app.R.drawable.ic_close_x
                else com.etudiantsdroitmaroc.app.R.drawable.ic_person_add
            )
        }
    }

    private fun addFriend() {
        lifecycleScope.launch {
            try {
                if (requestPending) {
                    repository.cancelFriendRequest(targetUid)
                    Toast.makeText(this@UserProfileActivity, "تم إلغاء طلب الصداقة", Toast.LENGTH_SHORT).show()
                } else {
                    repository.sendFriendRequest(targetUid)
                    Toast.makeText(this@UserProfileActivity, "تم بعث طلب الصداقة ✅", Toast.LENGTH_SHORT).show()
                }
                updateFriendButtonState()
            } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(this@UserProfileActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    // الدردشة ديما متاحة بحال واتساب، سواء كانو صحاب أو لا أو كاين طلب معلق

    private fun openChat() {
        lifecycleScope.launch {
            val threadId = repository.getOrCreateThread(targetUid, targetName)
            val intent = Intent(this@UserProfileActivity, ChatActivity::class.java)
            intent.putExtra("threadId", threadId)
            intent.putExtra("otherName", targetName)
            intent.putExtra("otherUid", targetUid)
            startActivity(intent)
        }
    }

    /** الأرقام ديال البروفايل: عدد المنشورات وعدد الأصدقاء */
    private fun loadProfileStats(uid: String) {
        lifecycleScope.launch {
            val repo = ForumRepository()
            val statsText = com.etudiantsdroitmaroc.app.utils.StatsText
            binding.tvPostsStat.text = statsText.LOADING
            binding.tvFriendsStat.text = statsText.LOADING
            binding.tvPostsCount.text = statsText.LOADING
            binding.tvFriendsCount.text = statsText.LOADING
            val posts = repo.countPostsByAuthor(uid)
            val friends = repo.countFriends(uid)
            val postsText = statsText
                .format(this@UserProfileActivity, statsText.key("posts", uid), posts, "منشور", "منشوران", "منشورات", "منشورا")
            val friendsText = statsText
                .format(this@UserProfileActivity, statsText.key("friends", uid), friends, "صديق", "صديقان", "أصدقاء", "صديقا")
            binding.tvPostsStat.text = postsText
            binding.tvFriendsStat.text = friendsText
            binding.tvPostsCount.text = postsText
            binding.tvFriendsCount.text = friendsText
            // الأصدقاء المشتركون: تقاطع اللائحتين
            val mutual = try {
                val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                val myUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
                if (myUid == null || myUid == uid) 0 else {
                    val mine = db.collection("users").document(myUid)
                        .collection("friends").get().await().documents.map { it.id }.toSet()
                    val theirs = db.collection("users").document(uid)
                        .collection("friends").get().await().documents.map { it.id }.toSet()
                    mine.intersect(theirs).size
                }
            } catch (e: Exception) { 0 }
            binding.tvMutualCount.text = mutual.toString() + " " +
                com.etudiantsdroitmaroc.app.utils.Plural
                    .stats(mutual, "صديق مشترك", "صديقان مشتركان", "أصدقاء مشتركون", "صديقا مشتركا")
        }
    }

    /**
     * رابط قناة يوتيوب فالبروفايل: كيبان غير إلا كان مسجل، وكيتفتح ف تطبيق يوتيوب
     * (ولا المتصفح إلا ما كانش)، بلا ما نعرضو روابط غير يوتيوب.
     */
    private fun bindYoutubeLink(url: String) {
        val link = url.trim()
        if (link.isEmpty() || !isYoutubeLink(link)) {
            binding.btnRowYoutube.visibility = android.view.View.GONE
            binding.dividerYoutube.visibility = android.view.View.GONE
            return
        }
        binding.btnRowYoutube.visibility = android.view.View.VISIBLE
        binding.dividerYoutube.visibility = android.view.View.VISIBLE
        binding.tvYoutubeHandle.text = link
            .removePrefix("https://").removePrefix("http://")
            .removePrefix("www.").trimEnd('/')
        binding.btnRowYoutube.setOnClickListener {
            val full = if (link.startsWith("http")) link else "https://$link"
            try {
                startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(full)))
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(this, "ما قدرناش نفتحو الرابط", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun isYoutubeLink(url: String): Boolean {
        val u = url.lowercase()
        return u.contains("youtube.com") || u.contains("youtu.be")
    }

}
