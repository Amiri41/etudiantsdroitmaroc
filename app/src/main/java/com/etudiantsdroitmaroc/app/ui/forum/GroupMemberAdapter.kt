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
    /** النقر على العضو كيحل شيت الأفعال (بروفيل، أدمن، إزالة، حظر) */
    private val onMemberClick: (UserProfile) -> Unit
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
        holder.binding.root.setOnClickListener { onMemberClick(member) }
        holder.binding.btnMemberMore.setOnClickListener { onMemberClick(member) }
    }

    override fun getItemCount() = members.size

    fun updateData(newMembers: List<UserProfile>) {
        members = newMembers
        notifyDataSetChanged()
    }
}
