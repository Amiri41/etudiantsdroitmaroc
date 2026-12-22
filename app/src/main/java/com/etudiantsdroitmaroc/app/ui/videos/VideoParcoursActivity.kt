package com.etudiantsdroitmaroc.app.ui.videos

import com.etudiantsdroitmaroc.app.utils.AdsConfig
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.data.library.LibraryIndexStore
import com.etudiantsdroitmaroc.app.data.remote.ChaptersRepository
import com.etudiantsdroitmaroc.app.data.remote.ParcoursRepository
import com.etudiantsdroitmaroc.app.data.remote.VideoChaptersRepository
import com.etudiantsdroitmaroc.app.data.remote.VideoSubjectsRepository
import com.etudiantsdroitmaroc.app.databinding.ActivitySectionBinding
import com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter
import com.etudiantsdroitmaroc.app.ui.common.NavItem
import com.etudiantsdroitmaroc.app.utils.BannerAdHelper
import com.etudiantsdroitmaroc.app.utils.ErrorUtils
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * فيديوهات فصل (S5/S6): نفس تقسمية الـ PDF — من بعد اختيار الفصل كيبان المسلك،
 * ومن بعد مواد الفيديو ديال داك المسلك.
 *
 * - فصل بلا مسالك (S1..S4): كيبان كيفما كان، مواد الفيديو ديال الفصل مباشرة.
 * - فصل فيه مسالك: لائحة المسالك، وكل مسلك فيه مواد الفيديو اللي مرتبطة بيه
 *   (videoSubjects.parcoursIds)، واللي ما مرتبطش كيبان فـ «وحدات أخرى».
 *
 * المسالك كيتقراو من فهرس المكتبة المحلي أولا (بحال شاشة الـ PDF)، والفهرس
 * ما فيهش فصول الفيديوهات — علاش كنطابقو فصل الفيديو مع فصل الـ PDF
 * بنفس القسم ونفس الترتيب (S5 = الفصل 5). إلا ما لقيناش الفهرس كنقراو Firestore.
 */
class VideoParcoursActivity : AppCompatActivity() {

    /** عنصر خفيف: مسلك ولا مادة فيديو */
    private data class Node(
        val id: String,
        val name: String,
        val parcoursIds: List<String> = emptyList(),
        val order: Int = 0
    )

    private lateinit var binding: ActivitySectionBinding
    private val videoChaptersRepository = VideoChaptersRepository()
    private val videoSubjectsRepository = VideoSubjectsRepository()
    private val chaptersRepository = ChaptersRepository()
    private val parcoursRepository = ParcoursRepository()
    private lateinit var adapter: NavButtonAdapter

    private var section: String = "private"
    private var chapterId: String = ""
    private var chapterTitle: String = ""
    private var chapterOrder: Int = -1

    private var parcoursList: List<Node> = emptyList()
    private var subjects: List<Node> = emptyList()
    private var activeParcoursIds: Set<String> = emptySet()

    /** 0 = لائحة المسالك، 1 = مواد مسلك، 2 = وحدات أخرى */
    private var level: Int = 0
    private var currentParcours: Node? = null
    private var lastKey: String? = null
    private var forceRefresh = false

