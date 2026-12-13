package com.etudiantsdroitmaroc.app.ui.common

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.ItemPdfCardBinding

/** كارط ملف فشبكة جوج فالصف: الاسم، الحجم وحالة التحميل */
data class PdfCardItem(
    val id: String,
    val title: String,
    val meta: String = "",
    val downloaded: Boolean = false,
    /** أغلفة الملف بالترتيب: اليدوي، ومن بعد المشتق. أول واحد كيتحمل كيبان،
     *  وإلا ما تحملش حتى واحد، الكارط كترجع بلا غلاف */
    val coverUrls: List<String> = emptyList()
)

/**
 * شبكة الملفات: كارط كحلي بحال أسطر الرئيسية، وزر التحميل الذهبي هو الفعل الوحيد فالكارط.
 * النقر على الكارط كيفتح الملف، والنقر على الزر كيحمل (ولا كيفتح إلا كان محمل).
 */
class PdfCardAdapter(
    private val onClick: (PdfCardItem) -> Unit,
    private val onDownload: (PdfCardItem) -> Unit,
    /** كيتنادى مرة وحدة لكل رابط ما تلقاش، باش ما نعاودوش نطلبوه */
    private val onCoverMissing: (String) -> Unit = {}
) : ListAdapter<PdfCardItem, PdfCardAdapter.VH>(Diff) {

    class VH(val b: ItemPdfCardBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemPdfCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        val b = holder.b
        b.tvPdfTitle.text = item.title
        val meta = item.meta.trim()
        b.tvPdfMeta.text = meta
        b.tvPdfMeta.visibility = if (meta.isEmpty()) View.GONE else View.VISIBLE
        val icon = if (item.downloaded) R.drawable.ic_check else R.drawable.ic_download
        val label = if (item.downloaded) "محمل" else "تحميل"
        b.btnDownload.setImageResource(icon)
        b.btnDownload.contentDescription = label
        b.btnDownloadCover.setImageResource(icon)
        b.btnDownloadCover.contentDescription = label

        bindCover(b, item)

        b.root.setOnClickListener { onClick(item) }
        b.btnDownload.setOnClickListener { onDownload(item) }
        b.btnDownloadCover.setOnClickListener { onDownload(item) }
    }

    /** الغلاف: كيجرب الروابط بالترتيب (اليدوي، من بعد المشتق)، وأول واحد كيتحمل كيبان.
     *  إلا فشل واحد كيتسجل باش ما نعاودوش نطلبوه، وكننتقلو لللي من بعدو. */
    private fun bindCover(b: ItemPdfCardBinding, item: PdfCardItem, index: Int = 0) {
        val urls = item.coverUrls.filter { it.isNotBlank() }
        if (index >= urls.size) {
            showPlain(b)
            return
        }
        val url = urls[index]
        Glide.with(b.ivPdfCover)
            .load(url)
            .centerCrop()
            .addListener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?, model: Any?, target: Target<Drawable>, isFirstResource: Boolean
                ): Boolean {
                    onCoverMissing(url)
                    bindCover(b, item, index + 1)
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable, model: Any, target: Target<Drawable>,
                    dataSource: DataSource, isFirstResource: Boolean
                ): Boolean {
                    b.coverWrap.visibility = View.VISIBLE
                    b.topRow.visibility = View.GONE
                    return false
                }
            })
            .into(b.ivPdfCover)
    }

    private fun showPlain(b: ItemPdfCardBinding) {
        b.coverWrap.visibility = View.GONE
        b.topRow.visibility = View.VISIBLE
    }

    companion object Diff : DiffUtil.ItemCallback<PdfCardItem>() {
        override fun areItemsTheSame(a: PdfCardItem, b: PdfCardItem) = a.id == b.id
        override fun areContentsTheSame(a: PdfCardItem, b: PdfCardItem) = a == b
    }
}
