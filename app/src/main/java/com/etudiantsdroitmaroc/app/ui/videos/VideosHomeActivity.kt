package com.etudiantsdroitmaroc.app.ui.videos

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.data.model.Chapter
import com.etudiantsdroitmaroc.app.data.remote.VideoChaptersRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityVideosHomeBinding
import com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter
import com.etudiantsdroitmaroc.app.ui.common.NavItem
import com.etudiantsdroitmaroc.app.utils.ErrorUtils
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * شجرة الفيديوهات (مستقلة عن PDF): بلا extras = زرين (خاص/عام)، section = الفصول.
 * الفصل كيتفتح فـ VideoParcoursActivity: مسالك الفصل (S5/S6) ومن بعد مواد الفيديو،
 * وإلا مواد الفصل مباشرة إلا ماكانش مسلك. والمادة كتفتح VideosListActivity.
 */
class VideosHomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideosHomeBinding
    private val chaptersRepository = VideoChaptersRepository()
    private lateinit var adapter: NavButtonAdapter
    private var section: String? = null
    private var lastItems: List<NavItem>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideosHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        section = intent.getStringExtra("section")
        binding.toolbar.title = intent.getStringExtra("title") ?: "الفيديوهات"
        binding.toolbar.setNavigationOnClickListener { com.etudiantsdroitmaroc.app.utils.PeriodicAdManager.showOnExit(this) { finish() } }
        // الرجوع: إلا كان الإعلان البيني مستحق، كيبان هنا (ماشي فوق قارئ PDF ولا فوق مشغل الفيديو)
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                com.etudiantsdroitmaroc.app.utils.PeriodicAdManager.showOnExit(this@VideosHomeActivity) { finish() }
            }
        })

        adapter = NavButtonAdapter { onItemClick(it) }
        binding.rvVideoChapters.layoutManager = LinearLayoutManager(this)
        binding.rvVideoChapters.adapter = adapter
        binding.swipeVideosHome.setOnRefreshListener {
            forceRefresh = true
            lastItems = emptyList()
            load()
        }

        if (section == null) {
            adapter.submitList(listOf(
                NavItem("private", "فيديوهات القانون الخاص"),
                NavItem("public", "فيديوهات القانون العام")
            ))
        } else {
            load()
        }
    }

    private fun onItemClick(item: NavItem) {
        val sec = section
        if (sec == null) {
            startActivity(Intent(this, VideosHomeActivity::class.java)
                .putExtra("section", item.id)
                .putExtra("title", item.title))
            return
        }
        // الفصل ← المسالك (وإلا ماكانش مسلك، مواد الفصل مباشرة) ← مواد الفيديو
        val chapter = lastChapters.firstOrNull { it.id == item.id }
        startActivity(Intent(this, VideoParcoursActivity::class.java)
            .putExtra("section", sec)
            .putExtra("chapterId", item.id)
            .putExtra("title", item.title)
            .putExtra("chapterOrder", chapter?.orderIndex ?: -1))
    }

    /** آخر فصول تحمّلو، باش نعرفو ترتيب الفصل ونطابقوه مع فصل الـ PDF */
    private var lastChapters: List<Chapter> = emptyList()

    /** إلا كان true كنقرو من السيرفر فهاد المرة (سحب للأسفل) */
    private var forceRefresh = false

    private fun load() {
        lifecycleScope.launch {
            var shown = false
            try {
                shown = fetchAndRender(Source.CACHE)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
            // السيرفر غير إلا كان الكاش خاوي ولا إلا سحب المستخدم
            val daily = !forceRefresh && com.etudiantsdroitmaroc.app.utils.DailyRefresh.claim(
                this@VideosHomeActivity, "videos:${section.orEmpty()}"
            )
            if (shown && !forceRefresh && !daily) { binding.swipeVideosHome.isRefreshing = false; return@launch }
            forceRefresh = false
            try {
                fetchAndRender(Source.SERVER)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (!shown) Toast.makeText(this@VideosHomeActivity, ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
            binding.swipeVideosHome.isRefreshing = false
        }
    }

    private suspend fun fetchAndRender(source: Source): Boolean {
        val sec = section ?: return true
        val chapters = chaptersRepository.getChaptersForSection(sec, source)
        lastChapters = chapters
        val items = chapters.map { NavItem(it.id, it.name) }
        if (source == Source.CACHE && items.isEmpty()) return false
        if (items == lastItems) return true
        lastItems = items
        adapter.submitList(items)
        binding.tvEmptyVideoSubjects.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        return true
    }
}
