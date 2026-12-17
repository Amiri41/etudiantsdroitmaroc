package com.etudiantsdroitmaroc.app.ui.subject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.library.LibraryIndexStore
import com.etudiantsdroitmaroc.app.data.model.PdfDocument
import com.etudiantsdroitmaroc.app.data.model.Subject
import com.etudiantsdroitmaroc.app.data.remote.PdfRepository
import com.etudiantsdroitmaroc.app.databinding.ActivitySubjectDetailBinding
import com.etudiantsdroitmaroc.app.ui.common.AdBannerAdapter
import com.etudiantsdroitmaroc.app.ui.common.PdfCardAdapter
import com.etudiantsdroitmaroc.app.ui.common.PdfCardItem
import com.etudiantsdroitmaroc.app.ui.common.PdfCardState
import com.etudiantsdroitmaroc.app.utils.AdsConfig
import com.etudiantsdroitmaroc.app.utils.CustomAd
import com.etudiantsdroitmaroc.app.utils.PdfThumbs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.etudiantsdroitmaroc.app.ui.pdf.PdfViewerActivity
import com.etudiantsdroitmaroc.app.utils.AdManager
import com.etudiantsdroitmaroc.app.utils.ErrorUtils
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * بطاقات PDF. بـ subjectId = ملفات مادة وحدة. بـ section (master/phd) = ملفات القسم كاملة مباشرة.
 *
 * اللائحة كتقرا من فهرس المكتبة المحلي: صفر قراية فـ Firestore، حتى فـ «بحوث ومقالات».
 * Firestore كيتستعمل غير كاحتياط إلا ماكانش الفهرس أبدا.
 */
class SubjectDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubjectDetailBinding
    private lateinit var repository: PdfRepository
    private lateinit var adapter: PdfCardAdapter
    private lateinit var bannerAdapter: AdBannerAdapter
    /** إعلان واحد كيتختار مرة فكل مرة كتتحل الشاشة، وكيبان غير إلا كانت الملفات */
    private var listBannerAd: CustomAd? = null
    /** إلا كان true كنقرو من السيرفر فهاد المرة (سحب للأسفل) */
    private var forceRefresh = false
    private val downloadedIds = mutableSetOf<String>()
    private val downloadingIds = mutableSetOf<String>()
    private val progressById = HashMap<String, Int>()
    private var pdfs: List<PdfDocument> = emptyList()
    private var lastPdfs: List<PdfDocument>? = null
    private var subjectId: String? = null
    private var section: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubjectDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        subjectId = intent.getStringExtra("subjectId")
        com.etudiantsdroitmaroc.app.utils.BannerAdHelper.attach(this, binding.bannerAdContainer, AdsConfig.SCREEN_FILES)
        section = intent.getStringExtra("section")
        if (subjectId == null && section == null) {
            finish()
            return
        }
        binding.toolbar.title = intent.getStringExtra("subjectName") ?: intent.getStringExtra("title") ?: ""
        binding.toolbar.navigationIcon?.setTint(
            androidx.core.content.ContextCompat.getColor(this, com.etudiantsdroitmaroc.app.R.color.hdr_fg)
        )
        binding.toolbar.setNavigationOnClickListener { com.etudiantsdroitmaroc.app.utils.PeriodicAdManager.showOnExit(this) { finish() } }
        // الرجوع: إلا كان الإعلان البيني مستحق، كيبان هنا (ماشي فوق قارئ PDF ولا فوق مشغل الفيديو)
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                com.etudiantsdroitmaroc.app.utils.PeriodicAdManager.showOnExit(this@SubjectDetailActivity) { finish() }
            }
        })

        repository = PdfRepository(this)
        AdManager.loadRewarded(this)

        adapter = PdfCardAdapter(
            onClick = { card -> pdfs.firstOrNull { it.id == card.id }?.let { openPdf(it) } },
            onDownload = { card ->
                pdfs.firstOrNull { it.id == card.id }?.let {
                    if (downloadedIds.contains(it.id)) openPdf(it) else downloadPdf(it)
                }
            },
            onMore = { card, anchor -> showFileMenu(card, anchor) }
        )
        // قائمة عمودية: كارط فكل صف (غلاف، اسم، أستاذ، شارة PDF والحجم، زر التحميل)
        binding.rvPdfs.layoutManager = LinearLayoutManager(this)
        // شريط إعلان الأدمين فوق اللائحة: سطر زايد كيبان غير إلا كان إعلان والملفات كاينين
        listBannerAd = AdsConfig.nextCustomAd(this)
        bannerAdapter = AdBannerAdapter { ad -> openAdLink(ad) }
        binding.rvPdfs.adapter = ConcatAdapter(bannerAdapter, adapter)
        // سحب للأسفل = قراية جديدة من السيرفر بلا ما نستناو الساعة
        binding.swipePdfs.setOnRefreshListener {
            forceRefresh = true
            lastPdfs = emptyList()
            load()
        }

        load()
    }

    private fun load() {
        lifecycleScope.launch {
            // نحيّدو التحميلات الخايبة (بلا معرف / ملف تمسح) قبل ما نعرضو، باش ما يتحلش ملف غالط
            try { repository.cleanupBrokenDownloads() } catch (_: Exception) {}
            val key = "subject:${subjectId.orEmpty()}:${section.orEmpty()}"

            // 1) الفهرس المحلي: صفر قراية فـ Firestore
            val index = try {
                LibraryIndexStore.getOrFetch(this@SubjectDetailActivity)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
            if (index != null) {
                val sid = subjectId
                val sec = section
                val list = if (sid != null) {
                    index.pdfsForSubject(sid)
                } else {
                    // "research" = الماستر + الدكتوراه + المواضيع العامة فقائمة وحدة
                    val sections = if (sec == "research") listOf("master", "phd", "general") else listOf(sec ?: "")
                    index.pdfsForSections(sections)
                }
                show(list)
                binding.swipePdfs.isRefreshing = false
                showStale(key)
                return@launch
            }

            // 2) احتياط فقط: ماكانش الفهرس نهائيا (تثبيت جديد بلا انترنت)
            var shown = false
            try {
                shown = fetchAndRender(Source.CACHE)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
            // السيرفر غير إلا كان الكاش خاوي، ولا إلا سحب المستخدم للأسفل
            // السيرفر غير إلا كان الكاش خاوي (أول تثبيت/شاشة ما تحلاتش) ولا إلا سحب المستخدم.
            // بلا تحديث أوتوماتيكي بالوقت.
            // تحديث صامت مرة فالنهار: حتى إلا كان الكاش عامر، كنقرو من السيرفر فالخلفية
            val daily = !forceRefresh &&
                com.etudiantsdroitmaroc.app.utils.DailyRefresh.claim(this@SubjectDetailActivity, key)
            if (shown && !forceRefresh && !daily) {
                binding.swipePdfs.isRefreshing = false
                showStale(key)
                return@launch
            }
            forceRefresh = false
            try {
                fetchAndRender(Source.SERVER)
                com.etudiantsdroitmaroc.app.utils.DailyRefresh.markRefreshed(this@SubjectDetailActivity, key)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (!shown) Toast.makeText(this@SubjectDetailActivity, ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
            showStale(key)
        }
    }

    private suspend fun show(list: List<PdfDocument>) {
        if (list == lastPdfs) return
        lastPdfs = list
        pdfs = list
        downloadedIds.clear()
        list.forEach { if (repository.hasLocalCopy(it)) downloadedIds.add(it.id) }
        render()
        binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    /** سطر صادق إلا كان المعروض من الكاش وقديم أكثر من نهار، وإلا ما كتبينش والو */
    private fun showStale(key: String) {
        val line = com.etudiantsdroitmaroc.app.utils.DailyRefresh.staleLine(this, key)
        binding.tvStale.text = line.orEmpty()
        binding.tvStale.visibility = if (line == null) View.GONE else View.VISIBLE
    }

    private suspend fun fetchAndRender(source: Source): Boolean {
        val sid = subjectId
        val sec = section
        val list: List<PdfDocument> = if (sid != null) {
            repository.getPdfsForSubject(sid, source)
        } else {
            loadSection(sec ?: return true, source)
        }
        if (source == Source.CACHE && list.isEmpty()) return false
        show(list)
        return true
    }

    private suspend fun loadSection(sec: String, source: Source): List<PdfDocument> {
        // "research" = الماستر + الدكتوراه + المواضيع العامة فقائمة وحدة
        val sections = if (sec == "research") listOf("master", "phd", "general") else listOf(sec)
        val order = sections.withIndex().associate { it.value to it.index }
        val subjects = Firebase.firestore.collection("subjects")
            .whereIn("section", sections)
            .get(source).await()
            .documents
            .mapNotNull { doc -> doc.toObject(Subject::class.java)?.also { it.id = doc.id } }
            .filter { it.active && it.id.isNotBlank() }
            .sortedWith(compareBy({ order[it.section] ?: 0 }, { it.orderIndex }))
        return coroutineScope {
            subjects.map { s -> async { repository.getPdfsForSubject(s.id, source) } }.awaitAll().flatten()
        }
    }

    /** الحجم ديال الملف فسطر صغير تحت الاسم */
    private fun sizeLabel(p: PdfDocument): String {
        val kb = p.fileSizeKb
        if (kb <= 0L) return ""
        return if (kb >= 1024L) String.format(java.util.Locale.US, "%.1f ميغا", kb / 1024.0) else kb.toString() + " كيلو"
    }


    /**
     * غلاف الملف من R2: مشتق من مفتاح الملف. ما كنسجلوش «ما كاينش» حيت الأغلفة
     * كتوجد بالتدريج: اللي ما عندوش غلاف اليوم خاصو يبان ملي يتولد، بلا تحديث التطبيق.
     */
    private fun coverUrlFor(p: PdfDocument): String =
        com.etudiantsdroitmaroc.app.utils.PdfCovers.coverUrlForStorage(this, p.storageUrl)

    private fun render() {
        adapter.submitList(pdfs.mapIndexed { index, p ->
            val state = when {
                downloadingIds.contains(p.id) -> PdfCardState.DOWNLOADING
                downloadedIds.contains(p.id) -> PdfCardState.DOWNLOADED
                else -> PdfCardState.NONE
            }
            PdfCardItem(
                id = p.id,
                title = p.title,
                meta = sizeLabel(p),
                author = p.description,
                state = state,
                progress = progressById[p.id] ?: -1,
                number = index + 1,
                thumb = PdfThumbs.cached(p.id),
                coverUrl = coverUrlFor(p)
            )
        })
        // ما كاين حتى إعلان فوق لائحة خاوية: بلا ملفات ما كاين حتى سطر
        bannerAdapter.show(if (pdfs.isEmpty()) null else listBannerAd)
        binding.swipePdfs.isRefreshing = false
        loadThumbs()
    }

    /** كليك على شريط الإعلان: كيفتح رابط الأدمين فالمتصفح، وإلا ما كانش رابط ما كاين والو */
    private fun openAdLink(ad: CustomAd) {
        val raw = ad.linkUrl.trim()
        if (raw.isEmpty()) return
        val url = if (raw.startsWith("http://") || raw.startsWith("https://")) raw else "https://$raw"
        try {
            startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
        } catch (_: Exception) {
            // ما كاينش تطبيق كيحل الروابط
        }
    }

    /**
     * أغلفة الملفات: صفحة كل ملف محلي كتترسم مرة وحدة (PdfRenderer) وكتتخزن،
     * وكتظهر فاللائحة من بعد بلا ما نوقف التحميل ولا السكرول.
     */
    private fun loadThumbs() {
        if (downloadedIds.isEmpty()) return
        val w = (58 * resources.displayMetrics.density).toInt()
        val h = (80 * resources.displayMetrics.density).toInt()
        val pending = downloadedIds.filter { PdfThumbs.cached(it) == null }
        if (pending.isEmpty()) return
        lifecycleScope.launch {
            pending.forEach { id ->
                val path = try { repository.getLocalPath(id) } catch (_: Exception) { null }
                if (!path.isNullOrBlank()) withContext(Dispatchers.IO) { PdfThumbs.render(id, path, w, h) }
            }
            render()
        }
    }

    /** قائمة الملف: فتح، وتحميل إلا ما كانش محمل */
    private fun showFileMenu(card: PdfCardItem, anchor: android.view.View) {
        val pdf = pdfs.firstOrNull { it.id == card.id } ?: return
        val popup = androidx.appcompat.widget.PopupMenu(this, anchor)
        popup.menu.add(0, MENU_OPEN, 0, "فتح الملف")
        if (card.state == PdfCardState.NONE) popup.menu.add(0, MENU_DOWNLOAD, 1, "تحميل")
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_OPEN -> { openPdf(pdf); true }
                MENU_DOWNLOAD -> { downloadPdf(pdf); true }
                else -> false
            }
        }
        popup.show()
    }

    private fun downloadPdf(pdf: PdfDocument) {
        if (pdf.linkOnly) { openPdf(pdf); return }
        // لوحة التحكم: الإعلان بمكافأة يقدر يتوقف، ولا يبدا غير من بعد عدد تحميلات حددو الأدمين
        if (!AdsConfig.shouldOfferRewarded(this)) { doDownloadPdf(pdf); return }
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("تحميل الملف")
            .setMessage("شوف إعلان قصير باش تحمل هاد الملف وتقدر تقراه بلا أنترنت")
            .setPositiveButton("شوف الإعلان وحمل") { _, _ ->
                AdManager.showRewarded(
                    this,
                    onReward = { doDownloadPdf(pdf) },
                    onUnavailable = { doDownloadPdf(pdf) }
                )
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun doDownloadPdf(pdf: PdfDocument) {
        if (!downloadingIds.add(pdf.id)) return
        progressById[pdf.id] = -1
        render()
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        lifecycleScope.launch {
            val result = repository.downloadForOffline(pdf) { pct ->
                progressById[pdf.id] = pct
                main.post { adapter.updateProgress(pdf.id, pct) }
            }
            downloadingIds.remove(pdf.id)
            progressById.remove(pdf.id)
            if (result.isSuccess) {
                AdsConfig.noteDownload(this@SubjectDetailActivity)
                downloadedIds.add(pdf.id)
                render()
                Toast.makeText(this@SubjectDetailActivity, "تم التحميل ✅", Toast.LENGTH_SHORT).show()
                com.etudiantsdroitmaroc.app.utils.ReviewHelper.recordPositiveAction(this@SubjectDetailActivity)
            } else {
                render()
                Toast.makeText(this@SubjectDetailActivity, "فشل التحميل، تأكد من الانترنت", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private companion object {
        const val MENU_OPEN = 1
        const val MENU_DOWNLOAD = 2
    }

    private fun openPdf(pdf: PdfDocument) {
        lifecycleScope.launch {
            var localPath = repository.getLocalPath(pdf.id)
            if (localPath != null && !repository.isOwnLocalCopy(pdf.id, localPath)) {
                // سطر قديم كيشارك ملف آخر: نمسخوه ونعرضو التحميل من جديد
                repository.deleteOfflineCopy(pdf.id)
                downloadedIds.remove(pdf.id)
                render()
                localPath = null
            }
            if (localPath != null && !repository.isRealPdf(localPath)) {
                // نسخة محملة بالغلط (صفحة ويب محفوظة كـ PDF): نمسحوها ونفتحو الرابط
                repository.deleteOfflineCopy(pdf.id)
                downloadedIds.remove(pdf.id)
                render()
                localPath = null
            }
            if (pdf.linkOnly && localPath == null) {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(pdf.storageUrl)))
                } catch (_: Exception) {
                    Toast.makeText(this@SubjectDetailActivity, "تعذر فتح الرابط", Toast.LENGTH_SHORT).show()
                }
                return@launch
            }
            // بلا إعلان قبل المحتوى (سياسة Google Play): الملف كيتحل مباشرة
            val intent = Intent(this@SubjectDetailActivity, PdfViewerActivity::class.java)
            intent.putExtra("title", pdf.title)
            intent.putExtra("pdfId", pdf.id)
            intent.putExtra("subjectId", pdf.subjectId)
            if (localPath != null) {
                intent.putExtra("localPath", localPath)
            } else {
                intent.putExtra("remoteUrl", pdf.storageUrl)
            }
            startActivity(intent)
        }
    }
}
