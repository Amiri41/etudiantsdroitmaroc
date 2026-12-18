package com.etudiantsdroitmaroc.app.ui.common

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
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

/** حالة الملف فالكارط: عادي، كيتحمل دابا، ولا محمل */
enum class PdfCardState { NONE, DOWNLOADING, DOWNLOADED }

/**
 * كارط ملف فقائمة عمودية: غلاف (صفحة الملف الأولى) ولا مربع كحلي بالرقم، الاسم،
 * سطر الأستاذ، شارة PDF والحجم، وعلى اليسار ⋮ وزر التحميل بحالاتو الثلاثة.
 */
data class PdfCardItem(
    val id: String,
    val title: String,
    /** الحجم والنوع */
    val meta: String = "",
    /** سطر تحت الاسم (وصف الملف / الأستاذ) */
    val author: String = "",
    val state: PdfCardState = PdfCardState.NONE,
    /** نسبة التحميل 0..100، و -1 إلا ما عرفناش حجم الملف */
    val progress: Int = -1,
    /** رقم الملف فالقائمة، كيبان فالغلاف حتى يترسم */
    val number: Int = 0,
    /** صفحة الملف الأولى إلا كانت مرسومة من قبل (ملف محمل) */
    val thumb: Bitmap? = null,
    /** غلاف الملف من R2، مشتق من مفتاح الملف (فارغ إلا كان رابط خارجي) */
    val coverUrl: String = ""
)

class PdfCardAdapter(
    private val onClick: (PdfCardItem) -> Unit,
    private val onDownload: (PdfCardItem) -> Unit,
    private val onMore: (PdfCardItem, View) -> Unit,
    /** كيتنادى مرة وحدة لكل غلاف ما تحملش، باش ما نعاودوش نطلبوه */
    private val onCoverMissing: (String) -> Unit = {}
) : ListAdapter<PdfCardItem, PdfCardAdapter.VH>(Diff) {

    class VH(val b: ItemPdfCardBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemPdfCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        val b = holder.b
        b.tvPdfTitle.text = item.title
        val author = item.author.trim()
        b.tvPdfAuthor.text = author
        b.tvPdfAuthor.visibility = if (author.isEmpty()) View.GONE else View.VISIBLE
        b.tvPdfMeta.text = item.meta.trim()

        bindCover(b, item)

        bindState(b, item.state, item.progress)

        b.root.setOnClickListener { onClick(item) }
        b.rowFile.setOnClickListener { onClick(item) }
        b.btnDownload.setOnClickListener {
            if (item.state != PdfCardState.DOWNLOADING) onDownload(item)
        }
        b.btnMore.setOnClickListener { onMore(item, b.btnMore) }
    }

    /** تحديث نسبة التحميل بلا ما نعاودو نربطو الكارط كامل */
    override fun onBindViewHolder(holder: VH, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty() && payloads[0] is Int) {
            bindState(holder.b, PdfCardState.DOWNLOADING, payloads[0] as Int)
            return
        }
        super.onBindViewHolder(holder, position, payloads)
    }

    fun updateProgress(id: String, progress: Int) {
        val index = currentList.indexOfFirst { it.id == id }
        if (index >= 0) notifyItemChanged(index, progress)
    }

    /**
     * الغلاف: صفحة الملف المرسومة محليا (ملف محمل) أولا، وإلا صورة الغلاف من R2،
     * وإلا المربع الكحلي بالرقم. الرقم كيبقى باين حتى توصل الصورة، فما كاين حتى فراغ.
     */
    private fun bindCover(b: ItemPdfCardBinding, item: PdfCardItem) {
        val image = b.ivPdfThumb
        val glide = Glide.with(image)
        glide.clear(image)
        val number = if (item.number > 0) item.number.toString() else ""
        b.tvPdfThumbNum.text = number
        val thumb = item.thumb
        if (thumb != null) {
            image.setImageBitmap(thumb)
            image.visibility = View.VISIBLE
            b.tvPdfThumbNum.visibility = View.GONE
            return
        }
        image.setImageDrawable(null)
        // Keep a measured target while the numbered placeholder is visible.
        image.visibility = View.INVISIBLE
        b.tvPdfThumbNum.visibility = View.VISIBLE
        val url = item.coverUrl.trim()
        if (url.isEmpty()) return
        val resources = image.resources
        val width = image.width.takeIf { it > 0 }
            ?: resources.getDimensionPixelSize(R.dimen.pdf_cover_width)
        val height = image.height.takeIf { it > 0 }
            ?: resources.getDimensionPixelSize(R.dimen.pdf_cover_height)
        glide.load(url)
            .override(width, height)
            .centerCrop()
            .addListener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?, model: Any?, target: Target<Drawable>, isFirstResource: Boolean
                ): Boolean {
                    onCoverMissing(url)
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable, model: Any, target: Target<Drawable>,
                    dataSource: DataSource, isFirstResource: Boolean
                ): Boolean {
                    image.visibility = View.VISIBLE
                    b.tvPdfThumbNum.visibility = View.GONE
                    return false
                }
            })
            .into(image)
    }

    private fun bindState(b: ItemPdfCardBinding, state: PdfCardState, progress: Int) {
        val ctx = b.root.context
        when (state) {
            PdfCardState.DOWNLOADED -> {
                b.btnDownload.setBackgroundResource(R.drawable.bg_download_done)
                b.ivDownloadIcon.setImageResource(R.drawable.ic_check)
                b.ivDownloadIcon.setColorFilter(ContextCompat.getColor(ctx, R.color.green))
                b.ivDownloadIcon.visibility = View.VISIBLE
                b.tvDownloadPercent.visibility = View.GONE
                b.pbDownload.visibility = View.GONE
                b.btnDownload.contentDescription = "تم التحميل"
                b.btnDownload.isEnabled = true
            }
            PdfCardState.DOWNLOADING -> {
                b.btnDownload.setBackgroundResource(R.drawable.bg_ring_gold)
                b.ivDownloadIcon.visibility = View.GONE
                b.tvDownloadPercent.visibility = View.VISIBLE
                b.tvDownloadPercent.text = if (progress >= 0) "$progress%" else "…"
                b.pbDownload.visibility = View.VISIBLE
                b.pbDownload.isIndeterminate = progress < 0
                if (progress >= 0) b.pbDownload.progress = progress
                b.btnDownload.contentDescription = "كيتحمل"
                b.btnDownload.isEnabled = false
            }
            else -> {
                b.btnDownload.setBackgroundResource(R.drawable.bg_download_circle)
                b.ivDownloadIcon.setImageResource(R.drawable.ic_download)
                b.ivDownloadIcon.setColorFilter(ContextCompat.getColor(ctx, R.color.white))
                b.ivDownloadIcon.visibility = View.VISIBLE
                b.tvDownloadPercent.visibility = View.GONE
                b.pbDownload.visibility = View.GONE
                b.btnDownload.contentDescription = "تحميل الملف"
                b.btnDownload.isEnabled = true
            }
        }
    }

    companion object Diff : DiffUtil.ItemCallback<PdfCardItem>() {
        override fun areItemsTheSame(a: PdfCardItem, b: PdfCardItem) = a.id == b.id
        override fun areContentsTheSame(a: PdfCardItem, b: PdfCardItem) = a == b
    }
}
