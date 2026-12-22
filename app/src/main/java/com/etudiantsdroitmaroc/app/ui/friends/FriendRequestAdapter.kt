package com.etudiantsdroitmaroc.app.ui.friends

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.model.FriendRequest
import com.etudiantsdroitmaroc.app.databinding.ItemFriendRequestBinding
import com.etudiantsdroitmaroc.app.utils.TimeAgo

/**
 * صف طلب صداقة: أفاتار بحلقة ذهبية، الاسم، سطر الأصدقاء المشتركين، الوقت،
 * وتأكيد (أزرق) + حذف (هادي) فالطول.
 */
class FriendRequestAdapter(
    private var requests: List<FriendRequest>,
    private val onAccept: (FriendRequest) -> Unit,
    private val onDecline: (FriendRequest) -> Unit,
    private val onAvatarClick: (String) -> Unit = {}
) : RecyclerView.Adapter<FriendRequestAdapter.VH>() {

    private var mutuals: Map<String, Int> = emptyMap()

    inner class VH(val binding: ItemFriendRequestBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemFriendRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val req = requests[position]
        val b = holder.binding
        b.tvName.text = req.fromName

        val m = mutuals[req.fromUid] ?: 0
        val line = TimeAgo.mutual(m)
        b.tvMutual.text = line
        b.tvMutual.visibility = if (line.isEmpty()) View.GONE else View.VISIBLE

        val when_ = TimeAgo.label(req.timestamp)
        b.tvTime.text = when_
        b.tvTime.visibility = if (when_.isEmpty()) View.GONE else View.VISIBLE

        if (req.fromPhoto.isNotEmpty()) {
            Glide.with(holder.itemView).load(req.fromPhoto).into(b.ivAvatar)
        } else {
            b.ivAvatar.setImageResource(com.etudiantsdroitmaroc.app.R.drawable.ic_profile)
        }

        b.ivAvatar.setOnClickListener { if (req.fromUid.isNotEmpty()) onAvatarClick(req.fromUid) }
        b.tvName.setOnClickListener { if (req.fromUid.isNotEmpty()) onAvatarClick(req.fromUid) }

        b.btnAccept.setOnClickListener { onAccept(req) }
        b.btnDecline.setOnClickListener { onDecline(req) }
    }

    override fun getItemCount() = requests.size

    fun updateData(newRequests: List<FriendRequest>) {
        requests = newRequests
        notifyDataSetChanged()
    }

    fun updateMutuals(map: Map<String, Int>) {
        mutuals = map
        notifyDataSetChanged()
    }
}
