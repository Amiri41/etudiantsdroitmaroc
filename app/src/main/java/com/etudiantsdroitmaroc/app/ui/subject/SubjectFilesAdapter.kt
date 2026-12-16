package com.etudiantsdroitmaroc.app.ui.subject

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.ItemContentCardBinding
import com.etudiantsdroitmaroc.app.databinding.ItemNativeAdCompactBinding
import com.etudiantsdroitmaroc.app.ui.common.ContentCard
import com.google.android.gms.ads.nativead.NativeAd

/**
 * شبكة الملفات (بطاقات PDF) + سطر إعلان أصلي واحد مضغوط (compact native) فوسط اللائحة.
 *
 * قواعد مهمة:
 * - الإعلان كيتزاد غير إلا كان عندنا 4 ملفات على الأقل، وكيتحط فـ index 4 (بداية صف جديد)
 *   باش ما يقطعش صف من صفوف الشبكة.
 * - ما كاين حتى شي إعلان فوق ولا حدا أزرار الفتح/التحميل: سطر الإعلان عندو 8dp هوامش
 *   والبطاقات عندهم 8dp، يعني 16dp فراغ بيناتهم.
 * - إلا ما تحملش الإعلان (no fill / offline / ماكاينش موافقة) ما كيتزادش السطر أصلا،
 *   فالمحتوى ما كيتحركش.
 */
class SubjectFilesAdapter(
    private val onClick: (ContentCard) -> Unit,
    private val onStatusClick: (ContentCard) -> Unit,
    private val portrait: Boolean = true,
    /** موضع الإعلان فـ لائحة البطاقات؛ خاصو يكون زوجي باش يبدا صف جديد */
    private val adSlot: Int = 4
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_CARD = 0
        private const val TYPE_AD = 1
    }

    inner class CardVH(val b: ItemContentCardBinding) : RecyclerView.ViewHolder(b.root)
    inner class AdVH(val b: ItemNativeAdCompactBinding) : RecyclerView.ViewHolder(b.root)

    private val cards = ArrayList<ContentCard>()
    private var ad: NativeAd? = null
    private var adIndex = -1

    /** واش الموضع الحالي ديال الـ adapter هو سطر الإعلان (للـ GridLayoutManager) */
    fun isAdPosition(position: Int): Boolean = adIndex >= 0 && position == adIndex

    override fun getItemCount(): Int = cards.size + if (adIndex >= 0) 1 else 0

    override fun getItemViewType(position: Int): Int =
        if (isAdPosition(position)) TYPE_AD else TYPE_CARD

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_AD) {
            AdVH(ItemNativeAdCompactBinding.inflate(inflater, parent, false))
        } else {
            CardVH(ItemContentCardBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is AdVH) {
            bindAd(holder)
            return
        }
        val b = (holder as CardVH).b
        val c = cards[cardIndex(position)]
        (b.frameCardImage.layoutParams as ConstraintLayout.LayoutParams).dimensionRatio =
            if (portrait) "4:5" else "16:9"
        b.tvCardTitle.text = c.title
        b.tvCardTitle.isSelected = true
        b.tvCardDesc.text = c.description
        b.tvCardDesc.visibility = if (c.description.isBlank()) View.GONE else View.VISIBLE
        b.ivCardPlay.visibility = if (c.isVideo) View.VISIBLE else View.GONE

        val d = c.downloaded
        if (d == null) {
            b.ivCardStatus.visibility = View.GONE
        } else {
            b.ivCardStatus.visibility = View.VISIBLE
            b.ivCardStatus.setImageResource(if (d) R.drawable.ic_check_circle else R.drawable.ic_download)
        }

        if (c.imageUrl.isBlank()) {
            Glide.with(b.ivCardImage).clear(b.ivCardImage)
            b.ivCardImage.setImageResource(c.placeholderRes)
        } else {
            Glide.with(b.ivCardImage)
                .load(c.imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(c.placeholderRes)
                .error(c.placeholderRes)
                .centerCrop()
                .into(b.ivCardImage)
        }

        b.root.setOnClickListener { onClick(c) }
        b.ivCardStatus.setOnClickListener { onStatusClick(c) }
    }

    /** رقم البطاقة الحقيقي من موضع الـ adapter (كنحيّدو سطر الإعلان) */
    private fun cardIndex(position: Int): Int =
        if (adIndex >= 0 && position > adIndex) position - 1 else position

    private fun bindAd(holder: AdVH) {
        val nativeAd = ad ?: return
        val b = holder.b
        val view = b.root

        view.headlineView = b.adHeadline
        view.bodyView = b.adBody
        view.callToActionView = b.adCta

        b.adHeadline.text = nativeAd.headline ?: ""
        val body = nativeAd.body
        b.adBody.text = body ?: ""
        b.adBody.visibility = if (body.isNullOrBlank()) View.GONE else View.VISIBLE

        val cta = nativeAd.callToAction
        b.adCta.text = cta ?: ""
        b.adCta.visibility = if (cta.isNullOrBlank()) View.GONE else View.VISIBLE

        // صورة صغيرة: الأيقونة إلا كانت، وإلا صورة الإعلان (media) فنفس البلاصة
        val icon = nativeAd.icon
        val media = nativeAd.mediaContent
        when {
            icon != null -> {
                b.adIcon.setImageDrawable(icon.drawable)
                b.adIcon.visibility = View.VISIBLE
                b.adMedia.visibility = View.GONE
                view.mediaView = null
            }
            media != null && media.aspectRatio > 0f -> {
                b.adIcon.visibility = View.GONE
                b.adMedia.visibility = View.VISIBLE
                view.mediaView = b.adMedia
                b.adMedia.mediaContent = media
            }
            else -> {
                b.adIcon.visibility = View.GONE
                b.adMedia.visibility = View.GONE
                view.mediaView = null
            }
        }

        view.setNativeAd(nativeAd)
    }

    /** كيتزاد الإعلان إلا كان المحتوى كافي؛ إلا لا، كيتخبى بلا أثر */
    fun setAd(nativeAd: NativeAd, at: Int = adSlot) {
        val slot = if (cards.size > at) at else -1
        if (slot < 0) {
            nativeAd.destroy()
            return
        }
        ad?.destroy()
        ad = nativeAd
        adIndex = slot
        notifyItemInserted(adIndex)
    }

    fun submit(cardsList: List<ContentCard>) {
        cards.clear()
        cards.addAll(cardsList)
        // الإعلان كيبقى فبلاصتو إلا بقاو كافيين الملفات، وإلا كيتحيد
        adIndex = if (ad != null && cards.size > adSlot) adSlot else -1
        notifyDataSetChanged()
    }

    fun releaseAd() {
        ad?.destroy()
        ad = null
        adIndex = -1
    }
}
