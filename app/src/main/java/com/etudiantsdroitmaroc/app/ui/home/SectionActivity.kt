package com.etudiantsdroitmaroc.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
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
 * والمادة كتفتح قائمة بطاقات PDF. كل مستوى كيتعرض من الكاش أولا ومن بعد من السيرفر.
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
        binding.header.btnHeaderBack.setOnClickListener { finish() }
        binding.header.btnHeaderSearch.setOnClickListener { showFilterDialog() }

        com.etudiantsdroitmaroc.app.utils.BannerAdHelper.attach(this, binding.bannerAdContainer)
        adapter = NavButtonAdapter { onItemClick(it) }
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = adapter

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
            startActivity(Intent(this, SectionActivity::class.java)
                .putExtra("section", section)
                .putExtra("chapterId", item.id)
                .putExtra("title", item.title))
        } else {
            startActivity(Intent(this, SubjectDetailActivity::class.java)
                .putExtra("subjectId", item.id)
                .putExtra("subjectName", item.title))
        }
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
                if (!shown) Toast.makeText(this@SectionActivity, ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun fetchAndRender(source: Source): Boolean {
        val cid = chapterId
        val ring = sectionColor()
        val items: List<NavItem> = if (cid == null) {
            chaptersRepository.getChaptersForSection(section, source).mapIndexed { i, ch ->
                NavItem(ch.id, ch.name, ringColor = ring, badge = (i + 1).toString())
            }
        } else {
            val subjects = Firebase.firestore.collection("subjects")
                .whereEqualTo("chapterId", cid)
                .get(source).await()
                .documents
                .mapNotNull { doc -> doc.toObject(Subject::class.java)?.also { it.id = doc.id } }
                .filter { it.active && it.section == section && it.id.isNotBlank() }
                .sortedBy { it.orderIndex }
            val counts = pdfCounts(subjects.map { it.id })
            subjects.map { subj ->
                NavItem(
                    subj.id, subj.name, filesLabel(counts[subj.id] ?: 0),
                    ringColor = ring, badge = subj.name.trim().take(1)
                )
            }
        }
        if (source == Source.CACHE && items.isEmpty()) return false
        if (items == lastItems) return true
        lastItems = items
        adapter.submitList(items)
        binding.tvEmptySubjects.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        return true
    }

    /** لون حلقة السطر: نفس لون القسم فالرئيسية */
    private fun sectionColor(): String = when (section) {
        "private" -> "#8138DF"
        "public" -> "#30B284"
        "videos" -> "#2B6CDF"
        "research" -> "#0F9AA8"
        else -> "#5B7FB9"
    }

    /** عدد الملفات فكل مادة: قراية وحدة صغيرة لكل مادة، محدودة فـ12 باش ما نكتروش */
    private suspend fun pdfCounts(ids: List<String>): Map<String, Long> {
        if (ids.isEmpty()) return emptyMap()
        val out = HashMap<String, Long>()
        for (id in ids.take(12)) {
            val n = try {
                Firebase.firestore.collection("subjects").document(id)
                    .collection("pdfs")
                    .count()
                    .get(com.google.firebase.firestore.AggregateSource.SERVER)
                    .await().count
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                0L
            }
            out[id] = n
        }
        return out
    }

    /** "ملف واحد" / "ملفان" / "5 ملفات" / بلا سطر */
    private fun filesLabel(count: Long): String = when (count) {
        0L -> ""
        1L -> "ملف واحد"
        2L -> "ملفان"
        else -> count.toString() + " " + com.etudiantsdroitmaroc.app.utils.Plural.label(count.toInt(), "ملف", "ملفات")
    }
}
