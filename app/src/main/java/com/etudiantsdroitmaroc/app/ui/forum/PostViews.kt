package com.etudiantsdroitmaroc.app.ui.forum

import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.etudiantsdroitmaroc.app.databinding.ItemPostBinding
import com.etudiantsdroitmaroc.app.databinding.ItemPostFeedBinding
import com.google.android.material.card.MaterialCardView

/**
 * واجهة موحدة بين جوج تخطيطات ديال كارت المنشور:
 * - item_post.xml: الكارت القديم (حسابي، بروفايل الآخرين، دردشة المجموعة، البحث)
 * - item_post_feed.xml: الكارت الجديد ديال فيد المنتدى فقط
 * الربط واحد فـForumFeedAdapter؛ هاد الكلاس غير كيوفر نفس الحقول من الجوج.
 */
class PostViews(
    val root: View,
    val ivAuthorPhoto: ImageView,
    val tvAuthorName: TextView,
    val ivVerified: View,
    val tvTime: TextView,
    val tvCategory: TextView,
    val tvPinned: TextView,
    val tvTitle: TextView,
    val tvContent: TextView,
    val llTags: LinearLayout,
    val imageCard: MaterialCardView,
    val ivPostImage: ImageView,
    val btnPostAction: TextView,
    val btnLike: LinearLayout,
    val ivLikeIcon: ImageView,
    val tvLikeLabel: TextView,
    val btnComments: LinearLayout,
    val tvCommentLabel: TextView,
    val btnShare: LinearLayout,
    val tvShareLabel: TextView,
    val btnPostMenu: ImageView,
    val btnOpenPost: ImageView,
    // الكارت القديم: عددين منفصلين
    val tvLikesCount: TextView? = null,
    val tvCommentsCount: TextView? = null,
    // الكارت الجديد: سطر الأعداد
    val llCounts: LinearLayout? = null,
    val llReactionGroup: LinearLayout? = null,
    val tvReactionsCount: TextView? = null,
    val tvCommentsSummary: TextView? = null
) {
    companion object {
        fun from(b: ItemPostBinding) = PostViews(
            root = b.root, ivAuthorPhoto = b.ivAuthorPhoto, tvAuthorName = b.tvAuthorName,
            ivVerified = b.ivVerified, tvTime = b.tvTime, tvCategory = b.tvCategory,
            tvPinned = b.tvPinned, tvTitle = b.tvTitle, tvContent = b.tvContent, llTags = b.llTags,
            imageCard = b.imageCard, ivPostImage = b.ivPostImage, btnPostAction = b.btnPostAction,
            btnLike = b.btnLike, ivLikeIcon = b.ivLikeIcon, tvLikeLabel = b.tvLikeLabel,
            btnComments = b.btnComments, tvCommentLabel = b.tvCommentLabel, btnShare = b.btnShare,
            tvShareLabel = b.tvShareLabel, btnPostMenu = b.btnPostMenu, btnOpenPost = b.btnOpenPost,
            tvLikesCount = b.tvLikesCount, tvCommentsCount = b.tvCommentsCount
        )

        fun from(b: ItemPostFeedBinding) = PostViews(
            root = b.root, ivAuthorPhoto = b.ivAuthorPhoto, tvAuthorName = b.tvAuthorName,
            ivVerified = b.ivVerified, tvTime = b.tvTime, tvCategory = b.tvCategory,
            tvPinned = b.tvPinned, tvTitle = b.tvTitle, tvContent = b.tvContent, llTags = b.llTags,
            imageCard = b.imageCard, ivPostImage = b.ivPostImage, btnPostAction = b.btnPostAction,
            btnLike = b.btnLike, ivLikeIcon = b.ivLikeIcon, tvLikeLabel = b.tvLikeLabel,
            btnComments = b.btnComments, tvCommentLabel = b.tvCommentLabel, btnShare = b.btnShare,
            tvShareLabel = b.tvShareLabel, btnPostMenu = b.btnPostMenu, btnOpenPost = b.btnOpenPost,
            llCounts = b.llCounts, llReactionGroup = b.llReactionGroup,
            tvReactionsCount = b.tvReactionsCount, tvCommentsSummary = b.tvCommentsSummary
        )
    }
}
