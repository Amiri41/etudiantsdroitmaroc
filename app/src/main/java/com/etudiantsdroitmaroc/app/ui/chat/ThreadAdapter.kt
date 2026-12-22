package com.etudiantsdroitmaroc.app.ui.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.ChatThread
import com.etudiantsdroitmaroc.app.databinding.ItemChatThreadBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ThreadAdapter(
    private var threads: List<ChatThread>,
    private val onClick: (ChatThread) -> Unit,
    private val onAvatarClick: (String) -> Unit = {}
) : RecyclerView.Adapter<ThreadAdapter.VH>() {

    private val myUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    private data class UserCache(val photoUrl: String, val isOnline: Boolean)
    private val userCache = HashMap<String, UserCache>()

    inner class VH(val binding: ItemChatThreadBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemChatThreadBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val thread = threads[position]
        val otherUid = thread.participantUids.firstOrNull { it != myUid } ?: ""
        val otherName = thread.participantNames[otherUid] ?: "طالب"

        holder.binding.tvName.text = otherName
        // "أنت:" ملي تكون آخر رسالة هي اللي كتبنا
        val mine = thread.lastSenderUid.isNotEmpty() && thread.lastSenderUid == myUid
        holder.binding.tvLastMessage.text =
            if (mine) "أنت: ${thread.lastMessage}" else thread.lastMessage
        holder.binding.tvTime.text = formatRelativeTime(thread.lastMessageAt)
        // صورة صغيرة فالمعاينة إلا كانت المحادثة جماعية
        holder.binding.ivGroupAvatar.visibility =
            if (thread.participantUids.size > 2) View.VISIBLE else View.GONE
        // الصورة كتحل البروفايل، وباقي الصف كيحل المحادثة
        holder.binding.ivAvatar.setOnClickListener {
            if (otherUid.isNotEmpty()) onAvatarClick(otherUid)
        }
        holder.binding.root.setOnClickListener { onClick(thread) }

        val unread = thread.unreadCounts[myUid] ?: 0L
        if (unread > 0) {
            holder.binding.tvUnreadBadge.visibility = View.VISIBLE
            holder.binding.tvUnreadBadge.text = if (unread > 99) "99+" else unread.toString()
            holder.binding.tvName.setTypeface(null, android.graphics.Typeface.BOLD)
            holder.binding.tvLastMessage.setTypeface(null, android.graphics.Typeface.BOLD)
        } else {
            holder.binding.tvLastMessage.setTypeface(null, android.graphics.Typeface.NORMAL)
            holder.binding.tvName.setTypeface(null, android.graphics.Typeface.NORMAL)
            holder.binding.tvUnreadBadge.visibility = View.GONE
        }

        holder.binding.ivAvatar.setImageResource(R.drawable.ic_profile)
        holder.binding.onlineDot.visibility = View.GONE

        val cached = userCache[otherUid]
        if (cached != null) {
            applyUserInfo(holder, cached)
        } else if (otherUid.isNotEmpty()) {
            val ref = Firebase.firestore.collection("users").document(otherUid)
            val onDoc = { doc: com.google.firebase.firestore.DocumentSnapshot ->
                if (doc.exists()) {
                    val info = UserCache(
                        photoUrl = doc.getString("photoUrl") ?: "",
                        isOnline = userCache[otherUid]?.isOnline ?: false
                    )
                    userCache[otherUid] = info
                    if (holder.bindingAdapterPosition == position) {
                        applyUserInfo(holder, info)
                    }
                }
            }
            // الكاش أولا (فوري)، ومن بعد السيرفر (تحديث)
            ref.get(com.google.firebase.firestore.Source.CACHE).addOnSuccessListener { onDoc(it) }
            ref.get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener { onDoc(it) }
            // حالة الاتصال: كتبان غير للأصدقاء (القواعد كترفض غيرهم، وكنتجاهلو الفشل)
            Firebase.firestore.collection("presence").document(otherUid).get()
                .addOnSuccessListener { d ->
                    if (!d.exists()) return@addOnSuccessListener
                    val online = d.getBoolean("isOnline") == true &&
                        System.currentTimeMillis() - (d.getLong("lastSeen") ?: 0L) < 2 * 60 * 1000L
                    val updated = (userCache[otherUid] ?: UserCache("", false)).copy(isOnline = online)
                    userCache[otherUid] = updated
                    if (holder.bindingAdapterPosition == position) applyUserInfo(holder, updated)
                }
        }
    }

    private fun applyUserInfo(holder: VH, info: UserCache) {
        if (info.photoUrl.isNotEmpty()) {
            com.etudiantsdroitmaroc.app.utils.ImageLoader.load(holder.binding.ivAvatar, info.photoUrl)
            if (holder.binding.ivGroupAvatar.visibility == View.VISIBLE) {
                com.etudiantsdroitmaroc.app.utils.ImageLoader.load(holder.binding.ivGroupAvatar, info.photoUrl)
            }
        }
        holder.binding.onlineDot.visibility = if (info.isOnline) View.VISIBLE else View.GONE
    }

    private fun formatRelativeTime(timestamp: Long): String {
        if (timestamp <= 0) return ""
        val now = Calendar.getInstance()
        val then = Calendar.getInstance().apply { timeInMillis = timestamp }
        val diffMinutes = (now.timeInMillis - timestamp) / 60000

        val hm = SimpleDateFormat("HH:mm", Locale.US)
        val sameDay = now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR) &&
            now.get(Calendar.YEAR) == then.get(Calendar.YEAR)
        // بستيل واتساب: الساعة اليوم، "أمس"، ومن بعد التاريخ
        return when {
            sameDay -> hm.format(then.time)
            diffMinutes < 60 * 24 * 2 -> "أمس"
            else -> SimpleDateFormat("dd/MM/yy", Locale.US).format(then.time)
        }
    }

    override fun getItemCount() = threads.size

    fun updateData(newThreads: List<ChatThread>) {
        threads = newThreads
        notifyDataSetChanged()
    }
}
