package com.etudiantsdroitmaroc.app.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import android.graphics.drawable.Drawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.ItemContentCardBinding

/** بطاقة محتوى (PDF ولا فيديو): صورة، عنوان فجوج سطور، ووصف فـ4 سطور ماكس */
data class ContentCard(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val placeholderRes: Int,
    val downloaded: Boolean? = null, // null = ما كاينش أيقونة التحميل (فيديو)
    val isVideo: Boolean = false,
    /** سطر صغير تحت الوصف: الحجم وحالة التحميل، فارغ = ما كيبانش */
    val meta: String = ""
)

class ContentCardAdapter(
    private val onClick: (ContentCard) -> Unit,
    private val onStatusClick: (ContentCard) -> Unit = {},
    /** true = صورة عمودية 4:5 بحال انستغرام (PDF)، false = أفقية 16:9 (فيديو) */
    private val portrait: Boolean = false
) : ListAdapter<ContentCard, ContentCardAdapter.VH>(Diff) {

    class VH(val b: ItemContentCardBinding) : RecyclerView.ViewHolder(b.root)

    private val loggedFailures: MutableSet<String> =
        java.util.Collections.synchronizedSet(HashSet<String>())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemContentCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = getItem(position)
        val b = holder.b
        // الصف الجديد ماشي ConstraintLayout: كنبدلو النسبة غير إلا كانت متوفرة
        (b.frameCardImage.layoutParams as? ConstraintLayout.LayoutParams)?.let { lp ->
            lp.dimensionRatio = if (portrait) "4:5" else "16:9"
        }
        b.tvCardTitle.text = c.title
        b.tvCardDesc.text = c.description
        b.tvCardDesc.visibility = if (c.description.isBlank()) View.GONE else View.VISIBLE
        b.tvCardMeta.text = c.meta
        b.tvCardMeta.visibility = if (c.meta.isBlank()) View.GONE else View.VISIBLE
        b.ivCardPlay.visibility = if (c.isVideo) View.VISIBLE else View.GONE

        val d = c.downloaded
        if (d == null) {
            b.ivCardStatus.visibility = View.GONE
        } else {
            b.ivCardStatus.visibility = View.VISIBLE
            b.ivCardStatus.setImageResource(if (d) R.drawable.ic_check_circle else R.drawable.ic_download)
        }

        // بديل محايد (ما شيكونش أحمر): أيقونة ورق عادية + أول حرف من العنوان باش تفرق البطاقات
        val fallback = if (c.isVideo) R.drawable.ic_play_circle else R.drawable.ic_doc_neutral
        val initial = c.title.trim().take(1)
        b.tvCardInitial.text = initial
        if (c.imageUrl.isBlank()) {
            Glide.with(b.ivCardImage).clear(b.ivCardImage)
            b.ivCardImage.setImageResource(fallback)
            b.tvCardInitial.visibility = if (initial.isEmpty()) View.GONE else View.VISIBLE
        } else {
            b.tvCardInitial.visibility = View.GONE
            Glide.with(b.ivCardImage)
                .load(c.imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(fallback)
                .error(fallback)
                .centerCrop()
                .addListener(object : RequestListener<Drawable> {
                    override fun onLoadFailed(
                        e: GlideException?, model: Any?, target: Target<Drawable>, isFirstResource: Boolean
                    ): Boolean {
                        b.tvCardInitial.visibility = if (initial.isEmpty()) View.GONE else View.VISIBLE
                        logCoverFailure(c, e)
                        return false
                    }

                    override fun onResourceReady(
                        resource: Drawable, model: Any, target: Target<Drawable>,
                        dataSource: DataSource, isFirstResource: Boolean
                    ): Boolean {
                        b.tvCardInitial.visibility = View.GONE
                        return false
                    }
                })
                .into(b.ivCardImage)
        }

        b.root.setOnClickListener { onClick(c) }
        b.ivCardStatus.setOnClickListener { onStatusClick(c) }
    }

    /** كيسجل فشل تحميل صورة الغلاف فـ debug_logs (مرة وحدة لكل بطاقة) باش السبب يبان */
    private fun logCoverFailure(card: ContentCard, e: GlideException?) {
        val key = card.id + "|" + card.imageUrl
        if (!loggedFailures.add(key)) return
        try {
            val uid = try {
                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "unknown"
            } catch (_: Exception) { "unknown" }
            val msg = buildString {
                append("cover_load_failed\n")
                append("id=").append(card.id).append('\n')
                append("title=").append(card.title).append('\n')
                append("url=").append(card.imageUrl).append('\n')
                append("error=").append(e?.message ?: "unknown").append('\n')
                e?.rootCauses?.forEach { append("cause=").append(it.javaClass.simpleName).append(": ").append(it.message).append('\n') }
            }
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("debug_logs").document()
                .set(
                    mapOf(
                        "uid" to uid,
                        "kind" to "cover_load_failed",
                        "trace" to msg.take(4000),
                        "timestamp" to System.currentTimeMillis(),
                        "device" to "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} (SDK ${android.os.Build.VERSION.SDK_INT})"
                    )
                )
        } catch (_: Exception) {
        }
    }

    companion object Diff : DiffUtil.ItemCallback<ContentCard>() {
        override fun areItemsTheSame(a: ContentCard, b: ContentCard) = a.id == b.id
        override fun areContentsTheSame(a: ContentCard, b: ContentCard) = a == b
    }
}
