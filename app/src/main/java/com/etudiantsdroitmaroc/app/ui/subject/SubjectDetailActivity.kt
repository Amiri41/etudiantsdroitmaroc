package com.etudiantsdroitmaroc.app.ui.subject

import com.etudiantsdroitmaroc.app.utils.AdSettings
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.library.LibraryIndexStore
import com.etudiantsdroitmaroc.app.data.model.PdfDocument
import com.etudiantsdroitmaroc.app.data.model.Subject
import com.etudiantsdroitmaroc.app.data.remote.PdfRepository
import com.etudiantsdroitmaroc.app.databinding.ActivitySubjectDetailBinding
import com.etudiantsdroitmaroc.app.ui.common.ContentCard
import com.etudiantsdroitmaroc.app.ui.pdf.PdfViewerActivity
import com.etudiantsdroitmaroc.app.utils.AdDiag
import com.etudiantsdroitmaroc.app.utils.AdIds
import com.etudiantsdroitmaroc.app.utils.AdManager
import com.etudiantsdroitmaroc.app.utils.ConsentManager
import com.etudiantsdroitmaroc.app.utils.ErrorUtils
import com.etudiantsdroitmaroc.app.utils.NetworkStatus
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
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
    private lateinit var adapter: SubjectFilesAdapter
    private var fileListAd: NativeAd? = null
    private var fileListAdRequested = false
    private val downloadedIds = mutableSetOf<String>()
    private var pdfs: List<PdfDocument> = emptyList()
    private var lastPdfs: List<PdfDocument>? = null
    private var subjectId: String? = null
    private var section: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubjectDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        subjectId = intent.getStringExtra("subjectId")
        com.etudiantsdroitmaroc.app.utils.BannerAdHelper.attach(this, binding.bannerAdContainer, AdSettings.SCREEN_FILES)
        section = intent.getStringExtra("section")
        if (subjectId == null && section == null) {
            finish()
            return
        }
        binding.toolbar.title = intent.getStringExtra("subjectName") ?: intent.getStringExtra("title") ?: ""
        binding.toolbar.setNavigationOnClickListener { finish() }

        repository = PdfRepository(this)
        AdManager.loadRewarded(this)

        adapter = SubjectFilesAdapter(
            onClick = { card -> pdfs.firstOrNull { it.id == card.id }?.let { openPdf(it) } },
            // شارة التحميل ولّات غير مؤشر حالة: الطبة عليها كتحل الملف بحال الطبة على الكارطة.
            // التحميل كيتم من زر التحميل فشاشة قراءة الملف. السبب: الشارة 32dp فوق كارطة كاملة
            // قابلة للطبة، وكانت كتفتح إعلان المكافأة فبلاصة الطبة = كليكات غير مقصودة.
            onStatusClick = { card ->
                pdfs.firstOrNull { it.id == card.id }?.let { openPdf(it) }
            },
            portrait = true
        )
        // شبكة من عمودين، بطاقات عمودية متوسطة الحجم (4:5). سطر الإعلان كياخد العرض كامل.
        val grid = GridLayoutManager(this, 2)
        grid.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int =
                if (adapter.isAdPosition(position)) 2 else 1
        }
        binding.rvPdfs.layoutManager = grid
        binding.rvPdfs.adapter = adapter

        // إعلان أصلي واحد مضغوط بين الملفات: كيتطلب غير إلا رجع النت
        NetworkStatus.online.observe(this) { online ->
            if (online == true) maybeLoadFileListAd()
        }

        load()
    }

    private fun load() {
        lifecycleScope.launch {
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
                return@launch
            }

            // 2) احتياط فقط: ماكانش الفهرس نهائيا (تثبيت جديد بلا انترنت)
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
                if (!shown) Toast.makeText(this@SubjectDetailActivity, ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun show(list: List<PdfDocument>) {
        if (list == lastPdfs) return
        lastPdfs = list
        pdfs = list
        downloadedIds.clear()
        list.forEach { if (repository.isDownloaded(it.id)) downloadedIds.add(it.id) }
        render()
        binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        maybeLoadFileListAd()
    }

    /**
     * إعلان أصلي (Native advanced) واحد، مضغوط، فوسط لائحة الملفات.
     * كيطلب غير مرة وحدة فهاد الشاشة؛ إلا ما كانش النت ولا ما كايناش الموافقة ولا ما رجعش إعلان،
     * ما كيتزاد حتى شي سطر فالشبكة (المحتوى ما كيتحركش).
     */
    private fun maybeLoadFileListAd() {
        if (fileListAdRequested || fileListAd != null) return
        if (pdfs.size <= 4) return
        if (NetworkStatus.online.value == false) return
        if (!ConsentManager.canRequestAds(this)) return
        fileListAdRequested = true

        val loader = AdLoader.Builder(this, AdIds.FILE_LIST_NATIVE)
            .forNativeAd { nativeAd ->
                if (isFinishing || isDestroyed) {
                    nativeAd.destroy()
                    return@forNativeAd
                }
                fileListAd = nativeAd
                adapter.setAd(nativeAd, 4)
                AdDiag.log(this, "ad_ok", "native_file_list")
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    AdDiag.log(this@SubjectDetailActivity, "ad_fail", "native_file_list", error.code, error.message)
                }
            })
            .build()
        loader.loadAd(AdRequest.Builder().build())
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
            .toObjects<Subject>()
            .filter { it.active }
            .sortedWith(compareBy({ order[it.section] ?: 0 }, { it.orderIndex }))
        return coroutineScope {
            subjects.map { s -> async { repository.getPdfsForSubject(s.id, source) } }.awaitAll().flatten()
        }
    }

    /** الحجم كيبان فالبطاقة غير للملفات الكبار (5 ميغا وفوق) باش المستخدم يعرف شحال غيتحمل */
    private fun withSize(p: PdfDocument): String {
        val mb = p.fileSizeKb / 1024
        if (mb < 5) return p.description
        val size = "الحجم: $mb ميغا"
        return if (p.description.isBlank()) size else p.description + "\n" + size
    }

    private fun render() {
        adapter.submit(pdfs.map { p ->
            ContentCard(
                id = p.id,
                title = p.title,
                description = withSize(p),
                imageUrl = p.coverImageUrl,
                placeholderRes = R.drawable.ic_pdf,
                downloaded = downloadedIds.contains(p.id)
            )
        })
    }

    override fun onDestroy() {
        adapter.releaseAd()
        fileListAd = null
        super.onDestroy()
    }

    private fun downloadPdf(pdf: PdfDocument) {
        if (pdf.linkOnly) { openPdf(pdf); return }
        // من اللوحة: الإعلان مطفي ولا المستخدم مازال قبل الحد → تحميل دغيا
        if (!com.etudiantsdroitmaroc.app.utils.AdSettings.shouldOfferRewarded(this)) { doDownloadPdf(pdf); return }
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
        com.etudiantsdroitmaroc.app.utils.AdSettings.noteDownload(this)
        lifecycleScope.launch {
            Toast.makeText(this@SubjectDetailActivity, "جاري التحميل…", Toast.LENGTH_SHORT).show()
            val result = repository.downloadForOffline(pdf)
            if (result.isSuccess) {
                downloadedIds.add(pdf.id)
                render()
                Toast.makeText(this@SubjectDetailActivity, "تم التحميل ✅", Toast.LENGTH_SHORT).show()
                com.etudiantsdroitmaroc.app.utils.ReviewHelper.recordPositiveAction(this@SubjectDetailActivity)
            } else {
                Toast.makeText(this@SubjectDetailActivity, "فشل التحميل، تأكد من الانترنت", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openPdf(pdf: PdfDocument) {
        lifecycleScope.launch {
            var localPath = repository.getLocalPath(pdf.id)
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
