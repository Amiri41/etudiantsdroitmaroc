package com.etudiantsdroitmaroc.app.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.ItemPdfCardBinding

/** حالة الملف فالكارط: عادي، كيتحمل دابا، ولا محمل */
enum class PdfCardState { NONE, DOWNLOADING, DOWNLOADED }

/** كارط ملف فقائمة عمودية: المربع الكحلي، الاسم، الحجم، وصف الأزرار «فتح» و«تحميل» */
data class PdfCardItem(
    val id: String,
    val title: String,
    val meta: String = "",
    val state: PdfCardState = PdfCardState.NONE,
    /** نسبة التحميل 0..100، و -1 إلا ما عرفناش حجم الملف */
    val progress: Int = -1
)

/**
 * قائمة الملفات: كارط أبيض فكل صف، مربع كحلي فيه أيقونة PDF، وتحتو صف الأزرار.
 * «فتح» ديما متاح، و«تحميل» كيولي «تم التحميل» (أخضر) ولا نسبة (ذهبي) وشريط تقدم.
 */
class PdfCardAdapter(
    private val onClick: (PdfCardItem) -> Unit,
    private val onDownload: (PdfCardItem) -> Unit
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
        bindState(b, item.state, item.progress)
        b.root.setOnClickListener { onClick(item) }
        b.rowFile.setOnClickListener { onClick(item) }
        b.btnOpen.setOnClickListener { onClick(item) }
        b.btnDownload.setOnClickListener {
            if (item.state != PdfCardState.DOWNLOADING) onDownload(item)
        }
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

    private fun bindState(b: ItemPdfCardBinding, state: PdfCardState, progress: Int) {
        val ctx = b.root.context
        when (state) {
            PdfCardState.DOWNLOADED -> {
                b.tvDownloadLabel.text = "تم التحميل"
                b.ivDownloadIcon.setImageResource(R.drawable.ic_check)
                val green = ContextCompat.getColor(ctx, R.color.green)
                b.tvDownloadLabel.setTextColor(green)
                b.ivDownloadIcon.setColorFilter(green)
                b.pbDownload.visibility = View.GONE
                b.btnDownload.isEnabled = true
            }
            PdfCardState.DOWNLOADING -> {
                b.tvDownloadLabel.text = if (progress >= 0) "$progress%" else "…"
                b.ivDownloadIcon.setImageResource(R.drawable.ic_download)
                val gold = ContextCompat.getColor(ctx, R.color.gold_brand)
                b.tvDownloadLabel.setTextColor(gold)
                b.ivDownloadIcon.setColorFilter(gold)
                b.pbDownload.visibility = View.VISIBLE
                b.pbDownload.isIndeterminate = progress < 0
                if (progress >= 0) b.pbDownload.progress = progress
                b.btnDownload.isEnabled = false
            }
            else -> {
                b.tvDownloadLabel.text = "تحميل"
                b.ivDownloadIcon.setImageResource(R.drawable.ic_download)
                val blue = ContextCompat.getColor(ctx, R.color.link_blue)
                b.tvDownloadLabel.setTextColor(blue)
                b.ivDownloadIcon.setColorFilter(blue)
                b.pbDownload.visibility = View.GONE
                b.btnDownload.isEnabled = true
            }
        }
    }

    companion object Diff : DiffUtil.ItemCallback<PdfCardItem>() {
        override fun areItemsTheSame(a: PdfCardItem, b: PdfCardItem) = a.id == b.id
        override fun areContentsTheSame(a: PdfCardItem, b: PdfCardItem) = a == b
    }
}
