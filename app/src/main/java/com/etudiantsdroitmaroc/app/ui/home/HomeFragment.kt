package com.etudiantsdroitmaroc.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.Subject
import com.etudiantsdroitmaroc.app.data.remote.AppConfigRepository
import com.etudiantsdroitmaroc.app.databinding.DialogSearchBinding
import com.etudiantsdroitmaroc.app.databinding.FragmentHomeBinding
import com.etudiantsdroitmaroc.app.databinding.ItemHomeSectionBinding
import com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter
import com.etudiantsdroitmaroc.app.ui.common.NavItem
import com.etudiantsdroitmaroc.app.ui.subject.SubjectDetailActivity
import com.etudiantsdroitmaroc.app.ui.videos.VideosHomeActivity
import com.etudiantsdroitmaroc.app.utils.BannerAdHelper
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * الرئيسية: هيدر قصير (بحث + لوغو دائري) + 4 سطور عريضة للأقسام، كل سطر بصورة حقيقية
 * فالبلاصة الملونة فالبداية، والاسم فالنص، والسهم فالآخر. من بعدهم بلاصة البانر.
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val appConfigRepository = AppConfigRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindRow(binding.rowPrivate, "القانون الخاص", R.drawable.section_private, "#8138DF") {
            openSection("private", "القانون الخاص")
        }
        bindRow(binding.rowPublic, "القانون العام", R.drawable.section_public, "#30B284") {
            openSection("public", "القانون العام")
        }
        bindRow(binding.rowVideos, "الفيديوهات", R.drawable.section_videos, "#2B6CDF") {
            startActivity(Intent(requireContext(), VideosHomeActivity::class.java))
        }
        // زر واحد للبحوث: كيجمع الماستر والدكتوراه والمواضيع العامة
        bindRow(binding.rowResearch, "بحوث ومقالات", R.drawable.section_research, "#0F9AA8") {
            openSection("research", "بحوث ومقالات")
        }

        binding.header.btnHeaderSearch.setOnClickListener { showSearchDialog() }

        BannerAdHelper.attach(requireContext(), binding.bannerAdContainer)

        viewLifecycleOwner.lifecycleScope.launch {
            appConfigRepository.getCachedSectionsConfig()?.let { applyVisibility(it) }
            applyVisibility(appConfigRepository.getFreshSectionsConfig())
        }
    }

    /** سطر قسم: الصورة + البلاصة الملونة + الاسم + الضغطة */
    private fun bindRow(
        row: ItemHomeSectionBinding,
        title: String,
        photo: Int,
        ringColor: String,
        onClick: () -> Unit
    ) {
        row.tvSectionTitle.text = title
        row.ivSectionIcon.setImageResource(photo)
        row.cardIcon.strokeColor = android.content.res.ColorStateList.valueOf(
            android.graphics.Color.parseColor(ringColor)
        )
        row.root.setOnClickListener { onClick() }
    }

    private fun applyVisibility(c: com.etudiantsdroitmaroc.app.data.model.AppSectionsConfig?) {
        val b = _binding ?: return
        if (c == null) return
        b.rowVideos.root.visibility = if (c.showVideos) View.VISIBLE else View.GONE
        b.rowPrivate.root.visibility = if (c.showPrivate) View.VISIBLE else View.GONE
        b.rowPublic.root.visibility = if (c.showPublic) View.VISIBLE else View.GONE
        b.rowResearch.root.visibility =
            if (c.showGeneral || c.showMaster || c.showPhd) View.VISIBLE else View.GONE
    }

    private fun openSection(section: String, title: String) {
        // الماستر والدكتوراه والعام: PDF مباشرة. الخاص والعام: فصول ← مواد ← PDF
        val target = if (section == "master" || section == "phd" || section == "general" || section == "research")
            SubjectDetailActivity::class.java
        else SectionActivity::class.java
        startActivity(
            Intent(requireContext(), target)
                .putExtra("section", section)
                .putExtra("title", title)
        )
    }

    // ---------- البحث: زر الهيدر كيحل نافذة كتقلب فالمواد (من الكاش أولا) ----------

    private fun showSearchDialog() {
        val d = DialogSearchBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext()).setView(d.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val adapter = NavButtonAdapter { item ->
            dialog.dismiss()
            startActivity(
                Intent(requireContext(), SubjectDetailActivity::class.java)
                    .putExtra("subjectId", item.id)
                    .putExtra("subjectName", item.title)
            )
        }
        d.rvResults.layoutManager = LinearLayoutManager(requireContext())
        d.rvResults.adapter = adapter
        d.rvResults.isNestedScrollingEnabled = false
        d.tvNoResults.visibility = View.GONE

        var all: List<NavItem> = emptyList()

        fun render(query: String) {
            val q = query.trim()
            val list = if (q.isEmpty()) all.take(12)
            else all.filter { it.title.contains(q, ignoreCase = true) }
            adapter.submitList(list)
            d.tvNoResults.visibility =
                if (all.isNotEmpty() && list.isEmpty()) View.VISIBLE else View.GONE
        }

        d.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) = render(s?.toString().orEmpty())
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        viewLifecycleOwner.lifecycleScope.launch {
            all = loadSubjects()
            d.progressSearch.visibility = View.GONE
            if (all.isEmpty()) {
                d.tvNoResults.visibility = View.VISIBLE
                d.tvNoResults.text = "ما قدرناش نجيبو لائحة المواد، تحقق من الإنترنت"
            }
            render(d.etSearch.text?.toString().orEmpty())
        }

        dialog.show()
    }

    /** كل المواد (كاش أولا، وإلا السيرفر) */
    private suspend fun loadSubjects(): List<NavItem> {
        val db = Firebase.firestore
        suspend fun fetch(source: Source): List<NavItem> =
            db.collection("subjects").get(source).await().documents.mapNotNull { doc ->
                val subject = doc.toObject(Subject::class.java) ?: return@mapNotNull null
                subject.id = doc.id
                if (!subject.active || subject.name.isBlank()) null else NavItem(subject.id, subject.name)
            }
        return try {
            val cached = fetch(Source.CACHE)
            if (cached.isNotEmpty()) cached else fetch(Source.SERVER)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            try {
                fetch(Source.SERVER)
            } catch (e2: Exception) {
                if (e2 is CancellationException) throw e2
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e2), Toast.LENGTH_SHORT).show()
                emptyList()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
