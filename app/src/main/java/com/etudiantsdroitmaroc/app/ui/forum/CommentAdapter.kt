package com.etudiantsdroitmaroc.app.ui.forum

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.model.Comment
import com.etudiantsdroitmaroc.app.databinding.ItemCommentBinding

/**
 * تعليقات المنشور: صورة بخاتم ذهبي، الاسم، الوقت، النص، وتحته إعجاب ورد.
 * الردود كتبان تحت التعليق الأب بخط ذهبي رقيق فالجنب، وبلا سطر إعجاب/رد.
 */
class CommentAdapter(
    private var comments: List<Comment>,
    private val onReply: (Comment) -> Unit = {},
    private val onLike: (Comment) -> Unit = {},
    private val onReportClick: (Comment) -> Unit = {}
) : RecyclerView.Adapter<CommentAdapter.VH>() {

    private var likedIds: Set<String> = emptySet()

    inner class VH(val binding: ItemCommentBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val comment = comments[position]
        val b = holder.binding
        val density = holder.itemView.resources.displayMetrics.density
        val isReply = comment.parentId.isNotEmpty()

        // الرد: خط ذهبي فالجنب، صورة صغيرة، وبلا إعجاب/رد
        b.replyRule.visibility = if (isReply) View.VISIBLE else View.GONE
        b.actionsRow.visibility = if (isReply) View.GONE else View.VISIBLE
        val avatarSize = ((if (isReply) 26 else 32) * density).toInt()
        b.avatarRing.layoutParams = b.avatarRing.layoutParams.apply {
            width = avatarSize
            height = avatarSize
        }

        b.tvAuthorName.text = comment.authorName
        b.tvTime.text = android.text.format.DateUtils.getRelativeTimeSpanString(comment.createdAt)
        com.etudiantsdroitmaroc.app.utils.LinkifyHelper.setText(b.tvContent, comment.content)

        if (comment.authorPhotoUrl.isNotEmpty()) {
            Glide.with(holder.itemView).load(comment.authorPhotoUrl).into(b.ivAuthorPhoto)
        }

        if (comment.imageUrl.isNotEmpty()) {
            b.ivCommentImage.visibility = View.VISIBLE
            com.etudiantsdroitmaroc.app.utils.ImageLoader.loadNatural(b.ivCommentImage, comment.imageUrl)
        } else {
            b.ivCommentImage.visibility = View.GONE
        }

        // إعجاب التعليق
        val liked = likedIds.contains(comment.id)
        val tint = if (liked) 0xFF1F63D6.toInt() else 0xFF7A879B.toInt()
        b.tvCommentLikeLabel.setTextColor(tint)
        b.tvCommentLikes.setTextColor(tint)
        b.ivCommentLikeIcon.setColorFilter(tint)
        b.tvCommentLikes.text = if (comment.likesCount > 0) comment.likesCount.toString() else ""

        b.ivCommentImage.setOnClickListener {
            if (comment.imageUrl.isNotEmpty()) {
                it.context.startActivity(
                    android.content.Intent(it.context, com.etudiantsdroitmaroc.app.ui.common.ImageFullscreenActivity::class.java)
                        .putExtra("url", comment.imageUrl)
                )
            }
        }

        val openProfile = View.OnClickListener {
            if (comment.authorUid.isNotEmpty()) {
                it.context.startActivity(
                    android.content.Intent(it.context, com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity::class.java)
                        .putExtra("uid", comment.authorUid)
                )
            }
        }
        b.ivAuthorPhoto.setOnClickListener(openProfile)
        b.tvAuthorName.setOnClickListener(openProfile)

        b.btnCommentLike.setOnClickListener { onLike(comment) }
        b.btnReply.setOnClickListener { onReply(comment) }

        val myUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        holder.itemView.setOnLongClickListener {
            if (comment.authorUid != myUid) onReportClick(comment)
            true
        }
    }

    override fun getItemCount() = comments.size

    fun updateData(newComments: List<Comment>, liked: Set<String> = likedIds) {
        comments = newComments
        likedIds = liked
        notifyDataSetChanged()
    }
}
