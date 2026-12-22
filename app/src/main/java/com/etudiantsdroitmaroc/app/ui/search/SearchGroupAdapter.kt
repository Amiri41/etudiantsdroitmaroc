package com.etudiantsdroitmaroc.app.ui.search

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.data.model.ForumGroup
import com.etudiantsdroitmaroc.app.databinding.ItemSearchGroupBinding

/** صف مجموعة فالنتائج: مربع بأيقونة المجموعة، الاسم، الوصف، وسهم كيشير لليسار. */
class SearchGroupAdapter(
    private var groups: List<ForumGroup> = emptyList(),
    private val onOpen: (ForumGroup) -> Unit
) : RecyclerView.Adapter<SearchGroupAdapter.VH>() {

    inner class VH(val b: ItemSearchGroupBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemSearchGroupBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val g = groups[position]
        holder.b.tvName.text = g.name
        val d = g.description.trim()
        holder.b.tvDesc.text = if (d.isEmpty()) "مجموعة" else d
        holder.b.tvDesc.visibility = View.VISIBLE
        holder.itemView.setOnClickListener { onOpen(g) }
    }

    override fun getItemCount() = groups.size

    fun submit(list: List<ForumGroup>) {
        groups = list
        notifyDataSetChanged()
    }
}
