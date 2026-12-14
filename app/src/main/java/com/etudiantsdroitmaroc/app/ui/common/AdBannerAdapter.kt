package com.etudiantsdroitmaroc.app.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.databinding.ItemAdBannerBinding
import com.etudiantsdroitmaroc.app.utils.CustomAd

/**
 * سطر واحد: شريط إعلان الأدمين فوق لائحة المحتوى.
 * إلا ما كانش إعلان (ولا اللائحة خاوية) السطر ما كاينش أصلا، فما كاين لا فراغ لا إزاحة.
 * كيتستعمل مع ConcatAdapter فوق لائحة الملفات، فما كيبدلش والو فـ PdfCardAdapter.
 */
class AdBannerAdapter(private val onTap: (CustomAd) -> Unit) :
    RecyclerView.Adapter<AdBannerAdapter.VH>() {

    private var ad: CustomAd? = null

    class VH(val b: ItemAdBannerBinding) : RecyclerView.ViewHolder(b.root)

    /** بدل الإعلان المعروض (null كتحيد السطر نهائيا) */
    fun show(newAd: CustomAd?) {
        val had = ad != null
        val has = newAd != null
        ad = newAd
        when {
            !had && has -> notifyItemInserted(0)
            had && !has -> notifyItemRemoved(0)
            had && has -> notifyItemChanged(0)
        }
    }

    override fun getItemCount() = if (ad == null) 0 else 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemAdBannerBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val a = ad ?: return
        val b = holder.b
        b.tvAdBannerTitle.text = a.title
        Glide.with(b.ivAdBannerThumb.context)
            .load(a.imageUrl)
            .centerCrop()
            .into(b.ivAdBannerThumb)
        b.rootAdBanner.contentDescription = "إعلان: " + a.title
        b.rootAdBanner.setOnClickListener { onTap(a) }
    }
}
