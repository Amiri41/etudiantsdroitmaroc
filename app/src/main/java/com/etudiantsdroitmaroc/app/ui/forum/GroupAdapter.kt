package com.etudiantsdroitmaroc.app.ui.forum

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.ForumGroup
import com.etudiantsdroitmaroc.app.databinding.ItemGroupCardBinding

class GroupAdapter(
    private var groups: List<ForumGroup>,
    private val isMember: (ForumGroup) -> Boolean,
    private val onOpen: (ForumGroup) -> Unit,
    private val onJoin: (ForumGroup) -> Unit
) : RecyclerView.Adapter<GroupAdapter.VH>() {

    inner class VH(val binding: ItemGroupCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemGroupCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val group = groups[position]
        val name = group.name.trim()
        // كارطة بلا سمية كتبان خاوية: كنحطو سمية بديلة، وما كنخليوش الوصف ياخد بلاصة بلا نص
        holder.binding.tvGroupName.text =
            if (name.isEmpty()) holder.itemView.context.getString(R.string.group_untitled) else name
        val description = group.description.trim()
        holder.binding.tvGroupDescription.text = description
        holder.binding.tvGroupDescription.visibility =
            if (description.isEmpty()) View.GONE else View.VISIBLE

        if (group.iconUrl.isNotEmpty()) {
            Glide.with(holder.itemView).load(group.iconUrl).into(holder.binding.ivGroupIcon)
        } else {
            // بلا صورة: كنرجعو الأيقونة الافتراضية، باش ما تبقاش صورة مجموعة أخرى من إعادة الاستعمال
            Glide.with(holder.itemView).clear(holder.binding.ivGroupIcon)
            holder.binding.ivGroupIcon.setImageResource(R.drawable.ic_forum)
        }

        val member = isMember(group)
        holder.binding.btnJoinGroup.text = if (member) "دخول" else "انضمام"

        holder.binding.btnJoinGroup.setOnClickListener {
            if (member) onOpen(group) else onJoin(group)
        }
        holder.binding.root.setOnClickListener {
            if (member) onOpen(group)
        }
    }

    override fun getItemCount() = groups.size

    fun updateData(newGroups: List<ForumGroup>) {
        groups = newGroups
        notifyDataSetChanged()
    }
}
