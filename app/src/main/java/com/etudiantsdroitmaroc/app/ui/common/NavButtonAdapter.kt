package com.etudiantsdroitmaroc.app.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.databinding.ItemNavButtonBinding

data class NavItem(
    val id: String,
    val title: String,
    /** سطر صغير تحت الاسم: شحال من ملف فالمادة، ولا فارغ */
    val subtitle: String = "",
    /** لون حلقة الكارط (لون القسم)، وشارة داخلها: رقم الفصل ولا أول حرف من المادة */
    val ringColor: String = "#5B7FB9",
    val badge: String = ""
)

/** أزرار عمودية عريضة (بحال صفحة "حسابي")، والعنوان الطويل كيتحرك marquee */
class NavButtonAdapter(
    private val onClick: (NavItem) -> Unit
) : ListAdapter<NavItem, NavButtonAdapter.VH>(Diff) {

    class VH(val b: ItemNavButtonBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemNavButtonBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.b.tvNavTitle.text = item.title
        holder.b.tvNavBadge.text = item.badge.ifBlank { item.title.trim().take(1) }
        try {
            holder.b.cardRing.strokeColor = android.graphics.Color.parseColor(item.ringColor)
        } catch (_: IllegalArgumentException) {
            holder.b.cardRing.strokeColor = android.graphics.Color.parseColor("#5B7FB9")
        }
        val sub = item.subtitle.trim()
        holder.b.tvNavSub.text = sub
        holder.b.tvNavSub.visibility = if (sub.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
        holder.b.tvNavTitle.isSelected = true
        holder.b.root.setOnClickListener { onClick(item) }
    }

    companion object Diff : DiffUtil.ItemCallback<NavItem>() {
        override fun areItemsTheSame(a: NavItem, b: NavItem) = a.id == b.id
        override fun areContentsTheSame(a: NavItem, b: NavItem) = a == b
    }
}
