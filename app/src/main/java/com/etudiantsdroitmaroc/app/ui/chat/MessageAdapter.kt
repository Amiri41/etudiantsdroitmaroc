package com.etudiantsdroitmaroc.app.ui.chat

import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.ChatMessage
import com.etudiantsdroitmaroc.app.databinding.ItemMessageBinding
import com.etudiantsdroitmaroc.app.utils.ImageLoader
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * رسائل بستيل واتساب: فقاعة بذيل صغير، الوقت وعلامات ✓ داخل الفقاعة، وفواصل تواريخ.
 * - ✓ رمادية = تبعتات، ✓✓ رمادية = وصلات لتطبيق المستقبل، ✓✓ زرقاء = تقراات.
 */
class MessageAdapter(
    private var messages: List<ChatMessage>,
    private val onReportClick: (ChatMessage) -> Unit = {},
    private val onInfoClick: (ChatMessage) -> Unit = {},
    private val onLongPress: ((View, ChatMessage, Boolean) -> Unit)? = null,
    private val onImageClick: ((ChatMessage) -> Unit)? = null
) : RecyclerView.Adapter<MessageAdapter.VH>() {

    private val myUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    /** فالبحث: الضغطة على الرسالة كترجع للقائمة الكاملة وكتنقز ليها */
    var onRowClick: ((ChatMessage) -> Unit)? = null
    /** أول رسالة ما قراتش منين تحلات المحادثة: فوقها كيبان فاصل "رسائل جديدة" */
    var firstUnreadId: String? = null
    /** الضغط على العلامة الحمرا (ما صيفطاتش) كيعاود يرسل الرسالة */
    var onRetry: ((ChatMessage) -> Unit)? = null
    /** إشعارات القراءة مطفية: ما كتبانش نجمة القراية، كتبان غير اللي وصلات */
    var showReadState: Boolean = true
    private var darkBackground = false
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.US)
    private val dateFormat = SimpleDateFormat("d MMMM yyyy", Locale("ar"))

    inner class VH(val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * خلفية المحادثة ما كتبدلش ألوان الفقاعات: الفقاعة والنص كيتبعو الوضع الليلي بوحدو
     * (bubble_me/bubble_other فـ values-night). قبل كانت الخلفية الداكنة كتخلي النص أبيض
     * والفقاعة كتبقى فاتحة، فالرسالة كانت كتبان خاوية.
     */
    fun setDarkBackground(dark: Boolean) {
        if (darkBackground != dark) {
            darkBackground = dark
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val b = holder.binding
        val message = messages[position]
        val isMine = message.senderUid == myUid
        // الوضع الليلي كيتبع النظام. هو اللي كيبدل لوحة الفقاعات (bubble_me/bubble_other
        // فـ values-night)، والنص كيتبع نفس اللوحة: أبيض فوق فقاعة داكنة، غامق فوق فقاعة فاتحة.
        val night = (b.root.context.resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val darkBubbles = night
        val rtl = b.root.layoutDirection == View.LAYOUT_DIRECTION_RTL

        b.rootContainer.gravity = if (isMine) Gravity.END else Gravity.START

        // فاصل التاريخ
        val showDate = position == 0 || !sameDay(messages[position - 1].sentAt, message.sentAt)
        b.tvDateSeparator.visibility = if (showDate) View.VISIBLE else View.GONE
        if (showDate) b.tvDateSeparator.text = dayLabel(message.sentAt)

        // فاصل "رسائل جديدة" فوق أول رسالة ما قراتش
        b.tvNewDivider.visibility =
            if (!firstUnreadId.isNullOrEmpty() && message.id == firstUnreadId) View.VISIBLE else View.GONE

        // الفقاعة
        val bubbleColor = androidx.core.content.ContextCompat.getColor(
            b.root.context,
            if (isMine) com.etudiantsdroitmaroc.app.R.color.bubble_me
            else com.etudiantsdroitmaroc.app.R.color.bubble_other
        )
        val textColor = if (darkBubbles) Color.WHITE
        else androidx.core.content.ContextCompat.getColor(
            b.root.context,
            if (isMine) com.etudiantsdroitmaroc.app.R.color.navy_dark
            else com.etudiantsdroitmaroc.app.R.color.text_primary
        )
        val metaColor = if (darkBubbles) 0xFFC9D6EA.toInt() else 0xFF6B7C93.toInt()
        b.bubble.background = bubbleBackground(bubbleColor, isMine, rtl, b.root.resources.displayMetrics.density)

        if (message.type == "image" && message.imageUrl.isNotEmpty()) {
            b.tvMessageText.visibility = View.GONE
            b.ivMessageImage.visibility = View.VISIBLE
            // الصورة بنسبتها الحقيقية (بحد أقصى) والضغط عليها كيفتحها بالزوم
            com.bumptech.glide.Glide.with(b.ivMessageImage.context)
                .load(message.imageUrl)
                .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)
                .into(b.ivMessageImage)
            b.ivMessageImage.setOnClickListener {
                if (onRowClick != null) onRowClick?.invoke(message) else onImageClick?.invoke(message)
            }
        } else {
            b.ivMessageImage.visibility = View.GONE
            b.tvMessageText.visibility = View.VISIBLE
            b.tvMessageText.setTextColor(textColor)
            // الروابط كتبان وتتفتح بالضغط: اللون كيتحدد بعد لون النص باش ما يضيعش
            com.etudiantsdroitmaroc.app.utils.LinkifyHelper.setText(
                b.tvMessageText,
                message.text,
                if (darkBubbles) 0xFF9CC8FF.toInt() else 0xFF1F63D6.toInt()
            )
        }

        // رسالة محوّلة
        b.tvForwarded.visibility = if (message.forwarded) View.VISIBLE else View.GONE
        b.tvForwarded.setTextColor(metaColor)

        // اقتباس الرد
        if (message.replyText.isNotEmpty()) {
            b.tvReplyQuote.visibility = View.VISIBLE
            b.tvReplyQuote.text = message.replyText
            b.tvReplyQuote.setTextColor(textColor)
        } else {
            b.tvReplyQuote.visibility = View.GONE
        }

        // الوقت + حالة الرسالة
        b.tvTime.text = timeFormat.format(Date(message.sentAt))
        b.tvTime.setTextColor(metaColor)
        if (isMine) {
            b.ivStatus.visibility = View.VISIBLE
            // النجوم ديال الحالة: واحدة رمادية (صيفطات)، جوج رماديين (وصلات)،
            // جوج نجمة وحدة خضرا ووحدة حمرا (تقرات).
            // ملي ما تصيفطش: ما كايناش نجمة، كاين غير علامة حمرا (والضغط عليها كيعاود يرسل).
            b.ivStatus.clearColorFilter()
            val read = message.seen && showReadState
            b.ivStatus.setImageResource(
                when {
                    message.failed -> R.drawable.ic_send_failed
                    message.pending -> R.drawable.ic_star_sent
                    read -> R.drawable.ic_star_read
                    message.deliveredAt > 0L -> R.drawable.ic_star_delivered
                    else -> R.drawable.ic_star_sent
                }
            )
            b.ivStatus.alpha = if (message.pending && !message.failed) 0.55f else 1f
            b.ivStatus.contentDescription = when {
                message.failed -> "ما صيفطاتش، عاود جرب"
                message.pending -> "كتصيفط"
                read -> "تقرات"
                message.deliveredAt > 0L -> "وصلات"
                else -> "صيفطات"
            }
            b.ivStatus.setOnClickListener(
                if (message.failed) View.OnClickListener { onRetry?.invoke(message) } else null
            )
        } else {
            b.ivStatus.visibility = View.GONE
        }

        // الضغطة العادية ما كتديرش شي حاجة، غير فالبحث كتنقز للرسالة
        b.bubble.setOnClickListener(if (onRowClick != null) View.OnClickListener { onRowClick?.invoke(message) } else null)

        // ضغطة مطولة: رسائل الآخرين ← إبلاغ، رسائلي ← معلومات الرسالة
        b.bubble.setOnLongClickListener {
            if (onLongPress != null) { onLongPress.invoke(it, message, isMine); return@setOnLongClickListener true }
            if (isMine) onInfoClick(message) else onReportClick(message)
            true
        }
    }

    private fun bubbleBackground(color: Int, isMine: Boolean, rtl: Boolean, density: Float): GradientDrawable {
        val r = 16 * density
        val tail = 4 * density
        // الذيل كيكون فالركن العلوي من جهة المرسل: رسائلي فالنهاية (END)، رسائل الآخرين فالبداية (START)
        val tailOnRight = (isMine && !rtl) || (!isMine && rtl)
        val radii = if (tailOnRight) floatArrayOf(r, r, tail, tail, r, r, r, r)
        else floatArrayOf(tail, tail, r, r, r, r, r, r)
        return GradientDrawable().apply {
            setColor(color)
            cornerRadii = radii
        }
    }

    private fun sameDay(a: Long, b: Long): Boolean {
        val ca = Calendar.getInstance().apply { timeInMillis = a }
        val cb = Calendar.getInstance().apply { timeInMillis = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
            ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }

    private fun dayLabel(ts: Long): String {
        val now = System.currentTimeMillis()
        return when {
            sameDay(ts, now) -> "اليوم"
            sameDay(ts, now - 24L * 3600 * 1000) -> "أمس"
            else -> dateFormat.format(Date(ts))
        }
    }

    override fun getItemCount() = messages.size

    /** الرسالة اللي فهاد الموضع (للسحب وللبحث) */
    fun itemAt(position: Int): ChatMessage? = messages.getOrNull(position)

    /**
     * كنستعملو DiffUtil بدل notifyDataSetChanged() باش ملي توصل رسالة جديدة
     * (بحال فالشات المباشر) ما نعاودوش نبنيو كل اللائحة من الصفر - غير
     * العنصر الجديد كيتزاد، وهادشي كيقلل التهنيق بزاف فالمحادثات الطويلة.
     */
    fun updateData(newMessages: List<ChatMessage>) {
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = messages.size
            override fun getNewListSize() = newMessages.size
            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return messages[oldItemPosition].id == newMessages[newItemPosition].id
            }
            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return messages[oldItemPosition] == newMessages[newItemPosition]
            }
        }
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        messages = newMessages
        diffResult.dispatchUpdatesTo(this)
    }
}
