package com.etudiantsdroitmaroc.app.ui.forum

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.data.remote.ForumRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityCommentsBinding
import com.etudiantsdroitmaroc.app.ui.moderation.ReportDialog
import com.etudiantsdroitmaroc.app.utils.ImageUploader
import com.etudiantsdroitmaroc.app.data.model.Post
import com.etudiantsdroitmaroc.app.utils.ImageLoader
import com.etudiantsdroitmaroc.app.utils.OfficialAccounts
import kotlinx.coroutines.launch

class CommentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCommentsBinding
    private val repository = ForumRepository()
    private lateinit var adapter: CommentAdapter
    private lateinit var postId: String

    // المنشور نفسو (صفحة التفاصيل): كيبان فوق التعليقات
    private var currentPost: Post? = null
    private var postLiked = false

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) sendImageComment(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCommentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        postId = intent.getStringExtra("postId") ?: return
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = CommentAdapter(emptyList()) { comment ->
            // خيارين: إبلاغ عن التعليق، ولا حظر صاحبو
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setItems(arrayOf("إبلاغ عن التعليق", "حظر ${comment.authorName}")) { _, which ->
                    if (which == 0) {
                        ReportDialog.show(
                            this, lifecycleScope,
                            targetType = "comment", targetId = comment.id,
                            targetOwnerUid = comment.authorUid, targetOwnerName = comment.authorName,
                            targetPath = "posts/$postId/comments/${comment.id}"
                        )
                    } else {
                        ReportDialog.confirmBlock(this, lifecycleScope, comment.authorUid, comment.authorName) {
                            // حظر: خاصنا نعاودو نقراو من السيرفر باش يختافي فورا
                            loadComments(forceServer = true)
                        }
                    }
                }
                .show()
        }
        binding.rvComments.layoutManager = LinearLayoutManager(this)
        binding.rvComments.adapter = adapter

        binding.fabSendComment.setOnClickListener { sendComment() }
        binding.btnAttachImage.setOnClickListener { pickImageLauncher.launch("image/*") }

        binding.btnLoadMoreComments.setOnClickListener { loadComments(append = true) }
        binding.btnPostLike.setOnClickListener { togglePostLike() }

        loadPost()
        loadComments()
    }

    // ---------- التصفح: 20 تعليق فالصفحة، و"شوف المزيد" كتجيب اللي قدم منهم ----------
    private var commentCursor: com.google.firebase.firestore.DocumentSnapshot? = null
    private var hasMoreComments = false
    private var loadingComments = false
    private var loadedComments: List<com.etudiantsdroitmaroc.app.data.model.Comment> = emptyList()

    // ---------- المنشور فوق التعليقات ----------

    private fun loadPost() {
        lifecycleScope.launch {
            val post = try {
                repository.getPost(postId)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                null
            } ?: return@launch
            currentPost = post
            renderPost(post)
            postLiked = try {
                repository.isLikedByMe(postId)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                false
            }
            applyLikeState()
        }
    }

    private fun renderPost(post: Post) {
        val b = binding
        b.postHeader.visibility = android.view.View.VISIBLE
        b.toolbar.title = "المنشور"

        b.tvPostAuthor.text = post.authorName
        b.ivPostVerified.visibility =
            if (OfficialAccounts.isOfficial(post.authorUid)) android.view.View.VISIBLE else android.view.View.GONE
        b.tvPostTime.text = android.text.format.DateUtils.getRelativeTimeSpanString(post.createdAt)
        if (post.authorPhotoUrl.isNotEmpty()) ImageLoader.load(b.ivPostAuthorPhoto, post.authorPhotoUrl)

        // السطر الأول هو العنوان، وباقي النص كيبان تحت (بحال الفيد)
        val cut = post.content.indexOf('\n')
        val title = (if (cut > 0) post.content.substring(0, cut) else post.content).trim()
        val rest = if (cut > 0) post.content.substring(cut + 1).trim() else ""
        b.tvPostTitle.text = title
        if (rest.isEmpty()) {
            b.tvPostContent.text = ""
            b.tvPostContent.visibility = android.view.View.GONE
        } else {
            b.tvPostContent.text = rest
            b.tvPostContent.visibility = android.view.View.VISIBLE
        }

        if (post.imageUrl.isNotEmpty()) {
            b.postImageCard.visibility = android.view.View.VISIBLE
            ImageLoader.load(b.ivPostImage, post.imageUrl)
            b.postImageCard.setOnClickListener {
                startActivity(
                    android.content.Intent(this, com.etudiantsdroitmaroc.app.ui.common.ImageFullscreenActivity::class.java)
                        .putExtra("url", post.imageUrl)
                )
            }
        } else {
            b.postImageCard.visibility = android.view.View.GONE
            b.postImageCard.setOnClickListener(null)
        }

        val openProfile = android.view.View.OnClickListener {
            startActivity(
                android.content.Intent(this, com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity::class.java)
                    .putExtra("uid", post.authorUid)
            )
        }
        b.ivPostAuthorPhoto.setOnClickListener(openProfile)
        b.tvPostAuthor.setOnClickListener(openProfile)

        b.tvPostLikes.text = "${post.likesCount} إعجاب"
        b.tvPostComments.text = "${post.commentsCount} تعليق"
        applyLikeState()
    }

    private fun applyLikeState() {
        val post = currentPost ?: return
        val blue = android.graphics.Color.parseColor("#2F7BE0")
        val grey = androidx.core.content.ContextCompat.getColor(this, com.etudiantsdroitmaroc.app.R.color.text_secondary)
        binding.btnPostLike.setTextColor(if (postLiked) blue else grey)
        binding.btnPostLike.text = if (postLiked) "أعجبني" else "إعجاب"
        binding.tvPostLikes.text = "${post.likesCount} إعجاب"
        binding.tvPostComments.text = "${post.commentsCount} تعليق"
    }

    private fun togglePostLike() {
        val post = currentPost ?: return
        lifecycleScope.launch {
            try {
                val nowLiked = repository.toggleLike(postId)
                postLiked = nowLiked
                post.likesCount = maxOf(0, post.likesCount + if (nowLiked) 1 else -1)
                applyLikeState()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(this@CommentsActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** منين نزيدو تعليق، العداد فوق كيتزاد بلا ما نعاودو نقراو المنشور */
    private fun bumpCommentCount() {
        val post = currentPost ?: return
        post.commentsCount += 1
        applyLikeState()
    }

    /**
     * [append] = الصفحة اللي قدم (كتتزاد فوق).
     * بلا [append]: الكاش أولا بلا قراءات، وإلا السيرفر.
     */
    private fun loadComments(append: Boolean = false, forceServer: Boolean = false) {
        if (loadingComments) return
        loadingComments = true
        updateLoadMoreComments()
        lifecycleScope.launch {
            try {
                val page = if (append) {
                    repository.getCommentsPage(postId, commentCursor, com.google.firebase.firestore.Source.SERVER)
                } else {
                    repository.getFirstCommentsPage(postId, forceServer)
                }
                loadedComments = if (append) {
                    (page.comments + loadedComments).distinctBy { it.id }
                } else {
                    page.comments
                }
                commentCursor = page.cursor
                hasMoreComments = page.hasMore
                adapter.updateData(loadedComments)
                if (append) {
                    // نبقاو فنفس البلاصة: ننزلو لعدد التعليقات اللي تزادو فوق
                    binding.rvComments.scrollToPosition(page.comments.size)
                } else {
                    binding.rvComments.scrollToPosition(maxOf(0, adapter.itemCount - 1))
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(this@CommentsActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), android.widget.Toast.LENGTH_SHORT).show()
            } finally {
                loadingComments = false
                updateLoadMoreComments()
            }
        }
    }

    private fun updateLoadMoreComments() {
        binding.btnLoadMoreComments.visibility = if (hasMoreComments) android.view.View.VISIBLE else android.view.View.GONE
        binding.btnLoadMoreComments.isEnabled = !loadingComments
        binding.btnLoadMoreComments.text = if (loadingComments) "كنحملو..." else "شوف التعليقات الأقدم"
    }

    private fun sendComment() {
        val text = binding.etComment.text?.toString()?.trim().orEmpty()
        if (text.isEmpty()) return
        com.etudiantsdroitmaroc.app.utils.BadWordFilter.firstHit(this, text)?.let { hit ->
            Toast.makeText(this, "فيه كلمة ماشي مناسبة: «$hit». بدلها باش تعلق", Toast.LENGTH_SHORT).show()
            return
        }
        binding.etComment.setText("")
        lifecycleScope.launch {
            repository.addComment(postId, text)
            bumpCommentCount()
            loadComments()
        }
    }

    private fun sendImageComment(uri: Uri) {
        lifecycleScope.launch {
            Toast.makeText(this@CommentsActivity, "كنرفعو الصورة...", Toast.LENGTH_SHORT).show()
            val result = ImageUploader.uploadImage(this@CommentsActivity, uri)
            val imageUrl = result.getOrNull()
            if (imageUrl.isNullOrEmpty()) {
                Toast.makeText(this@CommentsActivity, "فشل رفع الصورة", Toast.LENGTH_SHORT).show()
                return@launch
            }
            repository.addComment(postId, "", imageUrl)
            bumpCommentCount()
            loadComments()
        }
    }
}
