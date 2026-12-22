package com.etudiantsdroitmaroc.app.ui.forum

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.GroupMessage
import com.etudiantsdroitmaroc.app.databinding.ItemGroupMessageBinding
import com.google.firebase.auth.FirebaseAuth

class GroupMessageAdapter(
    private var messages: List<GroupMessage>,
    private var isAdmin: Boolean,
    private val onLongPress: (android.view.View, GroupMessage, Boolean) -> Unit,
    private val onClickAvatar: (GroupMessage) -> Unit
) : RecyclerView.Adapter<GroupMessageAdapter.VH>() {

    private val myUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    private var readTimes: Map<String, Long> = emptyMap()
    private var memberCount = 0

    /** فالبحث: الضغطة على الرسالة كترجع للقائمة الكاملة وكتنقز ليها */
    var onRowClick: ((GroupMessage) -> Unit)? = null

    inner class VH(val binding: ItemGroupMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemGroupMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val message = messages[position]
        val isMine = message.senderUid == myUid

        holder.binding.tvSenderName.text = if (isMine) "أنت" else message.senderName
        holder.binding.tvSenderName.visibility = if (isMine) View.GONE else View.VISIBLE

        holder.binding.ivSenderAvatar.visibility = if (isMine) View.INVISIBLE else View.VISIBLE
        if (message.senderPhoto.isNotEmpty()) {
            Glide.with(holder.itemView).load(message.senderPhoto).into(holder.binding.ivSenderAvatar)
        } else {
            holder.binding.ivSenderAvatar.setImageResource(R.drawable.ic_profile)
        }
        holder.binding.ivSenderAvatar.setOnClickListener {
            if (!isMine) onClickAvatar(message)
        }

        holder.binding.rootContainer.gravity = if (isMine) Gravity.END else Gravity.START

        val bubble = holder.binding.tvMessageText.parent as View
        bubble.setBackgroundResource(if (isMine) R.drawable.bg_bubble_me else R.drawable.bg_bubble_other)

        // اقتباس الرد
        if (message.replyText.isNotEmpty()) {
            holder.binding.tvReplyQuote.visibility = View.VISIBLE
            holder.binding.tvReplyQuote.text = message.replyText
            holder.binding.tvReplyQuote.setTextColor(
                androidx.core.content.ContextCompat.getColor(holder.itemView.context, R.color.text_secondary)
            )
        } else {
            holder.binding.tvReplyQuote.visibility = View.GONE
        }

        if (message.type == "image" && message.imageUrl.isNotEmpty()) {
            holder.binding.ivMessageImage.visibility = View.VISIBLE
            holder.binding.tvMessageText.visibility = View.GONE
            Glide.with(holder.itemView).load(message.imageUrl).into(holder.binding.ivMessageImage)
        } else {
            holder.binding.ivMessageImage.visibility = View.GONE
            holder.binding.tvMessageText.visibility = View.VISIBLE
            com.etudiantsdroitmaroc.app.utils.LinkifyHelper.setText(holder.binding.tvMessageText, message.text)
        }

        // علامة القراية: ✓✓ ذهبية إلا قراها كل الأعضاء، ✓ رمادية إلا مازال
        if (isMine) {
            val others = (memberCount - 1).coerceAtLeast(0)
            val readCount = readTimes.count { (uid, at) -> uid != myUid && at >= message.sentAt }
            val all = others > 0 && readCount >= others
            holder.binding.ivStatus.visibility = View.VISIBLE
            holder.binding.ivStatus.setImageResource(
                if (all) R.drawable.ic_tick_double else R.drawable.ic_tick_single
            )
            holder.binding.ivStatus.setColorFilter(
                androidx.core.content.ContextCompat.getColor(
                    holder.itemView.context,
                    if (all) R.color.gold_brand else R.color.text_secondary
                )
            )
        } else {
            holder.binding.ivStatus.visibility = View.GONE
        }

        bubble.setOnClickListener(if (onRowClick != null) View.OnClickListener { onRowClick?.invoke(message) } else null)

        // الضغطة المطولة كتفتح القائمة (رد / حذف / إبلاغ) فالActivity
        bubble.setOnLongClickListener { v ->
            onLongPress(v, message, isMine)
            true
        }
    }

    override fun getItemCount() = messages.size

    /** أوقات القراية ديال كل عضو (من وثيقة المجموعة) + عدد الأعضاء */
    fun setReadTimes(times: Map<String, Long>, members: Int) {
        if (readTimes == times && memberCount == members) return
        readTimes = times
        memberCount = members
        notifyDataSetChanged()
    }

    /** الأدمين كيتحسب من المجموعة نفسها (منشئ ولا مرفّع)، ماشي من اللي مررنا فالشاشة */
    fun setAdmin(value: Boolean) {
        if (isAdmin != value) {
            isAdmin = value
            notifyDataSetChanged()
        }
    }

    fun updateData(newMessages: List<GroupMessage>) {
        messages = newMessages
        notifyDataSetChanged()
    }
}