    companion object {
        private const val OTHER_ID = "__other__"
        private const val OTHER_TITLE = "وحدات أخرى"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        section = intent.getStringExtra("section") ?: "private"
        chapterId = intent.getStringExtra("chapterId") ?: ""
        chapterTitle = intent.getStringExtra("title") ?: ""
        chapterOrder = intent.getIntExtra("chapterOrder", -1)

        binding.header.tvHeaderTitle.text = chapterTitle
        binding.header.btnHeaderBack.visibility = View.VISIBLE
        binding.header.btnHeaderBack.setOnClickListener { goUp() }
        binding.header.btnHeaderSearch.visibility = View.GONE
        binding.tvBreadcrumb.visibility = View.GONE

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { goUp() }
        })

        BannerAdHelper.attach(this, binding.bannerAdContainer, AdsConfig.SCREEN_FILES)
        adapter = NavButtonAdapter { onItemClick(it) }
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = adapter
        binding.swipeSection.setOnRefreshListener {
            forceRefresh = true
            lastKey = null
            load()
        }

        load()
    }

    private fun goUp() {
        when {
            level == 2 -> { level = 1; render(force = true) }
            level == 1 -> { level = 0; currentParcours = null; render(force = true) }
            else -> finish()
        }
    }

    private fun onItemClick(item: NavItem) {
        when {
            level == 0 && parcoursList.isNotEmpty() -> {
                val p = parcoursList.firstOrNull { it.id == item.id } ?: return
                currentParcours = p
                level = 1
                render(force = true)
            }
            level == 1 && item.id == OTHER_ID -> {
                level = 2
                render(force = true)
            }
            else -> startActivity(Intent(this, VideosListActivity::class.java)
                .putExtra("videoSubjectId", item.id)
                .putExtra("videoSubjectName", item.title))
        }
    }

    private fun load() {
        lifecycleScope.launch {
            val order = resolveChapterOrder()
            val subs = loadSubjects()
            val parcours = loadParcours(order)

            parcoursList = parcours
            subjects = subs
            activeParcoursIds = parcours.map { it.id }.toSet()
            resetLevelIfNeeded()
            render()
            binding.swipeSection.isRefreshing = false
        }
    }

    /** ترتيب فصل الفيديو: من الـ extra، وإلا من وثيقة الفصل نفسها */
    private suspend fun resolveChapterOrder(): Int {
        if (chapterOrder >= 0) return chapterOrder
        return try {
            videoChaptersRepository.getChapter(chapterId)?.orderIndex ?: -1
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            -1
        }
    }

    /** مواد الفيديو ديال الفصل: الكاش أولا، ومن بعد السيرفر (مرة فالنهار ولا بالسحب) */
    private suspend fun loadSubjects(): List<Node> {
        var shown: List<Node> = emptyList()
        try {
            shown = fetchSubjects(Source.CACHE)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
        }
        val daily = !forceRefresh && com.etudiantsdroitmaroc.app.utils.DailyRefresh.claim(
            this, "videoparcours:$section:$chapterId"
        )
        if (shown.isNotEmpty() && !forceRefresh && !daily) return shown
        forceRefresh = false
        return try {
            fetchSubjects(Source.SERVER)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            if (shown.isEmpty()) Toast.makeText(this, ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            shown
        }
    }

    private suspend fun fetchSubjects(source: Source): List<Node> =
        videoSubjectsRepository.getAllActive(source)
            .filter { it.section == section && it.chapterId == chapterId }
            .sortedBy { it.orderIndex }
            .map { Node(it.id, it.name, it.parcoursIds, it.orderIndex) }

    /** المسالك ديال الفصل: الفهرس المحلي أولا، وإلا Firestore */
    private suspend fun loadParcours(chapterOrder: Int): List<Node> {
        if (chapterOrder < 0) return emptyList()

        val index = try {
            LibraryIndexStore.getOrFetch(this)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            null
        }
        if (index != null) {
            val pdfChapterId = index.chaptersForSection(section)
                .firstOrNull { it.order == chapterOrder }?.id
            if (pdfChapterId != null) {
                val fromIndex = index.parcoursForChapter(pdfChapterId)
                    .map { Node(it.id, it.name, order = it.order) }
                if (fromIndex.isNotEmpty()) return fromIndex
            }
        }

        // احتياط: Firestore (فهرس قديم ولا ماكانش)
        return try {
            val pdfChapterId = chaptersRepository.getChaptersForSection(section, Source.DEFAULT)
                .firstOrNull { it.orderIndex == chapterOrder }?.id
                ?: return emptyList()
            parcoursRepository.getParcoursForChapter(pdfChapterId, Source.DEFAULT)
                .map { Node(it.id, it.name, order = it.orderIndex) }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emptyList()
        }
    }

    /** إلا تحيد المسلك اللي كاين فيه المستخدم، كنرجعوه للائحة المسالك */
    private fun resetLevelIfNeeded() {
        if (level > 0 && parcoursList.isEmpty()) { level = 0; currentParcours = null }
        if (level == 1 && currentParcours != null && parcoursList.none { it.id == currentParcours?.id }) {
            level = 0; currentParcours = null
        }
    }

    /** مواد الفيديو اللي ما مرتبطة بحتى مسلك نشيط */
    private fun otherSubjects(): List<Node> =
        subjects.filter { s -> s.parcoursIds.none { it in activeParcoursIds } }

    private fun render(force: Boolean = false) {
        val b = binding
        val items: List<NavItem>
        val title: String
        val emptyText: String

        when {
            // فصل بلا مسالك: نفس السلوك القديم، مواد الفصل مباشرة
            level == 0 && parcoursList.isEmpty() -> {
                items = subjects.map { NavItem(it.id, it.name) }
                title = chapterTitle
                emptyText = "ماكاينش فيديوهات فهاد القسم حاليا"
            }
            level == 0 -> {
                items = parcoursList.map { NavItem(it.id, it.name) }
                title = chapterTitle
                emptyText = "ماكاين حتى مسلك فهاد الفصل"
            }
            level == 1 -> {
                val pid = currentParcours?.id ?: ""
                val mine = subjects.filter { it.parcoursIds.contains(pid) }
                val list = mine.map { NavItem(it.id, it.name) }.toMutableList()
                val others = otherSubjects()
                if (others.isNotEmpty()) list.add(NavItem(OTHER_ID, OTHER_TITLE + " (" + others.size + ")"))
                items = list
                title = currentParcours?.name ?: chapterTitle
                emptyText = "ماكاين حتى مادة فيديو فهاد المسلك"
            }
            else -> {
                items = otherSubjects().map { NavItem(it.id, it.name) }
                title = OTHER_TITLE
                emptyText = "كل مواد الفيديو مرتبطة بمسلك"
            }
        }

        val key = level.toString() + "|" + title + "|" + items.joinToString(",") { it.id + ":" + it.title }
        if (!force && key == lastKey) return
        lastKey = key

        b.header.tvHeaderTitle.text = title
        b.tvEmptySubjects.text = emptyText
        b.tvEmptySubjects.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        adapter.submitList(items)
    }
}
