package com.etudiantsdroitmaroc.app.ui.friends

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.databinding.ItemPersonCardBinding
import com.google.android.material.button.MaterialButton

enum class PersonMode { SUGGESTION, FRIEND }

data class PersonItem(
    val profile: UserProfile,
    var status: String = "none", // "none" | "pending" | "friend" (خاص بـ SUGGESTION mode)
    var lastPost: String? = null  // null = مازال ما سولناش، "" = ماكاينش منشور
)

class PeopleAdapter(
    private var items: List<PersonItem>,
    private val mode: PersonMode,
    private val onClickProfile: (UserProfile) -> Unit,
    private val onPrimaryAction: (PersonItem) -> Unit,
    private val onMessage: (PersonItem) -> Unit = {},
    private val lastPostOf: (String) -> String? = { null },
    private val onNeedLastPost: (String) -> Unit = {}
) : RecyclerView.Adapter<PeopleAdapter.VH>() {

    inner class VH(val binding: ItemPersonCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPersonCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val profile = item.profile

        holder.binding.tvName.text = profile.name
        holder.binding.tvSubtitle.text = listOfNotNull(
            profile.university.takeIf { it.isNotEmpty() },
            profile.level.takeIf { it.isNotEmpty() }
        ).joinToString(" · ")

        if (profile.photoUrl.isNotEmpty()) {
            Glide.with(holder.itemView).load(profile.photoUrl).into(holder.binding.ivAvatar)
        }

        holder.binding.cardRoot.setOnClickListener { onClickProfile(profile) }

        val msg = holder.binding.btnMessage
        msg.setOnClickListener { onMessage(item) }

        val btn = holder.binding.btnPrimaryAction
        when (mode) {
            PersonMode.FRIEND -> {
                msg.visibility = View.VISIBLE
                btn.visibility = View.VISIBLE
                btn.text = "إزالة"
                btn.setIconResource(R.drawable.ic_close_x)
                btn.isEnabled = true
                tintButton(btn, soft = true)
                bindLastPost(holder, item, profile.uid)
            }
            PersonMode.SUGGESTION -> {
                msg.visibility = View.GONE
                holder.binding.rowLastPost.visibility = View.GONE
                btn.visibility = View.VISIBLE
                tintButton(btn, soft = false)
                when (item.status) {
                    "friend" -> { btn.text = "أصدقاء"; btn.setIconResource(R.drawable.ic_check); btn.isEnabled = false }
                    "pending" -> { btn.text = "طلب مرسل"; btn.setIconResource(R.drawable.ic_send); btn.isEnabled = false }
                    else -> { btn.text = "إضافة صديق"; btn.setIconResource(R.drawable.ic_person_add); btn.isEnabled = true }
                }
            }
        }
        btn.setOnClickListener { onPrimaryAction(item) }
    }

    /** آخر منشور: كنعرضو اللي فالكاش، وإلا كنطلبو من الشاشة مرة وحدة لكل شخص */
    private fun bindLastPost(holder: VH, item: PersonItem, uid: String) {
        val row = holder.binding.rowLastPost
        val text = item.lastPost ?: lastPostOf(uid)
        if (text == null) {
            row.visibility = View.GONE
            onNeedLastPost(uid)
            return
        }
        if (text.isBlank()) {
            row.visibility = View.GONE
        } else {
            row.visibility = View.VISIBLE
            holder.binding.tvLastPost.text = text
        }
    }

    private fun tintButton(btn: MaterialButton, soft: Boolean) {
        val ctx = btn.context
        val bg = if (soft) R.color.input_fill else R.color.navy_dark
        val fg = if (soft) R.color.navy else R.color.white
        btn.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, bg))
        btn.setTextColor(ContextCompat.getColor(ctx, fg))
        btn.iconTint = ColorStateList.valueOf(ContextCompat.getColor(ctx, fg))
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<PersonItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    /** ملي يوصل آخر منشور ديال شي حد: كنحدثو غير هو */
    fun setLastPost(uid: String, text: String?) {
        val idx = items.indexOfFirst { it.profile.uid == uid }
        if (idx < 0) return
        items[idx].lastPost = text.orEmpty()
        notifyItemChanged(idx)
    }
}
