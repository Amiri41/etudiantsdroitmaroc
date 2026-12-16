package com.etudiantsdroitmaroc.app.ui.friends

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.model.SentRequest
import com.etudiantsdroitmaroc.app.databinding.ItemSentRequestBinding
import com.etudiantsdroitmaroc.app.utils.TimeAgo

/** صف "طلبات مرسلة": بانتظار الموافقة · الوقت، وزر إلغاء. */
class SentRequestAdapter(
    private var requests: List<SentRequest>,
    private val onCancel: (SentRequest) -> Unit
) : RecyclerView.Adapter<SentRequestAdapter.VH>() {

    inner class VH(val binding: ItemSentRequestBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSentRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val req = requests[position]
        val b = holder.binding
        b.tvName.text = req.name

        val when_ = TimeAgo.label(req.timestamp)
        b.tvState.text = if (when_.isEmpty()) "بانتظار الموافقة" else "بانتظار الموافقة · " + when_

        if (req.photoUrl.isNotEmpty()) {
            Glide.with(holder.itemView).load(req.photoUrl).into(b.ivAvatar)
        } else {
            b.ivAvatar.setImageResource(com.etudiantsdroitmaroc.app.R.drawable.ic_profile)
        }

        b.btnCancel.setOnClickListener { onCancel(req) }
    }

    override fun getItemCount() = requests.size

    fun updateData(newRequests: List<SentRequest>) {
        requests = newRequests
        notifyDataSetChanged()
    }
}
