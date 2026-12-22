package com.etudiantsdroitmaroc.app.ui.videos

import com.etudiantsdroitmaroc.app.utils.AdsConfig
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.VideoLesson
import com.etudiantsdroitmaroc.app.data.remote.VideosRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityVideosListBinding
import com.etudiantsdroitmaroc.app.utils.AdManager
import com.etudiantsdroitmaroc.app.utils.BannerAdHelper
import com.etudiantsdroitmaroc.app.utils.ErrorUtils
import com.etudiantsdroitmaroc.app.utils.ReviewHelper
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** بطاقات فيديوهات مادة معينة (صورة، عنوان marquee، وصف 4 أسطر)، من الكاش أولا */
class VideosListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideosListBinding
    private val repository = VideosRepository()
    private lateinit var adapter: VideoRowAdapter
    private var videos: List<VideoLesson> = emptyList()
    private var lastVideos: List<VideoLesson>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideosListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val videoSubjectId = intent.getStringExtra("videoSubjectId")
        binding.toolbar.title = intent.getStringExtra("videoSubjectName") ?: "🎥 فيديوهات"
        binding.toolbar.setNavigationOnClickListener { com.etudiantsdroitmaroc.app.utils.PeriodicAdManager.showOnExit(this) { finish() } }
        // الرجوع: إلا كان الإعلان البيني مستحق، كيبان هنا (ماشي فوق قارئ PDF ولا فوق مشغل الفيديو)
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                com.etudiantsdroitmaroc.app.utils.PeriodicAdManager.showOnExit(this@VideosListActivity) { finish() }
            }
        })
        BannerAdHelper.attach(this, binding.bannerAdContainer, AdsConfig.SCREEN_FILES)
        AdManager.loadRewarded(this)

        // سمية المادة هي "القناة" فالبطاقة (بحال يوتيوب)
        val channelName = intent.getStringExtra("videoSubjectName") ?: "فيديوهات"
        adapter = VideoRowAdapter(emptyList(), channelName) { video -> openVideo(video) }
        binding.rvVideos.layoutManager = LinearLayoutManager(this)
        binding.rvVideos.adapter = adapter
        binding.swipeVideosList.setOnRefreshListener {
            forceRefresh = true
            lastVideos = emptyList()
            load(videoSubjectId.orEmpty())
        }

        if (videoSubjectId.isNullOrEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            return
        }
        load(videoSubjectId)
    }

    /** إلا كان true كنقرو من السيرفر فهاد المرة (سحب للأسفل) */
    private var forceRefresh = false

    private fun load(videoSubjectId: String) {
        lifecycleScope.launch {
            var shown = false
            try {
                shown = fetchAndRender(videoSubjectId, Source.CACHE)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
            // السيرفر غير إلا كان الكاش خاوي ولا إلا سحب المستخدم
            val daily = !forceRefresh && com.etudiantsdroitmaroc.app.utils.DailyRefresh.claim(
                this@VideosListActivity, "videos-list:$videoSubjectId"
            )
            if (shown && !forceRefresh && !daily) { binding.swipeVideosList.isRefreshing = false; return@launch }
            forceRefresh = false
            try {
                fetchAndRender(videoSubjectId, Source.SERVER)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (!shown) Toast.makeText(this@VideosListActivity, ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
            binding.swipeVideosList.isRefreshing = false
        }
    }

    private suspend fun fetchAndRender(videoSubjectId: String, source: Source): Boolean {
        val list = repository.getVideosForVideoSubject(videoSubjectId, source)
        if (source == Source.CACHE && list.isEmpty()) return false
        if (list == lastVideos) return true
        lastVideos = list
        videos = list
        adapter.submitList(list)
        binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        loadStats(list)
        return true
    }

    /**
     * مشاهدات ومدة من YouTube Data API: الكاش المحلي أولا، والسيرفر غير لللي ناقص.
     * إلا ما كانش المفتاح ولا الشبكة، البطاقات كتبقى بالعمر بلا مشاهدات.
     */
    private fun loadStats(list: List<VideoLesson>) {
        val ids = list.map { it.youtubeId }.filter { it.isNotBlank() }
        if (ids.isEmpty()) return
        lifecycleScope.launch {
            try {
                adapter.stats = com.etudiantsdroitmaroc.app.utils.YouTubeStats.cached(this@VideosListActivity, ids)
                val fresh = com.etudiantsdroitmaroc.app.utils.YouTubeStats.load(this@VideosListActivity, ids)
                if (fresh.isNotEmpty()) adapter.stats = fresh
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    private fun openVideo(video: VideoLesson) {
        // الفيديو كيتشغل مباشرة (حيدنا شرط مشاهدة الإعلان)
        launchVideoPlayer(video)
    }

    private fun launchVideoPlayer(video: VideoLesson) {
        ReviewHelper.recordPositiveAction(this)
        startActivity(Intent(this, VideoPlayerActivity::class.java)
            .putExtra("title", video.title)
            .putExtra("description", video.description)
            .putExtra("youtubeId", video.youtubeId))
    }
}
