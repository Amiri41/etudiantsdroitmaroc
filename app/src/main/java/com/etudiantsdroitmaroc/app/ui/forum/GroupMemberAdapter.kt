package com.etudiantsdroitmaroc.app.ui.forum

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.databinding.ItemGroupMemberBinding

class GroupMemberAdapter(
    private var members: List<UserProfile>,
    private val onRemove: (UserProfile) -> Unit,
    private val onLongPress: ((UserProfile) -> Unit)? = null
) : RecyclerView.Adapter<GroupMemberAdapter.VH>() {

    /** معرّفات الأدمينات: باش الشارة تبان حداهم */
    private var adminUids: Set<String> = emptySet()

    fun setAdmins(uids: Set<String>) {
        adminUids = uids
        notifyDataSetChanged()
    }

    inner class VH(val binding: ItemGroupMemberBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemGroupMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val member = members[position]
        holder.binding.tvMemberName.text = member.name
        holder.binding.tvMemberAdminTag.visibility =
            if (adminUids.contains(member.uid)) View.VISIBLE else View.GONE
        if (member.photoUrl.isNotEmpty()) {
            Glide.with(holder.itemView).load(member.photoUrl).into(holder.binding.ivMemberAvatar)
        }
        // الخط الرقيق بين الأعضاء، وما كاينش واحد تحت آخر عضو
        holder.binding.vDivider.visibility =
            if (position == itemCount - 1) android.view.View.GONE else android.view.View.VISIBLE
        holder.binding.btnRemoveMember.setOnClickListener { onRemove(member) }
        holder.binding.root.setOnLongClickListener {
            onLongPress?.invoke(member)
            onLongPress != null
        }
    }

    override fun getItemCount() = members.size

    fun updateData(newMembers: List<UserProfile>) {
        members = newMembers
        notifyDataSetChanged()
    }
}
