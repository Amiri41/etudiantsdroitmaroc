package com.etudiantsdroitmaroc.app.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.ItemPdfCardBinding

/** كارط ملف فشبكة جوج فالصف: الاسم، الحجم وحالة التحميل */
data class PdfCardItem(
    val id: String,
    val title: String,
    val meta: String = "",
    val downloaded: Boolean = false
)

/**
 * شبكة الملفات: كارط كحلي بحال أسطر الرئيسية، وزر التحميل الذهبي هو الفعل الوحيد فالكارط.
 * النقر على الكارط كيفتح الملف، والنقر على الزر كيحمل (ولا كيفتح إلا كان محمل).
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
        b.btnDownload.setImageResource(if (item.downloaded) R.drawable.ic_check else R.drawable.ic_download)
        b.btnDownload.contentDescription = if (item.downloaded) "محمل" else "تحميل"
        b.root.setOnClickListener { onClick(item) }
        b.btnDownload.setOnClickListener { onDownload(item) }
    }

    companion object Diff : DiffUtil.ItemCallback<PdfCardItem>() {
        override fun areItemsTheSame(a: PdfCardItem, b: PdfCardItem) = a.id == b.id
        override fun areContentsTheSame(a: PdfCardItem, b: PdfCardItem) = a == b
    }
}
