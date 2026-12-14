package com.etudiantsdroitmaroc.app.ui.home

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.ItemCustomAdBinding
import com.etudiantsdroitmaroc.app.databinding.ItemHomeSectionBinding
import com.etudiantsdroitmaroc.app.databinding.ItemNativeAdBinding
import com.etudiantsdroitmaroc.app.utils.AdsConfig
import com.etudiantsdroitmaroc.app.utils.ConsentManager
import com.etudiantsdroitmaroc.app.utils.CustomAd
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.nativead.NativeAd

/** سطر فالرئيسية: يا إما قسم، يا إما بلاصة إعلان AdMob، يا إما الإعلان الخاص بالأدمين */
sealed class HomeItem {
    data class Section(
        val token: String,
        val title: String,
        val photo: Int,
        val ring: String,
        val onClick: () -> Unit
    ) : HomeItem()

    data class AdSlot(val token: String) : HomeItem()

    /** إعلان الأدمين: صورة + رابط + سطر نص، وكيتبدل بالدور إلا كان أكثر من واحد */
    data class CustomAdSlot(val token: String, val ads: List<CustomAd>) : HomeItem()
}

/**
 * كيرسم أسطر الرئيسية بالترتيب اللي كيجي من app_config/home_layout.
 * الإعلان كيتطلب غير فاش كيوصل السطر للشاشة (bind)، وإلا فشل كيطوى السطر بلا فراغ.
 * السطور كتدخل بحركة قصيرة متتالية مرة وحدة عند الفتح (ماشي مع السكرول).
 */
