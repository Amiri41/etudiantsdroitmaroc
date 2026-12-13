package com.etudiantsdroitmaroc.app.ui.friends

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.model.FriendRequest
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.databinding.ItemFriendRequestBinding
import com.etudiantsdroitmaroc.app.databinding.ItemFriendsHeaderBinding
import com.etudiantsdroitmaroc.app.databinding.ItemPersonCardBinding

enum class PersonMode { SUGGESTION, FRIEND }

data class PersonItem(
    val profile: UserProfile,
    var status: String = "none",   // none | pending | friend
    var lastPost: String? = null,  // null = مازال ما سولناش، "" = ماكاينش
    var mutual: Int? = null,       // null = مازال ما حسبناش
    var online: Boolean? = null    // null = مازال ما قريناش presence
)

sealed class FriendsRow {
    data class Header(val title: String, val showLink: Boolean) : FriendsRow()
    data class Request(val request: FriendRequest, val subtitle: String) : FriendsRow()
    data class Person(val item: PersonItem) : FriendsRow()
}

/**
 * لائحة الأصدقاء فستيل فيسبوك: عنوان قسم + صفوف طلبات + صفوف ناس.
 * كل صف فيه صورة كبيرة فاليمين، الاسم والجامعة، سطر واحد (مشتركين ولا آخر منشور)، وزوج أزرار.
 */
