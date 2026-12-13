package com.etudiantsdroitmaroc.app.ui.home

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.ItemHomeSectionBinding
import com.etudiantsdroitmaroc.app.databinding.ItemNativeAdBinding
import com.etudiantsdroitmaroc.app.utils.AdsConfig
import com.etudiantsdroitmaroc.app.utils.ConsentManager
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.nativead.NativeAd

/** سطر فالرئيسية: يا إما قسم، يا إما بلاصة إعلان */
sealed class HomeItem {
    data class Section(
        val token: String,
        val title: String,
        val photo: Int,
        val ring: String,
        val onClick: () -> Unit
    ) : HomeItem()

    data class AdSlot(val token: String) : HomeItem()
}

/**
 * كيرسم أسطر الرئيسية بالترتيب اللي كيجي من app_config/home_layout.
 * الإعلان كيتطلب غير فاش كيوصل السطر للشاشة (bind)، وإلا فشل كيطوى السطر بلا فراغ.
 */
class HomeRowsAdapter(private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<HomeItem>()
    private val loadedAds = mutableMapOf<Int, NativeAd>()
    private val failedSlots = mutableSetOf<Int>()
    private val loadingSlots = mutableSetOf<Int>()

    fun submit(newItems: List<HomeItem>) {
        items.clear()
        items.addAll(newItems)
        loadedAds.clear()
        failedSlots.clear()
        loadingSlots.clear()
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int =
        if (items[position] is HomeItem.AdSlot) TYPE_AD else TYPE_SECTION

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_AD) {
            AdVH(ItemNativeAdBinding.inflate(inflater, parent, false))
        } else {
            SectionVH(ItemHomeSectionBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is HomeItem.Section -> (holder as SectionVH).bind(item)
            is HomeItem.AdSlot -> (holder as AdVH).bind(position, item)
        }
    }

    inner class SectionVH(private val b: ItemHomeSectionBinding) :
        RecyclerView.ViewHolder(b.root) {
        fun bind(item: HomeItem.Section) {
            b.tvSectionTitle.text = item.title
            b.ivSectionIcon.setImageResource(item.photo)
            b.cardIcon.strokeColor = android.graphics.Color.parseColor(item.ring)
            b.root.setOnClickListener { item.onClick() }
        }
    }

    inner class AdVH(private val b: ItemNativeAdBinding) :
        RecyclerView.ViewHolder(b.root) {
        fun bind(position: Int, item: HomeItem.AdSlot) {
            if (failedSlots.contains(position)) { collapse(); return }
            val cached = loadedAds[position]
            if (cached != null) { populate(cached); return }
            if (loadingSlots.contains(position)) return
            if (!AdsConfig.feedAdEnabled(context) ||
                !ConsentManager.canRequestAds(context)
            ) {
                failedSlots.add(position)
                collapse()
                return
            }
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

    companion object {
        private const val TYPE_SECTION = 0
        private const val TYPE_AD = 1
    }
}
