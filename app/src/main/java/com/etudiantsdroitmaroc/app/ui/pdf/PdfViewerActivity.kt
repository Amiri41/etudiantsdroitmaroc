package com.etudiantsdroitmaroc.app.ui.pdf

import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.PdfDocument
import com.etudiantsdroitmaroc.app.data.remote.PdfRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityPdfViewerBinding
import com.etudiantsdroitmaroc.app.ui.common.AppDialog
import com.etudiantsdroitmaroc.app.utils.AdManager
import com.etudiantsdroitmaroc.app.utils.PdfExport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.Executors

class PdfViewerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPdfViewerBinding
    private var pendingAction: (() -> Unit)? = null
    private var renderer: PdfRenderer? = null
    private var descriptor: ParcelFileDescriptor? = null
    private val executor = Executors.newSingleThreadExecutor()
    private val renderDispatcher = executor.asCoroutineDispatcher()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPdfViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title = intent.getStringExtra("title") ?: ""
        // كنجهزو الإعلان البيني قبل الخروج باش يكون واجد (بلا ما نطلبوه فكل ملف كيتفتح)
        com.etudiantsdroitmaroc.app.utils.PeriodicAdManager.prepareForContentExit(this)
        // الخروج من الملف كيدوز من مسار واحد: زر الرجوع فالشريط + زر/إيماءة الرجوع ديال النظام.
        // قبل، الشاشة ما كانتش كتنادي الإعلان البيني أصلا، حتى الخروج من ملف ما كانش كيتحسب.
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                isEnabled = false
                com.etudiantsdroitmaroc.app.utils.AdManager.showInterstitialIfReady(this@PdfViewerActivity) { finish() }
            }
        })
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val localPath = intent.getStringExtra("localPath")
        val remoteUrl = intent.getStringExtra("remoteUrl")

        // زر التحميل: كيبان إلا كان عندنا معرف الملف، وكيفتح اختيار البلاصة قبل أي إعلان
        val pdfId = intent.getStringExtra("pdfId")

        // نسجلو الملف فـ "آخر ما تصفحتي" فالرئيسية
        com.etudiantsdroitmaroc.app.utils.RecentStore.record(
            this,
            com.etudiantsdroitmaroc.app.utils.RecentItem(
                id = pdfId.orEmpty(),
                title = intent.getStringExtra("title") ?: "",
                type = "pdf",
                subjectId = intent.getStringExtra("subjectId") ?: "",
                localPath = intent.getStringExtra("localPath") ?: "",
                remoteUrl = intent.getStringExtra("remoteUrl") ?: ""
            )
        )
        binding.toolbar.inflateMenu(R.menu.menu_pdf_viewer)
        val downloadItem = binding.toolbar.menu.findItem(R.id.action_download)
        downloadItem.icon?.mutate()?.setTint(android.graphics.Color.WHITE)
        // زر واحد «تحميل PDF»: الاختيار ديال البلاصة كيبان قبل أي إعلان.
        // «داخل التطبيق» كيقدر يكون بمكافأة إعلان، و«فملفات التليفون» بلا إعلان —
        // حيت الملف اللي كيخرج من التطبيق قابل للمشاركة، وما ينفعش يكون مكافأة (شرط AdMob).
        downloadItem.isVisible = !pdfId.isNullOrEmpty()
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId != R.id.action_download || pdfId.isNullOrEmpty()) return@setOnMenuItemClickListener false
            val doc = PdfDocument(
                id = pdfId,
                subjectId = intent.getStringExtra("subjectId") ?: "",
                title = intent.getStringExtra("title") ?: "",
                storageUrl = remoteUrl.orEmpty()
            )
            showDestinationPicker(doc, downloadItem)
            true
        }

        if (localPath != null) {
            // مسار أوفلاين - كيتفتح مباشرة من الهاتف بلا انترنت
            openFile(File(localPath))
        } else if (remoteUrl != null) {
            // مسار أونلاين - كيتحمل مؤقتا فالذاكرة باش يتقرا
            loadRemotePdf(remoteUrl)
        } else {
            Toast.makeText(this, "تعذر فتح الملف", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    /** فين يحفظ: داخل التطبيق (بلا أنترنت) ولا فملفات التليفون. الاختيار قبل أي إعلان. */
    private fun showDestinationPicker(pdf: PdfDocument, item: android.view.MenuItem) {
        AppDialog.Builder(this)
            .setTitle("تحميل PDF")
            .setMessage("فين بغيتي تحفظو؟\n• داخل التطبيق: كيبقى فالويو ويقرا بلا أنترنت، وممكن يتطلب إعلان قصير.\n• فملفات التليفون: كيتحفظ فمجلد Download وتلقاه من تطبيق الملفات، بلا إعلان.")
            .setPositiveButton("داخل التطبيق") { _, _ ->
                if (pdf.storageUrl.isBlank()) {
                    // ديجا محمّل داخل التطبيق: ما كاينش إعلان، كنأكدو غير بلي الملف كاين
                    doDownload(pdf, item)
                } else {
                    confirmDownload(pdf, item)
                }
            }
            .setNegativeButton("فملفات التليفون") { _, _ -> doExport(pdf) }
            .show()
    }

    private fun confirmDownload(pdf: PdfDocument, item: android.view.MenuItem) {
        // لوحة التحكم: الإعلان بمكافأة يقدر يتوقف، ولا يبدا غير من بعد عدد تحميلات
        if (!com.etudiantsdroitmaroc.app.utils.AdsConfig.shouldOfferRewarded(this)) { doDownload(pdf, item); return }
        AppDialog.Builder(this)
            .setTitle("تحميل الملف")
            .setMessage("شوف إعلان قصير باش تحمل هاد الملف وتقدر تقراه بلا أنترنت")
            .setPositiveButton("شوف الإعلان وحمل") { _, _ ->
                AdManager.showRewarded(
                    this,
                    onReward = { doDownload(pdf, item) },
                    onUnavailable = { doDownload(pdf, item) }   // إلا ما كاين حتى إعلان، ما كنبلوكيوش المستخدم
                )
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    /** تحميل للقراءة بلا أنترنت داخل التطبيق فقط (مكافأة إعلان اختيارية) */
    private fun doDownload(pdf: PdfDocument, item: android.view.MenuItem?) {
        withStoragePermissionIfNeeded { runDownload(pdf, item) }
    }

    /** حفظ نسخة فمجلد Downloads باش المستعمل يلقاها من تطبيق الملفات. بلا إعلان. */
    private fun doExport(pdf: PdfDocument) {
        withStoragePermissionIfNeeded { runExport(pdf) }
    }

    private fun withStoragePermissionIfNeeded(action: () -> Unit) {
        // قبل أندرويد 10، الكتابة فمجلد Downloads العمومي كتحتاج إذن التخزين
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            pendingAction = action
            androidx.core.app.ActivityCompat.requestPermissions(
                this, arrayOf(android.Manifest.permission.WRITE_EXTERNAL_STORAGE), REQ_WRITE_STORAGE
            )
            return
        }
        action()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQ_WRITE_STORAGE) return
        val action = pendingAction
        pendingAction = null
        if (action == null) return
        if (grantResults.firstOrNull() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            action()
        } else {
            Toast.makeText(this, "بلا إذن التخزين ما نقدروش نحفظو الملف فالهاتف", Toast.LENGTH_LONG).show()
        }
    }

    /** الملف المحلي: النسخة اللي فالذاكرة الخاصة إلا كانت، وإلا كنحملو من الرابط */
    private suspend fun localPdfPath(pdf: PdfDocument): String? {
        val repo = PdfRepository(applicationContext)
        repo.getLocalPath(pdf.id)?.takeIf { p -> File(p).let { it.exists() && it.length() > 0 } }
            ?.let { return it }
        if (pdf.storageUrl.isBlank()) return null
        return repo.downloadForOffline(pdf).getOrNull()
    }

    private fun runDownload(pdf: PdfDocument, item: android.view.MenuItem?) {
        lifecycleScope.launch {
            Toast.makeText(this@PdfViewerActivity, "جاري التحميل…", Toast.LENGTH_SHORT).show()
            val path = localPdfPath(pdf)
            if (path == null) {
                Toast.makeText(this@PdfViewerActivity, "فشل التحميل، تأكد من الانترنت", Toast.LENGTH_SHORT).show()
            } else {
                item?.isVisible = false
                Toast.makeText(this@PdfViewerActivity, "تم التحميل ✅", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun runExport(pdf: PdfDocument) {
        lifecycleScope.launch {
            Toast.makeText(this@PdfViewerActivity, "جاري الحفظ فالتلفون…", Toast.LENGTH_SHORT).show()
            val path = localPdfPath(pdf)
            if (path == null) {
                Toast.makeText(this@PdfViewerActivity, "فشل الحفظ، تأكد من الانترنت", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val name = PdfExport.fileName(pdf.title, pdf.id)
            val saved = withContext(Dispatchers.IO) {
                PdfExport.saveToDownloads(this@PdfViewerActivity, File(path), name)
            }
            if (saved != null) {
                showSavedDialog(name, saved)
            } else {
                Toast.makeText(
                    this@PdfViewerActivity,
                    "تعذر الحفظ فمجلد Downloads",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showSavedDialog(name: String, uri: android.net.Uri) {
        AppDialog.Builder(this)
            .setTitle("تحفظ الملف")
            .setMessage("لقيتو فـ ${PdfExport.displayLocation(name)}، وتقدر تقراه بلا أنترنت من تطبيق الملفات.")
            .setPositiveButton("فتح") { _, _ ->
                // قبل أندرويد 10 الملف كيتحفظ كـfile://، وهاداك ما كيتشاركش مع تطبيقات أخرى
                if (uri.scheme != "content") {
                    Toast.makeText(this, "الملف كاين فمجلد Download، حلّو من تطبيق الملفات", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                try {
                    val view = android.content.Intent(android.content.Intent.ACTION_VIEW)
                        .setDataAndType(uri, "application/pdf")
                        .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    startActivity(android.content.Intent.createChooser(view, "افتح الملف بـ"))
                } catch (_: Exception) {
                    Toast.makeText(this, "ما لقيناش تطبيق كيقرا PDF", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("تم", null)
            .show()
    }

    private fun openFile(file: File) {
        try {
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val r = PdfRenderer(pfd)
            if (r.pageCount == 0) throw IllegalStateException("empty")
            descriptor = pfd
            renderer = r

            val width = (resources.displayMetrics.widthPixels * 1.5f).toInt().coerceAtMost(1600)
            val adapter = PdfPagesAdapter(r, lifecycleScope, renderDispatcher, width)
            val lm = LinearLayoutManager(this)
            binding.rvPages.layoutManager = lm
            binding.rvPages.adapter = adapter
            binding.rvPages.setItemViewCacheSize(2)
            binding.progress.visibility = View.GONE
            binding.tvPageIndicator.visibility = View.VISIBLE
            binding.tvPageIndicator.text = "1 / ${r.pageCount}"
            binding.rvPages.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    val pos = lm.findFirstVisibleItemPosition()
                    if (pos >= 0) binding.tvPageIndicator.text = "${pos + 1} / ${r.pageCount}"
                }
            })
        } catch (e: Throwable) {
            try { descriptor?.close() } catch (_: Exception) {}
            // الـ viewer الداخلي فشل: نجربو نفتحو الملف بتطبيق PDF خارجي (Drive PDF Viewer، متصفح...)
            try {
                val remote = intent.getStringExtra("remoteUrl")
                if (!remote.isNullOrEmpty() && intent.getStringExtra("localPath") == null) {
                    // رابط خارجي (مثلا أطروحة من Toubkal): كيتحل فالمتصفح
                    startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(remote)))
                    finish()
                    return
                }
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    this, "$packageName.fileprovider", file
                )
                val view = android.content.Intent(android.content.Intent.ACTION_VIEW)
                    .setDataAndType(uri, "application/pdf")
                    .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                startActivity(android.content.Intent.createChooser(view, "افتح الملف بـ"))
            } catch (_: Exception) {
                Toast.makeText(this, "تعذر فتح الملف (${e.javaClass.simpleName})", Toast.LENGTH_LONG).show()
            }
            finish()
        }
    }

    private fun loadRemotePdf(url: String) {
        lifecycleScope.launch {
            try {
                // الملف المؤقت صالح غير 24 ساعة: من بعد كيتحيد وكيتنزل من جديد
                val cached = com.etudiantsdroitmaroc.app.utils.PdfTempCache.fileFor(this@PdfViewerActivity, url)
                val hit = withContext(Dispatchers.IO) {
                    com.etudiantsdroitmaroc.app.utils.PdfTempCache.isFresh(cached) &&
                        PdfRepository(applicationContext).isRealPdf(cached.absolutePath)
                }
                if (hit) {
                    binding.tvDownloadProgress.visibility = View.GONE
                    openFile(cached)
                    return@launch
                }
                withContext(Dispatchers.IO) {
                    if (cached.exists()) cached.delete()
                    com.etudiantsdroitmaroc.app.utils.PdfTempCache.purgeExpired(applicationContext)
                }
                binding.tvDownloadProgress.visibility = View.VISIBLE
                binding.tvDownloadProgress.text = "جاري التحميل…"
                val file = withContext(Dispatchers.IO) {
                    val client = OkHttpClient()
                    val response = client.newCall(Request.Builder().url(url).build()).execute()
                    response.use { resp ->
                        if (!resp.isSuccessful) throw java.io.IOException("HTTP ${resp.code}")
                        val body = resp.body ?: throw java.io.IOException("empty")
                        val total = body.contentLength()
                        val part = File(cached.parentFile, cached.name + ".part")
                        var done = 0L
                        var lastPct = -1
                        body.byteStream().use { input ->
                            part.outputStream().use { output ->
                                val buf = ByteArray(64 * 1024)
                                while (true) {
                                    val n = input.read(buf)
                                    if (n < 0) break
                                    output.write(buf, 0, n)
                                    done += n
                                    val pct = if (total > 0) ((done * 100) / total).toInt() else -1
                                    if (pct != lastPct) {
                                        lastPct = pct
                                        val doneMb = done / (1024 * 1024)
                                        val text = if (total > 0) "جاري التحميل… $pct٪ ($doneMb / ${total / (1024 * 1024)} ميغا)" else "جاري التحميل… $doneMb ميغا"
                                        withContext(Dispatchers.Main) { binding.tvDownloadProgress.text = text }
                                    }
                                }
                            }
                        }
                        if (cached.exists()) cached.delete()
                        if (!part.renameTo(cached)) throw java.io.IOException("rename")
                    }
                    cached.setLastModified(System.currentTimeMillis())
                    com.etudiantsdroitmaroc.app.utils.PdfTempCache.trim(cached)
                    cached
                }
                binding.tvDownloadProgress.visibility = View.GONE
                openFile(file)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Toast.makeText(this@PdfViewerActivity, "تحتاج انترنت باش تفتح هاد الملف", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onDestroy() {
        binding.rvPages.adapter = null
        try { renderer?.close() } catch (_: Exception) {}
        try { descriptor?.close() } catch (_: Exception) {}
        executor.shutdown()
        super.onDestroy()
    }

    private companion object {
        const val REQ_WRITE_STORAGE = 91
    }
}