class FriendsListAdapter(
    private val onOpenProfile: (UserProfile) -> Unit,
    private val onAccept: (FriendRequest) -> Unit,
    private val onDecline: (FriendRequest) -> Unit,
    private val onPrimaryAction: (PersonItem) -> Unit,
    private val onSecondaryAction: (PersonItem) -> Unit,
    private val onMessage: (PersonItem) -> Unit,
    private val onShowAllRequests: () -> Unit,
    private val lastPostOf: (String) -> String?,
    private val onNeedLastPost: (String) -> Unit,
    private val onNeedMutual: (String) -> Unit,
    private val onNeedPresence: (String) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var rows: List<FriendsRow> = emptyList()
    private var mode: PersonMode = PersonMode.SUGGESTION

    companion object {
        private const val T_HEADER = 0
        private const val T_REQUEST = 1
        private const val T_PERSON = 2
    }

    fun submit(newRows: List<FriendsRow>, newMode: PersonMode) {
        rows = newRows
        mode = newMode
        notifyDataSetChanged()
    }

    /** كنحدثو غير الصف ديال هاد الشخص ملي يوصل آخر منشور / عدد المشتركين / الحالة */
    fun updatePerson(uid: String) {
        val idx = rows.indexOfFirst { it is FriendsRow.Person && it.item.profile.uid == uid }
        if (idx >= 0) notifyItemChanged(idx)
    }

    override fun getItemViewType(position: Int): Int = when (rows[position]) {
        is FriendsRow.Header -> T_HEADER
        is FriendsRow.Request -> T_REQUEST
        is FriendsRow.Person -> T_PERSON
    }

    override fun getItemCount() = rows.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            T_HEADER -> HeaderVH(ItemFriendsHeaderBinding.inflate(inflater, parent, false))
            T_REQUEST -> RequestVH(ItemFriendRequestBinding.inflate(inflater, parent, false))
            else -> PersonVH(ItemPersonCardBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is FriendsRow.Header -> bindHeader(holder as HeaderVH, row)
            is FriendsRow.Request -> bindRequest(holder as RequestVH, row)
            is FriendsRow.Person -> bindPerson(holder as PersonVH, row.item)
        }
    }

    inner class HeaderVH(val binding: ItemFriendsHeaderBinding) : RecyclerView.ViewHolder(binding.root)
    inner class RequestVH(val binding: ItemFriendRequestBinding) : RecyclerView.ViewHolder(binding.root)
    inner class PersonVH(val binding: ItemPersonCardBinding) : RecyclerView.ViewHolder(binding.root)

    private fun bindHeader(holder: HeaderVH, row: FriendsRow.Header) {
        holder.binding.tvSectionTitle.text = row.title
        holder.binding.tvSectionLink.visibility = if (row.showLink) View.VISIBLE else View.GONE
        holder.binding.tvSectionLink.setOnClickListener { onShowAllRequests() }
    }

    private fun bindRequest(holder: RequestVH, row: FriendsRow.Request) {
        val req = row.request
        holder.binding.tvName.text = req.fromName
        holder.binding.tvSubtitle.text = row.subtitle
        holder.binding.tvSubtitle.visibility = if (row.subtitle.isEmpty()) View.GONE else View.VISIBLE
        if (req.fromPhoto.isNotEmpty()) {
            Glide.with(holder.itemView).load(req.fromPhoto).into(holder.binding.ivAvatar)
        }
        holder.binding.btnAccept.setOnClickListener { onAccept(req) }
        holder.binding.btnDecline.setOnClickListener { onDecline(req) }
    }

    private fun bindPerson(holder: PersonVH, item: PersonItem) {
        val b = holder.binding
        val profile = item.profile

        b.tvName.text = profile.name
        val sub = listOfNotNull(
            profile.university.takeIf { it.isNotEmpty() },
            profile.level.takeIf { it.isNotEmpty() }
        ).joinToString(" · ")
        b.tvSubtitle.text = sub
        b.tvSubtitle.visibility = if (sub.isEmpty()) View.GONE else View.VISIBLE

        if (profile.photoUrl.isNotEmpty()) {
            Glide.with(holder.itemView).load(profile.photoUrl).into(b.ivAvatar)
        }
        b.cardRoot.setOnClickListener { onOpenProfile(profile) }

        // السطر اللي تحت الاسم: الأصدقاء المشتركين فالاقتراحات، وآخر منشور عند الأصدقاء
        if (mode == PersonMode.FRIEND) {
            b.tvMutual.visibility = View.GONE
            val text = item.lastPost ?: lastPostOf(profile.uid)
            if (text == null) {
                b.tvLastPost.visibility = View.GONE
                onNeedLastPost(profile.uid)
            } else if (text.isBlank()) {
                b.tvLastPost.visibility = View.GONE
            } else {
                b.tvLastPost.visibility = View.VISIBLE
                b.tvLastPost.text = text
            }
            // نقطة خضراء: متصل دابا
            val online = item.online
            if (online == null) {
                b.onlineDot.visibility = View.GONE
                onNeedPresence(profile.uid)
            } else {
                b.onlineDot.visibility = if (online) View.VISIBLE else View.GONE
            }
        } else {
            b.tvLastPost.visibility = View.GONE
            b.onlineDot.visibility = View.GONE
            val mutual = item.mutual
            if (mutual == null) {
                b.tvMutual.visibility = View.GONE
                onNeedMutual(profile.uid)
            } else if (mutual <= 0) {
                b.tvMutual.visibility = View.GONE
            } else {
                b.tvMutual.visibility = View.VISIBLE
                b.tvMutual.text = mutualText(mutual)
            }
        }

        val primary = b.btnPrimaryAction
        val secondary = b.btnSecondaryAction
        when (mode) {
            PersonMode.FRIEND -> {
                primary.text = "رسالة"
                primary.isEnabled = true
                primary.setOnClickListener { onMessage(item) }
                secondary.visibility = View.VISIBLE
                secondary.text = "إزالة"
                secondary.setOnClickListener { onSecondaryAction(item) }
            }
            PersonMode.SUGGESTION -> {
                secondary.visibility = View.GONE
                when (item.status) {
                    "friend" -> { primary.text = "أصدقاء"; primary.isEnabled = false }
                    "pending" -> { primary.text = "طلب مرسل"; primary.isEnabled = false }
                    else -> { primary.text = "إضافة صديق"; primary.isEnabled = true }
                }
                primary.setOnClickListener { onPrimaryAction(item) }
            }
        }
    }

    private fun mutualText(count: Int): String = when {
        count == 1 -> "صديق واحد مشترك"
        count == 2 -> "صديقان مشتركان"
        count in 3..10 -> "$count أصدقاء مشتركين"
        else -> "$count صديقًا مشتركًا"
    }
}