class HomeRowsAdapter(private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<HomeItem>()
    private val loadedAds = mutableMapOf<Int, NativeAd>()
    private val failedSlots = mutableSetOf<Int>()
    private val loadingSlots = mutableSetOf<Int>()
    private val animatedPositions = HashSet<Int>()
    private var customIndex = 0
    /** سطر باهت تحت اسم كل قسم، مفتاحو معرّف القسم */
    private val subtitles = HashMap<String, String>()

    // الحركة كتبقى مطفية إلا طفاها الأدمين من اللوحة، ولا إلا كان النظام طافي الأنيماسيون
    private val entranceOn: Boolean =
        AdsConfig.homeAnimEnabled(context) && animationsAllowed()

    fun submit(newItems: List<HomeItem>, newSubtitles: Map<String, String> = emptyMap()) {
        items.clear()
        items.addAll(newItems)
        subtitles.clear()
        subtitles.putAll(newSubtitles)
        loadedAds.clear()
        failedSlots.clear()
        loadingSlots.clear()
        animatedPositions.clear()
        customIndex = 0
        notifyDataSetChanged()
    }

    /**
     * تحديث السطور الباهتة بعد ما توصلو الأعداد من السيرفر (شحال من فصل فكل قسم).
     * كيبدل غير النص، بلا ما يعاود يرسم الكارط ولا يعاود يدير الحركة.
     */
    fun updateSubtitles(newSubtitles: Map<String, String>) {
        var changed = false
        newSubtitles.forEach { (token, text) ->
            if (subtitles[token] != text) {
                subtitles[token] = text
                changed = true
            }
        }
        if (!changed) return
        items.forEachIndexed { index, item ->
            if (item is HomeItem.Section) notifyItemChanged(index, PAYLOAD_SUBTITLE)
        }
    }

    /** شحال من إعلان مخصص عند الأدمين (باش نعرفو واش نبدلو بالدور) */
    fun customAdCount(): Int =
        (items.firstOrNull { it is HomeItem.CustomAdSlot } as? HomeItem.CustomAdSlot)?.ads?.size ?: 0

    /** كيدوز للإعلان المخصص اللي من بعد، مع تبديل ناعم */
    fun advanceCustomAd() {
        val pos = items.indexOfFirst { it is HomeItem.CustomAdSlot }
        if (pos < 0) return
        val slot = items[pos] as HomeItem.CustomAdSlot
        if (slot.ads.size < 2) return
        customIndex = (customIndex + 1) % slot.ads.size
        notifyItemChanged(pos, PAYLOAD_ROTATE)
    }

    override fun getItemViewType(position: Int): Int = when (items[position]) {
        is HomeItem.AdSlot -> TYPE_AD
        is HomeItem.CustomAdSlot -> TYPE_CUSTOM
        else -> TYPE_SECTION
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_AD -> AdVH(ItemNativeAdBinding.inflate(inflater, parent, false))
            TYPE_CUSTOM -> CustomAdVH(ItemCustomAdBinding.inflate(inflater, parent, false))
            else -> SectionVH(ItemHomeSectionBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        bind(holder, position, fadeOnly = false)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.contains(PAYLOAD_SUBTITLE) && holder is SectionVH) {
            (items.getOrNull(position) as? HomeItem.Section)?.let { holder.bindSubtitle(it) }
            return
        }
        val rotate = payloads.isNotEmpty() && payloads[0] == PAYLOAD_ROTATE
        bind(holder, position, fadeOnly = rotate)
    }

    private fun bind(holder: RecyclerView.ViewHolder, position: Int, fadeOnly: Boolean) {
        val item = items.getOrNull(position) ?: return
        when (item) {
            is HomeItem.Section -> (holder as SectionVH).bind(item)
            is HomeItem.AdSlot -> (holder as AdVH).bind(position, item)
            is HomeItem.CustomAdSlot -> (holder as CustomAdVH).bind(item, crossfade = fadeOnly)
        }
        if (!fadeOnly) animateEntrance(holder.itemView, position)
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        holder.itemView.animate().cancel()
        holder.itemView.alpha = 1f
        holder.itemView.translationY = 0f
        super.onViewRecycled(holder)
    }

    /**
     * دخول السطر: فيد خفيف مع طلعة صغيرة، بين 40 و60 مللي ثانية بين السطور،
     * والمجموع كامل تحت 400 مللي ثانية. كل سطر كيتحرك مرة وحدة فقط.
     */
    private fun animateEntrance(view: View, position: Int) {
        if (!entranceOn) {
            view.alpha = 1f
            view.translationY = 0f
            return
        }
        if (!animatedPositions.add(position)) return
        val staggerMs = 45L
        val total = itemCount.coerceAtLeast(1)
        val durationMs = (380L - staggerMs * (total - 1)).coerceIn(120L, 240L)
        view.alpha = 0f
        view.translationY = 18f * view.resources.displayMetrics.density
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(staggerMs * position)
            .setDuration(durationMs)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    /** واش النظام كيسمح بالأنيماسيون (إعداد "حيد الأنيماسيون" فالوصولية) */
    private fun animationsAllowed(): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.animation.ValueAnimator.areAnimatorsEnabled()
        } else {
            android.provider.Settings.Global.getFloat(
                context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) != 0f
        }
    } catch (_: Exception) {
        true
    }

    inner class SectionVH(private val b: ItemHomeSectionBinding) :
        RecyclerView.ViewHolder(b.root) {
        fun bind(item: HomeItem.Section) {
            b.tvSectionTitle.text = item.title
            bindSubtitle(item)
            b.ivSectionIcon.setImageResource(item.photo)
            // الإطار كيتبع الثيم (ذهبي نهار / هادي ليل) بدل لون خاص بكل قسم
            b.cardIcon.strokeColor = androidx.core.content.ContextCompat.getColor(
                b.root.context, com.etudiantsdroitmaroc.app.R.color.section_ring
            )
            b.root.setOnClickListener { item.onClick() }
        }

        /** السطر الباهت: كيتخبى إلا ما كانش نص */
        fun bindSubtitle(item: HomeItem.Section) {
            val sub = subtitles[item.token].orEmpty().trim()
            b.tvSectionSubtitle.text = sub
            b.tvSectionSubtitle.visibility = if (sub.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    inner class AdVH(private val b: ItemNativeAdBinding) :
        RecyclerView.ViewHolder(b.root) {
        fun bind(position: Int, item: HomeItem.AdSlot) {
            if (failedSlots.contains(position)) { collapse(); return }
            val cached = loadedAds[position]
            if (cached != null) { populate(cached); return }
            if (loadingSlots.contains(position)) return
            if (!AdsConfig.feedAdEnabled(context)) {
                failedSlots.add(position)
                collapse()
                return
            }
            // الإعلان ما كيتطلبش حتى يرد callback ديال الموافقة (شوف ConsentManager.whenAdsReady)
            ConsentManager.whenAdsReady(
                context,
                onReady = { loadNativeAd(position) },
                onBlocked = {
                    failedSlots.add(position)
                    if (bindingAdapterPosition == position) collapse()
                }
            )
        }

        /** الطلب ديال الإعلان: كيتبنى غير من بعد الموافقة، ماشي قبلها */
        private fun loadNativeAd(position: Int) {
            if (failedSlots.contains(position) || loadingSlots.contains(position)) return
            loadingSlots.add(position)
            val loader = AdLoader.Builder(context, AdsConfig.nativeUnitId(context))
                .forNativeAd { ad ->
                    loadingSlots.remove(position)
                    loadedAds[position] = ad
                    if (bindingAdapterPosition == position) populate(ad)
                }
                .withAdListener(object : com.google.android.gms.ads.AdListener() {
                    override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                        loadingSlots.remove(position)
                        failedSlots.add(position)
                        if (bindingAdapterPosition == position) collapse()
                    }
                })
                .build()
            loader.loadAd(AdRequest.Builder().build())
        }

        private fun populate(ad: NativeAd) {
            val v = b.root
            v.layoutParams = v.layoutParams.apply { height = ViewGroup.LayoutParams.WRAP_CONTENT }
            v.visibility = View.VISIBLE
            v.headlineView = b.adHeadline
            v.bodyView = b.adBody
            v.callToActionView = b.adCallToAction
            v.iconView = b.adAppIcon
            b.adHeadline.text = ad.headline
            b.adBody.text = ad.body
            b.adCallToAction.text = ad.callToAction
            ad.icon?.let { b.adAppIcon.setImageDrawable(it.drawable) }
            v.setNativeAd(ad)
        }

        /** ما جاش إعلان: السطر كيطوى بلا ما يخلي فراغ */
        private fun collapse() {
            val v = b.root
            v.visibility = View.GONE
            v.layoutParams = v.layoutParams.apply { height = 0 }
        }
    }

    inner class CustomAdVH(private val b: ItemCustomAdBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(item: HomeItem.CustomAdSlot, crossfade: Boolean) {
            if (item.ads.isEmpty()) { collapse(); return }
            val ad = item.ads[customIndex % item.ads.size]
            b.root.visibility = View.VISIBLE
            b.root.layoutParams = b.root.layoutParams.apply {
                height = ViewGroup.LayoutParams.WRAP_CONTENT
            }
            b.tvCustomTitle.text = ad.title
            b.tvCustomTitle.visibility = if (ad.title.isBlank()) View.GONE else View.VISIBLE
            val request = Glide.with(b.ivCustomImage).load(ad.imageUrl)
            if (crossfade) {
                request.transition(DrawableTransitionOptions.withCrossFade(280))
                    .into(b.ivCustomImage)
            } else {
                request.into(b.ivCustomImage)
            }
            b.root.setOnClickListener {
                val url = normaliseUrl(ad.linkUrl)
                if (url != null) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (_: Exception) {
                        // ما كاينش تطبيق كيحل الروابط: ما نديرو والو
                    }
                }
            }
            if (crossfade) {
                fadeIn(b.tvCustomTitle)
            } else {
                b.ivCustomImage.alpha = 1f
                b.tvCustomTitle.alpha = 1f
            }
        }

        /** تبديل الإعلان المخصص: يطفي، يبدل المحتوى، ومن بعد يشعل */
        private fun fadeIn(v: View) {
            v.animate().cancel()
            v.alpha = 0f
            v.animate().alpha(1f).setDuration(280).start()
        }

        private fun collapse() {
            val v = b.root
            v.visibility = View.GONE
            v.layoutParams = v.layoutParams.apply { height = 0 }
        }
    }

    private fun normaliseUrl(raw: String): String? {
        val u = raw.trim()
        if (u.isEmpty()) return null
        return if (u.startsWith("http://") || u.startsWith("https://")) u else "https://$u"
    }

    companion object {
        private const val TYPE_SECTION = 0
        private const val TYPE_AD = 1
        private const val TYPE_CUSTOM = 2
        private const val PAYLOAD_ROTATE = "rotate"
        private const val PAYLOAD_SUBTITLE = "subtitle"
    }
}
