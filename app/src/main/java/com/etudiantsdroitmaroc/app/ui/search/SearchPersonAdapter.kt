package com.etudiantsdroitmaroc.app.ui.search

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.data.remote.SearchRepository
import com.etudiantsdroitmaroc.app.databinding.ItemSearchPersonBinding

/**
 * صف شخص فالنتائج: أفاتار بحلقة ذهبية، الاسم، الجامعة والمستوى،
 * وزر كيعكس العلاقة الحقيقية: إضافة صديق / إلغاء الطلب / أصدقاء (مقفل).
 */
class SearchPersonAdapter(
    private var people: List<UserProfile> = emptyList(),
    private val onOpen: (UserProfile) -> Unit,
    private val onAdd: (UserProfile) -> Unit,
    private val onCancel: (UserProfile) -> Unit
) : RecyclerView.Adapter<SearchPersonAdapter.VH>() {

    private var rels: Map<String, SearchRepository.Rel> = emptyMap()

    inner class VH(val b: ItemSearchPersonBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemSearchPersonBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = people[position]
        val b = holder.b
        b.tvName.text = p.name
        val sub = listOfNotNull(
            p.university.takeIf { it.isNotEmpty() },
            p.level.takeIf { it.isNotEmpty() }
        ).joinToString(" · ")
        b.tvSub.text = sub
        b.tvSub.visibility = if (sub.isEmpty()) View.GONE else View.VISIBLE

        if (p.photoUrl.isNotEmpty()) {
            Glide.with(holder.itemView).load(p.photoUrl).into(b.ivAvatar)
        } else {
            b.ivAvatar.setImageResource(R.drawable.ic_profile)
        }

        when (rels[p.uid] ?: SearchRepository.Rel.NONE) {
            SearchRepository.Rel.FRIEND -> {
                b.btnAction.text = "أصدقاء"
                b.btnAction.isEnabled = false
                b.btnAction.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#E4EAF3")
                )
                b.btnAction.setTextColor(android.graphics.Color.parseColor("#5D6B82"))
            }
            SearchRepository.Rel.PENDING -> {
                b.btnAction.text = "إلغاء الطلب"
                b.btnAction.isEnabled = true
                b.btnAction.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#F3F6FB")
                )
                b.btnAction.setTextColor(android.graphics.Color.parseColor("#41536B"))
            }
            else -> {
                b.btnAction.text = "إضافة صديق"
                b.btnAction.isEnabled = true
                b.btnAction.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#1F63D6")
                )
                b.btnAction.setTextColor(android.graphics.Color.WHITE)
            }
        }

        b.btnAction.setOnClickListener {
            when (rels[p.uid] ?: SearchRepository.Rel.NONE) {
                SearchRepository.Rel.NONE -> onAdd(p)
                SearchRepository.Rel.PENDING -> onCancel(p)
                else -> Unit
            }
        }
        holder.itemView.setOnClickListener { onOpen(p) }
    }

    override fun getItemCount() = people.size

    fun submit(list: List<UserProfile>) {
        people = list
        notifyDataSetChanged()
    }

    fun submitRelationships(map: Map<String, SearchRepository.Rel>) {
        rels = map
        notifyDataSetChanged()
    }
}
