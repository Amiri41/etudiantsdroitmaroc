package com.etudiantsdroitmaroc.app.ui.home

import com.etudiantsdroitmaroc.app.utils.AdsConfig
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.data.library.LibraryIndexStore
import com.etudiantsdroitmaroc.app.data.model.Subject
import com.etudiantsdroitmaroc.app.data.remote.ChaptersRepository
import com.etudiantsdroitmaroc.app.databinding.ActivitySectionBinding
import com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter
import com.etudiantsdroitmaroc.app.ui.common.NavItem
import com.etudiantsdroitmaroc.app.ui.subject.SubjectDetailActivity
import com.etudiantsdroitmaroc.app.utils.ErrorUtils
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * قانون خاص / عام: المستوى 1 = الفصول (أزرار عمودية)، المستوى 2 (chapterId) = المواد (أزرار عمودية)،
 * والمادة كتفتح قائمة بطاقات PDF.
 *
 * اللائحة كتقرا من فهرس المكتبة المحلي (بلا حتى قراية فـ Firestore).
 * Firestore كيتستعمل غير كاحتياط إلا ماكانش الفهرس أبدا (أول تشغيل بلا انترنت).
 */
class SectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySectionBinding
    private val chaptersRepository = ChaptersRepository()
    private lateinit var adapter: NavButtonAdapter
    private var section: String = "private"
    private var chapterId: String? = null
    private var lastItems: List<NavItem>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        section = intent.getStringExtra("section") ?: "private"
        chapterId = intent.getStringExtra("chapterId")
        binding.header.tvHeaderTitle.text = intent.getStringExtra("title") ?: ""
        binding.header.btnHeaderBack.visibility = View.VISIBLE
        binding.header.btnHeaderBack.setOnClickListener { com.etudiantsdroitmaroc.app.utils.PeriodicAdManager.showOnExit(this) { finish() } }
        // الرجوع: إلا كان الإعلان البيني مستحق، كيبان هنا (ماشي فوق قارئ PDF ولا فوق مشغل الفيديو)
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                com.etudiantsdroitmaroc.app.utils.PeriodicAdManager.showOnExit(this@SectionActivity) { finish() }
            }
        })
        binding.header.btnHeaderSearch.setOnClickListener { showFilterDialog() }

        // سطر فوق اللائحة: اسم القسم اللي جينا منو (بلا عدد، بلا نقطة)
        val parentName = sectionDisplayName(section)
        binding.tvBreadcrumb.text = parentName
        binding.tvBreadcrumb.visibility = if (chapterId != null && parentName.isNotEmpty()) View.VISIBLE else View.GONE

        com.etudiantsdroitmaroc.app.utils.BannerAdHelper.attach(this, binding.bannerAdContainer, AdsConfig.SCREEN_FILES)
        adapter = NavButtonAdapter { onItemClick(it) }
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = adapter
        // سحب للأسفل = قراية جديدة من السيرفر، هي الطريقة الوحيدة باش يتحدث المحتوى
        binding.swipeSection.setOnRefreshListener {
            forceRefresh = true
            lastItems = emptyList()
            load()
        }

        load()
    }

    /** زر البحث فالهيدر: كيصفّي لوائح الفصول/المواد اللي فهاد الشاشة */
    private fun showFilterDialog() {
        val items = lastItems ?: return
        if (items.isEmpty()) {
            Toast.makeText(this, "ماكاين ما نبحثو فيه دابا", Toast.LENGTH_SHORT).show()
            return
        }
        val input = android.widget.EditText(this).apply {
            hint = "قلب..."
            setSingleLine(true)
            setPadding(28, 26, 28, 26)
        }
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("بحث")
            .setView(input)
            .setNegativeButton("إلغاء", null)
            .create()
        input.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val q = s?.toString().orEmpty().trim()
                val filtered = if (q.isEmpty()) items
                else items.filter { it.title.contains(q, ignoreCase = true) }
                adapter.submitList(filtered)
                binding.tvEmptySubjects.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
            }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        dialog.setOnDismissListener {
            // إلا تسد النافذة كنرجعو اللائحة كاملة
            adapter.submitList(items)
            binding.tvEmptySubjects.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }
        dialog.show()
    }

    private fun onItemClick(item: NavItem) {
        if (chapterId == null) {
            // الفصل ← المسالك (وإلا ما كانش مسلك، مواد الفصل مباشرة) ← المواد
            startActivity(Intent(this, ParcoursActivity::class.java)
                .putExtra("section", section)
                .putExtra("chapterId", item.id)
                .putExtra("title", item.title))
        } else {
            startActivity(Intent(this, SubjectDetailActivity::class.java)
                .putExtra("subjectId", item.id)
                .putExtra("subjectName", item.title))
        }
    }

    /** إلا كان true كنقرو من السيرفر فهاد المرة (سحب للأسفل) */
    private var forceRefresh = false

    private fun load() {
        lifecycleScope.launch {
            // 1) الفهرس المحلي: صفر قراية فـ Firestore
            val index = try {
                LibraryIndexStore.getOrFetch(this@SectionActivity)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
            if (index != null) {
                val cid = chapterId
                val items = if (cid == null) {
                    index.chaptersForSection(section).map { NavItem(it.id, it.name) }
                } else {
                    index.subjectsForChapter(cid, section).map { NavItem(it.id, it.name) }
                }
                show(items)
                // سحب للأسفل على مسار الفهرس: ما كاين حتى قراية، ولكن الدوار خاصو يوقف
                binding.swipeSection.isRefreshing = false
                return@launch
            }

            // 2) احتياط فقط: ماكانش الفهرس نهائيا (تثبيت جديد بلا انترنت)
            var shown = false
            try {
                shown = fetchAndRender(Source.CACHE)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
            // السيرفر غير إلا كان الكاش خاوي (أول فتح) ولا إلا سحب المستخدم للأسفل.
            // ما كاين حتى تحديث أوتوماتيكي بالوقت: الشاشة كتقرا من اللي محفوظ فالهاتف.
            val daily = !forceRefresh && com.etudiantsdroitmaroc.app.utils.DailyRefresh.claim(
                this@SectionActivity, "section:$section:${chapterId.orEmpty()}"
            )
            if (shown && !forceRefresh && !daily) { binding.swipeSection.isRefreshing = false; return@launch }
            forceRefresh = false
            try {
                fetchAndRender(Source.SERVER)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (!shown) Toast.makeText(this@SectionActivity, ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
            binding.swipeSection.isRefreshing = false
        }
    }

    private fun show(items: List<NavItem>) {
        if (items == lastItems) return
        lastItems = items
        adapter.submitList(items)
        binding.tvEmptySubjects.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    private suspend fun fetchAndRender(source: Source): Boolean {
        val cid = chapterId
        val items: List<NavItem> = if (cid == null) {
            chaptersRepository.getChaptersForSection(section, source).map { ch ->
                NavItem(ch.id, ch.name)
            }
        } else {
            val subjects = Firebase.firestore.collection("subjects")
                .whereEqualTo("chapterId", cid)
                .get(source).await()
                .documents
                .mapNotNull { doc -> doc.toObject(Subject::class.java)?.also { it.id = doc.id } }
                .filter { it.active && it.section == section && it.id.isNotBlank() }
                .sortedBy { it.orderIndex }
            subjects.map { subj -> NavItem(subj.id, subj.name) }
        }
        if (source == Source.CACHE && items.isEmpty()) return false
        show(items)
        return true
    }

    /** اسم القسم اللي كيبان فالسطر اللي فوق اللائحة */
    private fun sectionDisplayName(section: String): String = when (section) {
        "private" -> "القانون الخاص"
        "public" -> "القانون العام"
        "videos" -> "الفيديوهات"
        "research" -> "بحوث ومقالات"
        else -> ""
    }
}
