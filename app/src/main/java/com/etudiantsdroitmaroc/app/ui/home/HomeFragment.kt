package com.etudiantsdroitmaroc.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.PdfDocument
import com.etudiantsdroitmaroc.app.data.remote.AppConfigRepository
import com.etudiantsdroitmaroc.app.data.remote.PdfRepository
import com.etudiantsdroitmaroc.app.databinding.FragmentHomeBinding
import com.etudiantsdroitmaroc.app.databinding.ItemHomeRecentBinding
import com.etudiantsdroitmaroc.app.ui.pdf.PdfViewerActivity
import com.etudiantsdroitmaroc.app.ui.videos.VideoPlayerActivity
import com.etudiantsdroitmaroc.app.ui.videos.VideosHomeActivity
import com.etudiantsdroitmaroc.app.utils.BannerAdHelper
import com.etudiantsdroitmaroc.app.utils.RecentItem
import com.etudiantsdroitmaroc.app.utils.RecentStore
import kotlinx.coroutines.launch

/**
 * الرئيسية: 4 بطاقات للأقسام (القانون الخاص، القانون العام، الفيديوهات، بحوث ومقالات)
 * + "آخر ما تصفحتي" من التلفون + بلاصة البانر فوق الشريط السفلي.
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

        binding.btnVideos.setOnClickListener {
            startActivity(Intent(requireContext(), VideosHomeActivity::class.java))
        }
        binding.btnPrivate.setOnClickListener { openSection("private", "القانون الخاص") }
        binding.btnPublic.setOnClickListener { openSection("public", "القانون العام") }
        // زر واحد للبحوث: كيجمع الماستر والدكتوراه والمواضيع العامة
        binding.btnGeneral.setOnClickListener { openSection("research", "بحوث ومقالات") }

        BannerAdHelper.attach(requireContext(), binding.bannerAdContainer)
        loadNewItems()

        viewLifecycleOwner.lifecycleScope.launch {
            appConfigRepository.getCachedSectionsConfig()?.let { applyVisibility(it) }
            applyVisibility(appConfigRepository.getFreshSectionsConfig())
        }
    }

    private fun applyVisibility(c: com.etudiantsdroitmaroc.app.data.model.AppSectionsConfig?) {
        val b = _binding ?: return
        if (c == null) return
        b.btnVideos.visibility = if (c.showVideos) View.VISIBLE else View.GONE
        b.btnPrivate.visibility = if (c.showPrivate) View.VISIBLE else View.GONE
        b.btnPublic.visibility = if (c.showPublic) View.VISIBLE else View.GONE
        b.btnGeneral.visibility =
            if (c.showGeneral || c.showMaster || c.showPhd) View.VISIBLE else View.GONE
    }

    override fun onResume() {
        super.onResume()
        bindRecents()
    }

    /** "جديد هاد الأسبوع": آخر الملفات المضافة فكل الأقسام (collection group على pdfs) */
    private fun loadNewItems() {
        viewLifecycleOwner.lifecycleScope.launch {
            val items: List<PdfDocument> = try {
                PdfRepository(requireContext()).getLatestPdfs(12).take(4)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                emptyList() // بلا إنترنت ولا بلا فهرس: القسم كيبقى مخبي، الرئيسية ما كتتوقفش
            }
            val b = _binding ?: return@launch
            b.llNewItems.removeAllViews()
            if (items.isEmpty()) {
                b.llNew.visibility = View.GONE
                return@launch
            }
            b.llNew.visibility = View.VISIBLE
            items.forEach { pdf ->
                val row = ItemHomeRecentBinding.inflate(layoutInflater, b.llNewItems, false)
                row.tvRecentTitle.text = pdf.title.ifBlank { "بلا عنوان" }
                val whenText = if (pdf.uploadedAt > 0)
                    DateUtils.getRelativeTimeSpanString(pdf.uploadedAt).toString() else ""
                row.tvRecentMeta.text = if (whenText.isBlank()) "PDF" else "PDF · $whenText"
                row.ivRecentIcon.setImageResource(R.drawable.ic_pdf)
                row.root.setOnClickListener {
                    startActivity(
                        Intent(requireContext(), PdfViewerActivity::class.java)
                            .putExtra("pdfId", pdf.id)
                            .putExtra("title", pdf.title)
                            .putExtra("subjectId", pdf.subjectId)
                            .putExtra("remoteUrl", pdf.storageUrl)
                    )
                }
                b.llNewItems.addView(row.root)
            }
        }
    }

    /** "آخر ما تصفحتي": آخر 3 ملفات/فيديوهات محلولة من هاد التلفون */
    private fun bindRecents() {
        val b = _binding ?: return
        val items = RecentStore.list(requireContext()).take(3)
        b.llRecentItems.removeAllViews()
        b.llRecents.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
        items.forEach { item ->
            val row = ItemHomeRecentBinding.inflate(layoutInflater, b.llRecentItems, false)
            row.tvRecentTitle.text = item.title.ifBlank { "بلا عنوان" }
            val kind = if (item.type == "video") "فيديو" else "PDF"
            val whenText = if (item.time > 0) DateUtils.getRelativeTimeSpanString(item.time).toString() else ""
            row.tvRecentMeta.text = if (whenText.isBlank()) kind else "$kind · $whenText"
            row.ivRecentIcon.setImageResource(
                if (item.type == "video") R.drawable.ic_play_circle else R.drawable.ic_pdf
            )
            row.root.setOnClickListener { openRecent(item) }
            b.llRecentItems.addView(row.root)
        }
    }

    private fun openRecent(item: RecentItem) {
        if (item.type == "video") {
            startActivity(
                Intent(requireContext(), VideoPlayerActivity::class.java)
                    .putExtra("title", item.title)
                    .putExtra("description", item.description)
                    .putExtra("youtubeId", item.youtubeId)
            )
        } else {
            startActivity(
                Intent(requireContext(), PdfViewerActivity::class.java)
                    .putExtra("pdfId", item.id)
                    .putExtra("title", item.title)
                    .putExtra("subjectId", item.subjectId)
                    .putExtra("localPath", item.localPath.ifBlank { null })
                    .putExtra("remoteUrl", item.remoteUrl.ifBlank { null })
            )
        }
    }

    private fun openSection(section: String, title: String) {
        // الماستر والدكتوراه والعام: PDF مباشرة. الخاص والعام: فصول ← مواد ← PDF
        val target = if (section == "master" || section == "phd" || section == "general" || section == "research")
            com.etudiantsdroitmaroc.app.ui.subject.SubjectDetailActivity::class.java
        else SectionActivity::class.java
        startActivity(
            Intent(requireContext(), target)
                .putExtra("section", section)
                .putExtra("title", title)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
