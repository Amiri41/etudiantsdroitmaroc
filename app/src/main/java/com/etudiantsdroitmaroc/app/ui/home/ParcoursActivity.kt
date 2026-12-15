package com.etudiantsdroitmaroc.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.data.model.Parcours
import com.etudiantsdroitmaroc.app.data.model.Subject
import com.etudiantsdroitmaroc.app.data.remote.ParcoursRepository
import com.etudiantsdroitmaroc.app.databinding.ActivitySectionBinding
import com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter
import com.etudiantsdroitmaroc.app.ui.common.NavItem
import com.etudiantsdroitmaroc.app.ui.subject.SubjectDetailActivity
import com.etudiantsdroitmaroc.app.utils.BannerAdHelper
import com.etudiantsdroitmaroc.app.utils.ErrorUtils
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * المسالك: من بعد اختيار الفصل (S5/S6) كيبان المسلك، ومن بعد مواد المسلك.
 *
 * - الفصل اللي ما فيه حتى مسلك (S1..S4 مثلا): كيبان كيفما كان قبل، مواد الفصل مباشرة.
 * - الفصل اللي فيه مسالك: لائحة المسالك، وكل مسلك فيه موادو.
 * - المواد اللي ما مرتبطة بحتى مسلك نشيط كيبانو فـ «وحدات أخرى»، باش ما يبقى حتى محتوى مخبي.
 */
class ParcoursActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySectionBinding
    private val repository = ParcoursRepository()
    private lateinit var adapter: NavButtonAdapter

    private var section: String = "private"
    private var chapterId: String = ""
    private var chapterTitle: String = ""

    private var parcoursList: List<Parcours> = emptyList()
    private var subjects: List<Subject> = emptyList()
    private var activeParcoursIds: Set<String> = emptySet()

    /** 0 = لائحة المسالك، 1 = مواد مسلك، 2 = وحدات أخرى */
    private var level: Int = 0
    private var currentParcours: Parcours? = null
    private var lastKey: String? = null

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
        binding.toolbar.title = chapterTitle
        binding.toolbar.setNavigationOnClickListener { goUp() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { goUp() }
        })

        BannerAdHelper.attach(this, binding.bannerAdContainer)
        adapter = NavButtonAdapter { onItemClick(it) }
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = adapter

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
            else -> openSubject(item)
        }
    }

    private fun openSubject(item: NavItem) {
        startActivity(Intent(this, SubjectDetailActivity::class.java)
            .putExtra("subjectId", item.id)
            .putExtra("subjectName", item.title))
    }

    private fun load() {
        lifecycleScope.launch {
            var shown = false
            try {
                shown = fetchAndRender(Source.CACHE)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
            try {
                fetchAndRender(Source.SERVER)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (!shown) Toast.makeText(this@ParcoursActivity, ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun fetchAndRender(source: Source): Boolean {
        // المواد هي الأساس: إلا طاحو، الشاشة كتعلن الخطأ
        val list = repository.getSubjectsForChapter(chapterId, section, source)
        // المسالك اختيارية: أي خطأ فيها (صلاحيات، شبكة) كيخلي الشاشة بحال قبل، ما كيسدش الطريق للمواد
        val parcours: List<Parcours> = try {
            repository.getParcoursForChapter(chapterId, source)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emptyList()
        }
        if (source == Source.CACHE && parcours.isEmpty() && list.isEmpty()) return false
        parcoursList = parcours
        subjects = list
        activeParcoursIds = parcours.map { it.id }.toSet()
        // إلا تحيد المسلك اللي كاين فيه المستخدم، كنرجعوه للائحة المسالك
        if (level > 0 && parcoursList.isEmpty()) { level = 0; currentParcours = null }
        if (level == 1 && currentParcours != null && parcoursList.none { it.id == currentParcours?.id }) {
            level = 0; currentParcours = null
        }
        render()
        return true
    }

    /** المواد اللي ما مرتبطة بحتى مسلك نشيط */
    private fun otherSubjects(): List<Subject> =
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
                emptyText = "ماكاينش محتوى حاليا فهاد القسم"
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
                emptyText = "ماكاين حتى مادة فهاد المسلك"
            }
            else -> {
                items = otherSubjects().map { NavItem(it.id, it.name) }
                title = OTHER_TITLE
                emptyText = "كل المواد مرتبطة بمسلك"
            }
        }

        val key = level.toString() + "|" + title + "|" + items.joinToString(",") { it.id + ":" + it.title }
        if (!force && key == lastKey) return
        lastKey = key

        b.toolbar.title = title
        b.tvEmptySubjects.text = emptyText
        b.tvEmptySubjects.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        adapter.submitList(items)
    }
}
