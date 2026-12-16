package com.etudiantsdroitmaroc.app.ui.videos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.VideoLesson
import com.etudiantsdroitmaroc.app.databinding.ItemVideoRowBinding

/**
 * بطاقة فيديو بستيل يوتيوب: صورة 16:9، شارة المدة (إلا كانت مسجلة)، عنوان فسطرين،
 * اسم القناة (سمية المادة)، ومن بعد عمر الفيديو.
 * - المدة كتجي من خانة "duration" فالوثيقة إلا كانت (مثلا "12:30")؛ ما كاينش مصدر آخر ليها.
 * - المشاهدات ما كايناش فالبيانات، فما كنخترعوهاش: كيبان غير العمر.
 */
class VideoRowAdapter(
    private var videos: List<VideoLesson>,
    private val channelName: String,
    private val onClick: (VideoLesson) -> Unit
) : RecyclerView.Adapter<VideoRowAdapter.VH>() {

    /** مشاهدات ومدة من YouTube Data API (كتجي فارغة إلا ما كانش المفتاح ولا ما جابتش الشبكة) */
    var stats: Map<String, com.etudiantsdroitmaroc.app.utils.YouTubeStats.Stats> = emptyMap()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    inner class VH(val binding: ItemVideoRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemVideoRowBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val b = holder.binding
        val video = videos[position]
        val thumb = video.thumbnailUrl.ifEmpty {
            "https://img.youtube.com/vi/${video.youtubeId}/hqdefault.jpg"
        }
        Glide.with(holder.itemView)
            .load(thumb)
            .centerCrop()
            .into(b.ivThumbnail)

        b.tvVideoTitle.text = video.title
        b.tvChannel.text = channelName

        val st = stats[video.youtubeId]
        val views = st?.let { com.etudiantsdroitmaroc.app.utils.YouTubeStats.formatViews(it.views) }.orEmpty()
        val age = ageLabel(if (st != null && st.publishedAt > 0L) st.publishedAt else video.createdAt)
        b.tvMeta.text = listOf(views, age).filter { it.isNotEmpty() }.joinToString(" · ")

        // المدة: من الـ API إلا كانت، وإلا من خانة "duration" فالوثيقة، وإلا الشارة كتختفي
        val fromApi = st?.let { com.etudiantsdroitmaroc.app.utils.YouTubeStats.formatDuration(it.durationSeconds) }.orEmpty()
        val duration = fromApi.ifEmpty { video.duration.trim() }
        if (duration.isEmpty()) {
            b.tvDuration.visibility = View.GONE
        } else {
            b.tvDuration.visibility = View.VISIBLE
            b.tvDuration.text = duration
        }

        b.root.setOnClickListener { onClick(video) }
    }

    override fun getItemCount() = videos.size

    fun submitList(newVideos: List<VideoLesson>) {
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = videos.size
            override fun getNewListSize() = newVideos.size
            override fun areItemsTheSame(o: Int, n: Int) = videos[o].id == newVideos[n].id
            override fun areContentsTheSame(o: Int, n: Int) = videos[o] == newVideos[n]
        })
        videos = newVideos
        diff.dispatchUpdatesTo(this)
    }

    /** عمر نسبي بالعربية: قبل 3 أيام، قبل شهرين، قبل سنة */
    private fun ageLabel(createdAt: Long): String {
        if (createdAt <= 0L) return ""
        val diff = System.currentTimeMillis() - createdAt
        val minutes = diff / 60_000L
        val hours = minutes / 60
        val days = hours / 24
        val months = days / 30
        val years = days / 365
        return when {
            minutes < 1 -> "دابا"
            minutes < 60 -> "قبل $minutes دقيقة"
            hours < 24 -> "قبل $hours ساعة"
            days < 2 -> "قبل يوم"
            days < 30 -> "قبل $days أيام"
            months < 2 -> "قبل شهر"
            months < 12 -> "قبل $months أشهر"
            years < 2 -> "قبل سنة"
            else -> "قبل $years سنوات"
        }
    }
}
