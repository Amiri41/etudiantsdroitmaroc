package com.etudiantsdroitmaroc.app.ui.forum

import android.content.Context
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.data.model.Post
import com.etudiantsdroitmaroc.app.databinding.ItemNativeAdBinding
import com.etudiantsdroitmaroc.app.databinding.ItemPostBinding
import com.etudiantsdroitmaroc.app.databinding.ItemPostFeedBinding
import com.etudiantsdroitmaroc.app.utils.OfficialAccounts
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.nativead.NativeAd

private const val TYPE_POST = 0
private const val TYPE_AD = 1
// إعلان أصلي: الأول بعد 5 منشورات، ومن بعد واحد كل «عدد المنشورات» اللي كيتحدد من لوحة التحكم (الافتراضي 10)
private const val FIRST_AD_AFTER = 5
private val HASHTAG = Regex("#[\\p{L}\\p{N}_]+")

/**
 * كيدمج المنشورات مع إعلان Native Advanced كل 5 منشورات، بحال فيسبوك/إنستغرام.
 */
class ForumFeedAdapter(
    private val context: Context,
    private var posts: List<Post>,
    private val onLikeClick: (Post) -> Unit,
    private val onEditClick: (Post) -> Unit,
    private val onDeleteClick: (Post) -> Unit,
    private val onReportClick: (Post) -> Unit,
    private val onBlockClick: (Post) -> Unit,
    private val onReact: (Post, String) -> Unit = { _, _ -> },
    /** false = بلا إعلانات (بحال دردشة المجموعة) */
    private val showAds: Boolean = true,
    /** true = كارت فيد المنتدى الجديد؛ false = الكارت القديم (حسابي، بروفايل الآخرين، الدردشة، البحث) */
    private val feedStyle: Boolean = false
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // الإعدادات كتجي من لوحة التحكم (app_config/ads): العدد بين الإعلانات والتشغيل/التوقيف
    private val thenEvery = com.etudiantsdroitmaroc.app.utils.AdsConfig.postsBetweenAds(context)
    private val adPeriod = thenEvery + 1
    private val loadedAds = mutableMapOf<Int, NativeAd>()
    private val likedIds = mutableSetOf<String>()
    private val reactions = mutableMapOf<String, String>()
    private val likeChecked = mutableSetOf<String>()
    private val blue = androidx.core.content.ContextCompat.getColor(
        context, com.etudiantsdroitmaroc.app.R.color.like_fg
    )
    private val grey = androidx.core.content.ContextCompat.getColor(context, com.etudiantsdroitmaroc.app.R.color.text_secondary)

    private fun applyLikeState(
        views: PostViews,
        liked: Boolean,
        likesCount: Int,
        commentsCount: Int = 0
    ) {
        val c = if (liked) blue else grey
        val r = if (liked) reactions[views.btnLike.tag as? String ?: ""] ?: "👍" else "👍"
        // بحال فيسبوك: النص بوحدو ("إعجاب")، والأعداد فسطر فوق؛ إلا اختار تفاعل آخر كيبان هو
        views.tvLikeLabel.text = if (liked && r != "👍") r else "إعجاب"
        views.ivLikeIcon.imageTintList = android.content.res.ColorStateList.valueOf(c)
        views.tvLikeLabel.setTextColor(c)
        bindCounts(views, likesCount, commentsCount)
    }

    /** سطر الأعداد: كيبان غير اللي عندو عدد حقيقي من السيرفر (الإعجابات والتعليقات فقط) */
    private fun bindCounts(views: PostViews, likes: Int, comments: Int) {
        val v = android.view.View.VISIBLE
        val g = android.view.View.GONE
        val line = views.llCounts
        if (line != null) {
            // الكارت الجديد: سطر أعداد واحد
            line.visibility = if (likes > 0 || comments > 0) v else g
            views.llReactionGroup?.visibility = if (likes > 0) v else g
            views.tvReactionsCount?.text = likes.toString()
            views.tvCommentsSummary?.let {
                it.visibility = if (comments > 0) v else g
                it.text = com.etudiantsdroitmaroc.app.utils.Plural.label(comments, "تعليق", "تعليقات")
            }
        } else {
            // الكارت القديم: عددين منفصلين
            views.tvLikesCount?.let {
                it.visibility = if (likes > 0) v else g
                it.text = likes.toString()
            }
            views.tvCommentsCount?.let {
                it.visibility = if (comments > 0) v else g
                it.text = comments.toString()
            }
        }
    }

    /** كنعرفو واش المستخدم دار إعجاب (قراءة وحدة لكل منشور) باش يتلون الزر بحال فيسبوك */
    private fun checkLiked(post: Post, views: PostViews) {
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return
        if (!likeChecked.add(post.id)) return
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("posts").document(post.id).collection("likes").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    likedIds.add(post.id)
                    reactions[post.id] = doc.getString("reaction") ?: "👍"
                    if (views.btnLike.tag == post.id) applyLikeState(views, true, post.likesCount, post.commentsCount)
                }
            }
            .addOnFailureListener { likeChecked.remove(post.id) }
    }

    inner class PostVH(val views: PostViews) : RecyclerView.ViewHolder(views.root)
    inner class AdVH(val binding: ItemNativeAdBinding) : RecyclerView.ViewHolder(binding.root)

    /** الإعلان كيبان غير إلا كان 5 منشورات على الأقل */
    private fun adsEnabled(): Boolean =
        showAds && com.etudiantsdroitmaroc.app.utils.AdsConfig.feedAdEnabled(context) && posts.size >= FIRST_AD_AFTER

    override fun getItemViewType(position: Int): Int {
        if (!adsEnabled()) return TYPE_POST
        if (position < FIRST_AD_AFTER) return TYPE_POST
        return if ((position - FIRST_AD_AFTER) % adPeriod == 0) TYPE_AD else TYPE_POST
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_AD) {
            AdVH(ItemNativeAdBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else {
            if (feedStyle) {
                PostVH(PostViews.from(ItemPostFeedBinding.inflate(LayoutInflater.from(parent.context), parent, false)))
            } else {
                PostVH(PostViews.from(ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is AdVH) {
            bindAd(holder, position)
            return
        }

        val post = posts[postIndexFor(position)]
        val views = (holder as PostVH).views
        views.tvAuthorName.text = post.authorName
        views.tvTime.text = DateUtils.getRelativeTimeSpanString(post.createdAt)
        bindCategory(views, post)
        views.tvCommentLabel.text = "تعليق"
        views.tvShareLabel.text = "مشاركة"
        views.btnLike.tag = post.id
        bindCounts(views, post.likesCount, post.commentsCount)
        applyLikeState(views, likedIds.contains(post.id), post.likesCount, post.commentsCount)
        checkLiked(post, views)
        views.ivVerified.visibility =
            if (OfficialAccounts.isOfficial(post.authorUid)) android.view.View.VISIBLE else android.view.View.GONE
        // شريحة "مثبت" غير فالمنشور المثبت (إعلان الترحيب)
        views.tvPinned.visibility =
            if (post.announcement) android.view.View.VISIBLE else android.view.View.GONE
        bindContentAndTags(views, post.content)
        // منشور بلا نص وبلا صورة: كنحطو نص بديل بدل كارطة خاوية
        if (post.content.isBlank() && post.imageUrl.isBlank()) {
            views.tvContent.text = context.getString(com.etudiantsdroitmaroc.app.R.string.post_no_text)
        }
        if (post.authorPhotoUrl.isNotEmpty()) {
            com.etudiantsdroitmaroc.app.utils.ImageLoader.load(views.ivAuthorPhoto, post.authorPhotoUrl)
        }

        // رابط المنشور: إلا كان رابط (ولا منشور مثبت) الصورة كتحل الرابط، وإلا كتحل بالكامل كيف كان
        val postLink = com.etudiantsdroitmaroc.app.utils.LinkOpener.targetFor(post)
        if (post.imageUrl.isNotEmpty()) {
            views.imageCard.visibility = android.view.View.VISIBLE
            com.etudiantsdroitmaroc.app.utils.ImageLoader.loadNatural(views.ivPostImage, post.imageUrl)
            // الضغط المطول = تصوير الصورة فالمعرض
            views.imageCard.setOnLongClickListener {
                if (com.etudiantsdroitmaroc.app.utils.ImageSaver.needsPermission(context)) {
                    val viewer = android.content.Intent(
                        context,
                        com.etudiantsdroitmaroc.app.ui.common.ImageFullscreenActivity::class.java
                    )
                    viewer.putExtra("url", post.imageUrl)
                    viewer.putExtra("autoSave", true)
                    context.startActivity(viewer)
                } else {
                    android.widget.Toast.makeText(
                        context, "كنصورو الصورة…", android.widget.Toast.LENGTH_SHORT
                    ).show()
                    com.etudiantsdroitmaroc.app.utils.ImageSaver.save(context, post.imageUrl) { ok, msg ->
                        android.widget.Toast.makeText(
                            context, msg,
                            if (ok) android.widget.Toast.LENGTH_SHORT else android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
                }
                true
            }
            views.imageCard.setOnClickListener {
                if (postLink.isNotEmpty()) {
                    com.etudiantsdroitmaroc.app.utils.LinkOpener.open(context, postLink)
                } else {
                    val viewer = android.content.Intent(
                        context,
                        com.etudiantsdroitmaroc.app.ui.common.ImageFullscreenActivity::class.java
                    )
                    viewer.putExtra("url", post.imageUrl)
                    context.startActivity(viewer)
                }
            }
        } else {
            views.imageCard.visibility = android.view.View.GONE
            views.imageCard.setOnClickListener(null)
        }

        // زر الإجراء (مثلا: قيّم التطبيق) كيبان غير فالمنشورات اللي فيها رابط
        if (postLink.isNotEmpty()) {
            views.btnPostAction.visibility = android.view.View.VISIBLE
            views.btnPostAction.text = com.etudiantsdroitmaroc.app.utils.LinkOpener.buttonLabel(post)
            views.btnPostAction.setOnClickListener {
                com.etudiantsdroitmaroc.app.utils.LinkOpener.open(context, postLink)
            }
        } else {
            views.btnPostAction.visibility = android.view.View.GONE
            views.btnPostAction.setOnClickListener(null)
        }
        val openAuthorProfile = android.view.View.OnClickListener {
            val intent = android.content.Intent(context, com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity::class.java)
            intent.putExtra("uid", post.authorUid)
            context.startActivity(intent)
        }
        views.ivAuthorPhoto.setOnClickListener(openAuthorProfile)
        views.tvAuthorName.setOnClickListener(openAuthorProfile)
        val openComments = android.view.View.OnClickListener {
            val intent = android.content.Intent(context, CommentsActivity::class.java)
            intent.putExtra("postId", post.id)
            context.startActivity(intent)
        }
        views.btnComments.setOnClickListener(openComments)
        views.btnOpenPost.setOnClickListener(openComments)
        // بحال فيسبوك: العنوان والنص وعدادات الإعجاب والتعليقات كيحلو تفاصيل المنشور
        views.tvTitle.setOnClickListener(openComments)
        views.tvContent.setOnClickListener(openComments)
        views.tvReactionsCount?.setOnClickListener(openComments)
        views.tvCommentsSummary?.setOnClickListener(openComments)
        views.btnShare.setOnClickListener { sharePost(post) }
        // ضغطة طويلة على "إعجاب": اختيار تفاعل (بحال فيسبوك)
        views.btnLike.setOnLongClickListener { anchor ->
            showReactionPicker(anchor) { emoji ->
                val wasLiked = likedIds.contains(post.id)
                if (wasLiked && reactions[post.id] == emoji) return@showReactionPicker
                likedIds.add(post.id)
                reactions[post.id] = emoji
                if (!wasLiked) post.likesCount += 1
                applyLikeState(views, true, post.likesCount, post.commentsCount)
                onReact(post, emoji)
            }
            true
        }
        views.btnLike.setOnClickListener {
            // تحديث فوري (optimistic) قبل ما يرجع السيرفر
            val nowLiked = !likedIds.contains(post.id)
            if (nowLiked) { likedIds.add(post.id); reactions[post.id] = "👍"; post.likesCount += 1 }
            else { likedIds.remove(post.id); reactions.remove(post.id); post.likesCount = maxOf(0, post.likesCount - 1) }
            applyLikeState(views, nowLiked, post.likesCount, post.commentsCount)
            onLikeClick(post)
        }

        val myUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        views.btnPostMenu.visibility = android.view.View.VISIBLE
        if (post.authorUid == myUid) {
            views.btnPostMenu.setOnClickListener { anchor ->
                val popup = android.widget.PopupMenu(context, anchor)
                popup.menu.add("تعديل")
                popup.menu.add("حذف")
                popup.menu.add("مشاركة")
                popup.setOnMenuItemClickListener { item ->
                    when (item.title) {
                        "تعديل" -> onEditClick(post)
                        "حذف" -> onDeleteClick(post)
                        "مشاركة" -> sharePost(post)
                    }
                    true
                }
                popup.show()
            }
        } else {
            // حساب الإدارة: كيقدر يحيد أي منشور
            val iAmAdmin = OfficialAccounts.isOfficial(myUid.orEmpty())
            views.btnPostMenu.setOnClickListener { anchor ->
                val popup = android.widget.PopupMenu(context, anchor)
                popup.menu.add("مشاركة")
                popup.menu.add("إبلاغ")
                if (iAmAdmin) popup.menu.add("حذف المنشور")
                popup.menu.add("حظر ${post.authorName}")
                popup.setOnMenuItemClickListener { item ->
                    when (item.title) {
                        "مشاركة" -> sharePost(post)
                        "إبلاغ" -> onReportClick(post)
                        "حذف المنشور" -> onDeleteClick(post)
                        else -> onBlockClick(post)
                    }
                    true
                }
                popup.show()
            }
        }
    }

    /** شريحة الفئة: الإعلان من الحساب الرسمي، وباقي المنشورات حسب الفئة المختارة */
    private fun bindCategory(views: PostViews, post: Post) {
        val label: String
        val bg: String
        val fg: String
        if (OfficialAccounts.isOfficial(post.authorUid)) {
            label = "إعلان"; bg = "#FBF0D9"; fg = "#9C6C16"
        } else if (post.category == "ملخص") {
            label = "ملخص"; bg = "#DDF5E9"; fg = "#0D8A4E"
        } else if (post.category == "نقاش") {
            label = "نقاش"; bg = "#EFE4FE"; fg = "#6B2FC4"
        } else {
            label = "سؤال"; bg = "#E6F0FF"; fg = "#2B6CDF"
        }
        views.tvCategory.text = label
        // فالوضع الليلي الشريحة كتولي شفافة بشوية والنص كياخد اللون الفاتح،
        // حيت الألوان الباهتة كتضوي بزاف فوق كارت غامق
        val night = (views.root.context.resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val bgColor = android.graphics.Color.parseColor(bg)
        val fgColor = android.graphics.Color.parseColor(fg)
        views.tvCategory.backgroundTintList = android.content.res.ColorStateList.valueOf(
            if (night) androidx.core.graphics.ColorUtils.setAlphaComponent(bgColor, 0x33) else bgColor
        )
        views.tvCategory.setTextColor(if (night) bgColor else fgColor)
    }

    private fun showReactionPicker(anchor: android.view.View, onPick: (String) -> Unit) {
        val d = context.resources.displayMetrics.density
        val row = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            setPadding((8 * d).toInt(), (6 * d).toInt(), (8 * d).toInt(), (6 * d).toInt())
            setBackgroundResource(com.etudiantsdroitmaroc.app.R.drawable.bg_forum_tag)
        }
        val popup = android.widget.PopupWindow(row, android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT, true)
        popup.elevation = 8 * d
        listOf("👍", "❤️", "😂", "😮", "😢", "😡").forEach { emoji ->
            row.addView(android.widget.TextView(context).apply {
                text = emoji
                textSize = 26f
                setPadding((8 * d).toInt(), (4 * d).toInt(), (8 * d).toInt(), (4 * d).toInt())
                setOnClickListener { popup.dismiss(); onPick(emoji) }
            })
        }
        popup.showAsDropDown(anchor, 0, -(anchor.height + (56 * d).toInt()))
    }

    /** مشاركة خارج التطبيق: مقتطف قصير من النص + رابط التطبيق على Play (بلا اسم الكاتب) */
    private fun sharePost(post: com.etudiantsdroitmaroc.app.data.model.Post) {
        // نفس ورقة المشاركة ونفس النص كيما فصفحة المنشور
        val activity = context as? android.app.Activity ?: return
        com.etudiantsdroitmaroc.app.utils.ShareSheet.show(activity, post.content)
    }

    /** النص بلا الهاشتاغات + شريحة (chip) لكل هاشتاغ (حتى 2) */
    private fun bindContentAndTags(views: PostViews, content: String) {
        val tags = HASHTAG.findAll(content).map { it.value }.distinct().take(2).toList()
        val body = if (tags.isEmpty()) content else {
            val stripped = HASHTAG.replace(content, "").replace(Regex("[ \\t]{2,}"), " ").trim()
            if (stripped.isEmpty()) content else stripped
        }
        // السطر الأول هو العنوان، وباقي النص كيبان تحت بخط أصغر
        val cut = body.indexOf('\n')
        val title = (if (cut > 0) body.substring(0, cut) else body).trim()
        val rest = if (cut > 0) body.substring(cut + 1).trim() else ""
        com.etudiantsdroitmaroc.app.utils.LinkifyHelper.setText(views.tvTitle, title)
        if (rest.isEmpty()) {
            views.tvContent.text = ""
            views.tvContent.visibility = android.view.View.GONE
        } else {
            views.tvContent.visibility = android.view.View.VISIBLE
            com.etudiantsdroitmaroc.app.utils.LinkifyHelper.setText(views.tvContent, rest)
        }
        views.llTags.removeAllViews()
        if (tags.isEmpty()) {
            views.llTags.visibility = android.view.View.GONE
            return
        }
        views.llTags.visibility = android.view.View.VISIBLE
        val d = context.resources.displayMetrics.density
        tags.forEach { tag ->
            val chip = android.widget.TextView(context).apply {
                text = tag
                setTextColor(androidx.core.content.ContextCompat.getColor(context, com.etudiantsdroitmaroc.app.R.color.link_blue))
                textSize = 13f
                setBackgroundResource(com.etudiantsdroitmaroc.app.R.drawable.bg_forum_tag)
                setPadding((12 * d).toInt(), (6 * d).toInt(), (12 * d).toInt(), (6 * d).toInt())
            }
            val lp = android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lp.marginEnd = (8 * d).toInt()
            views.llTags.addView(chip, lp)
        }
    }

    /** كيرجع الـ index الحقيقي فـ لائحة المنشورات، محسوب بلا الأسطر ديال الإعلانات */
    private fun postIndexFor(position: Int): Int {
        if (!adsEnabled()) return position
        if (position < FIRST_AD_AFTER) return position
        val adsBefore = (position - FIRST_AD_AFTER) / adPeriod
        return position - 1 - adsBefore
    }

    private fun bindAd(holder: AdVH, position: Int) {
        // السطر ممكن يكون تخبى من قبل (إعلان ما تحملش) وكيتعاود استعمالو
        holder.binding.root.visibility = android.view.View.VISIBLE
        val existing = loadedAds[position]
        if (existing != null) {
            populateNativeAdView(existing, holder)
            return
        }
        // بلا موافقة الإعلانات ما كنطلبو حتى إعلان، والبلاصة كتطوى.
        // والطلب كيتسنى callback ديال الموافقة قبل ما يتطلق.
        com.etudiantsdroitmaroc.app.utils.ConsentManager.whenAdsReady(
            context,
            onReady = { loadFeedAd(holder, position) },
            onBlocked = { holder.binding.root.visibility = android.view.View.GONE }
        )
    }

    /** الطلب ديال الإعلان: كيتبنى غير من بعد الموافقة، ماشي قبلها */
    private fun loadFeedAd(holder: AdVH, position: Int) {
        loadedAds[position]?.let { cached ->
            populateNativeAdView(cached, holder)
            return
        }
        val adLoader = AdLoader.Builder(context, com.etudiantsdroitmaroc.app.utils.AdsConfig.nativeUnitId(context))
            .forNativeAd { nativeAd ->
                loadedAds[position] = nativeAd
                if (holder.bindingAdapterPosition == position) populateNativeAdView(nativeAd, holder)
            }
            .withAdListener(object : com.google.android.gms.ads.AdListener() {
                override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                    // ما جاش إعلان: كنطويو البلاصة فحالها وكيبقى الفيد خدام
                    holder.binding.root.visibility = android.view.View.GONE
                    com.etudiantsdroitmaroc.app.utils.AdDiag.log(
                        context, "ad_fail", "native_feed", error.code, error.message
                    )
                }
            })
            .build()
        adLoader.loadAd(AdRequest.Builder().build())
    }

    private fun populateNativeAdView(nativeAd: NativeAd, holder: AdVH) {
        val adView = holder.binding.root
        adView.visibility = android.view.View.VISIBLE
        adView.headlineView = holder.binding.adHeadline
        adView.bodyView = holder.binding.adBody
        adView.callToActionView = holder.binding.adCallToAction
        adView.iconView = holder.binding.adAppIcon

        holder.binding.adHeadline.text = nativeAd.headline
        holder.binding.adBody.text = nativeAd.body
        holder.binding.adCallToAction.text = nativeAd.callToAction
        nativeAd.icon?.let { holder.binding.adAppIcon.setImageDrawable(it.drawable) }

        adView.setNativeAd(nativeAd)
    }

    override fun getItemCount(): Int {
        if (posts.isEmpty()) return 0
        if (!adsEnabled()) return posts.size
        val adsCount = 1 + (posts.size - FIRST_AD_AFTER) / thenEvery
        return posts.size + adsCount
    }

    fun updateData(newPosts: List<Post>) {
        posts = newPosts
        loadedAds.values.forEach { it.destroy() }
        loadedAds.clear()
        notifyDataSetChanged()
    }
}
