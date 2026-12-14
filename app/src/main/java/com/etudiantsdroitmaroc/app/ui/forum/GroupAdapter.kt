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
        // الاسم: إلا كان ناقص كنحطو نص واضح، باش ما تبقاش كارط خاوية فيها غير شي حرف
        val name = group.name.trim()
        holder.binding.tvGroupName.text = if (name.isEmpty()) "مجموعة بلا اسم" else name
        holder.binding.tvGroupDescription.text = group.description.trim()

        // الأيقونة: الافتراضية أولا، ومن بعد الصورة إلا كانت (باش ما تبقاش دائرة خاوية)
        holder.binding.ivGroupIcon.setImageResource(R.drawable.ic_forum)
        if (group.iconUrl.isNotBlank()) {
            Glide.with(holder.itemView)
                .load(group.iconUrl)
                .error(R.drawable.ic_forum)
                .into(holder.binding.ivGroupIcon)
        }

        // آخر رسالة + عداد غير مقروء (غير للأعضاء)
        val member = isMember(group)
        val myUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        val unread = if (member) (group.unreadCounts[myUid] ?: 0L) else 0L
        holder.binding.tvGroupLast.visibility =
            if (member && group.lastMessage.isNotBlank()) View.VISIBLE else View.GONE
        holder.binding.tvGroupLast.text = group.lastMessage
        holder.binding.tvGroupUnread.visibility = if (unread > 0L) View.VISIBLE else View.GONE
        holder.binding.tvGroupUnread.text = if (unread > 99L) "99+" else unread.toString()
        holder.binding.tvGroupDescription.visibility =
            if (member && group.lastMessage.isNotBlank()) View.GONE else View.VISIBLE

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
