package com.etudiantsdroitmaroc.app.ui.forum

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.ForumGroup
import com.etudiantsdroitmaroc.app.databinding.ItemGroupCardBinding

/**
 * كارط مجموعة فاللائحة. الزر كيتبدل حسب حالتي أنا فالمجموعة:
 *  - عضو: «دخول»
 *  - طالب: «طلب مرسل» (كيتمسح الطلب ملي كيتكليكى عليه)
 *  - ماشي عضو: «انضمام» (تلقائي) ولا «طلب انضمام» (بموافقة الأدمين)
 */
class GroupAdapter(
    private var groups: List<ForumGroup>,
    private val myUid: () -> String,
    private val onOpen: (ForumGroup) -> Unit,
    private val onJoin: (ForumGroup) -> Unit,
    private val onCancelRequest: (ForumGroup) -> Unit
) : RecyclerView.Adapter<GroupAdapter.VH>() {

    inner class VH(val binding: ItemGroupCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemGroupCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val group = groups[position]
        val ctx = holder.itemView.context
        val uid = myUid()
        val member = group.memberUids.contains(uid)
        val pending = !member && group.pendingUids.contains(uid)

        val name = group.name.trim()
        // كارطة بلا سمية كتبان خاوية: كنحطو سمية بديلة، وما كنخليوش الوصف ياخد بلاصة بلا نص
        holder.binding.tvGroupName.text =
            if (name.isEmpty()) ctx.getString(R.string.group_untitled) else name
        val description = group.description.trim()
        holder.binding.tvGroupDescription.text = description
        holder.binding.tvGroupDescription.visibility =
            if (description.isEmpty()) View.GONE else View.VISIBLE

        // سطر صغير: عدد الأعضاء + طريقة الانضمام، باش الطالب يعرف واش غادي يدخل دغيا ولا يتسنى
        val membersLabel = ctx.getString(R.string.group_members_short, group.memberUids.size)
        val modeLabel = ctx.getString(
            if (group.manualJoin) R.string.group_join_mode_manual_short
            else R.string.group_join_mode_auto_short
        )
        holder.binding.tvGroupMeta.text = "$membersLabel · $modeLabel"
        holder.binding.tvGroupMeta.visibility = View.VISIBLE

        if (group.iconUrl.isNotEmpty()) {
            Glide.with(holder.itemView).load(group.iconUrl).into(holder.binding.ivGroupIcon)
        } else {
            // بلا صورة: كنرجعو الأيقونة الافتراضية، باش ما تبقاش صورة مجموعة أخرى من إعادة الاستعمال
            Glide.with(holder.itemView).clear(holder.binding.ivGroupIcon)
            holder.binding.ivGroupIcon.setImageResource(R.drawable.ic_forum)
        }

        val button = holder.binding.btnJoinGroup
        when {
            member -> {
                button.setText(R.string.group_action_open)
                paintPrimary(button)
            }
            pending -> {
                button.setText(R.string.group_action_request_sent)
                paintSecondary(button)
            }
            group.manualJoin -> {
                button.setText(R.string.group_action_request_join)
                paintPrimary(button)
            }
            else -> {
                button.setText(R.string.group_action_join)
                paintPrimary(button)
            }
        }

        button.setOnClickListener {
            when {
                member -> onOpen(group)
                pending -> onCancelRequest(group)
                else -> onJoin(group)
            }
        }
        holder.binding.root.setOnClickListener {
            // الكارط كاملة: العضو كيدخل، وغير العضو كيطلب/ينضم — نفس زر الانضمام
            when {
                member -> onOpen(group)
                pending -> Unit
                else -> onJoin(group)
            }
        }
    }

    private fun paintPrimary(button: com.google.android.material.button.MaterialButton) {
        val ctx = button.context
        button.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(ctx, R.color.navy_dark)
        )
        button.setTextColor(ContextCompat.getColor(ctx, R.color.gold))
    }

    private fun paintSecondary(button: com.google.android.material.button.MaterialButton) {
        val ctx = button.context
        button.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(ctx, R.color.navy_soft_bg)
        )
        button.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
    }

    override fun getItemCount() = groups.size

    fun updateData(newGroups: List<ForumGroup>) {
        groups = newGroups
        notifyDataSetChanged()
    }
}
