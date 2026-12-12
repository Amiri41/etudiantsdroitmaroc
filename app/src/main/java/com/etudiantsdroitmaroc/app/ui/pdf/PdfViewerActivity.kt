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
    private var renderer: PdfRenderer? = null
    private var descriptor: ParcelFileDescriptor? = null
    private val executor = Executors.newSingleThreadExecutor()
    private val renderDispatcher = executor.asCoroutineDispatcher()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPdfViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title = intent.getStringExtra("title") ?: ""
        binding.toolbar.setNavigationOnClickListener {
            com.etudiantsdroitmaroc.app.utils.AdManager.showInterstitialIfReady(this) { finish() }
        }

        val localPath = intent.getStringExtra("localPath")
        val remoteUrl = intent.getStringExtra("remoteUrl")

        // زر التحميل: كيبان غير ملي الملف مازال ما تحملش، وكيدوز بإعلان مكافأة (اختياري من المستخدم)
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
        downloadItem.isVisible = remoteUrl != null && !pdfId.isNullOrEmpty()
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_download && remoteUrl != null && !pdfId.isNullOrEmpty()) {
                confirmDownload(
                    PdfDocument(
                        id = pdfId,
                        subjectId = intent.getStringExtra("subjectId") ?: "",
                        title = intent.getStringExtra("title") ?: "",
                        storageUrl = remoteUrl
                    ),
                    downloadItem
                )
                true
            } else false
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

    private fun confirmDownload(pdf: PdfDocument, item: android.view.MenuItem) {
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

    private fun doDownload(pdf: PdfDocument, item: android.view.MenuItem) {
        lifecycleScope.launch {
            Toast.makeText(this@PdfViewerActivity, "جاري التحميل…", Toast.LENGTH_SHORT).show()
            val result = PdfRepository(applicationContext).downloadForOffline(pdf)
            if (result.isSuccess) {
                item.isVisible = false
                Toast.makeText(this@PdfViewerActivity, "تم التحميل ✅", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@PdfViewerActivity, "فشل التحميل، تأكد من الانترنت", Toast.LENGTH_SHORT).show()
            }
        }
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

    /** ملف مؤقت لكل رابط: ملي كيتحمل مرة، فتح نفس الكتاب مرة أخرى كيكون فوري */
    private fun cachedFileFor(url: String): File {
        val dir = File(cacheDir, "remote_pdfs")
        if (!dir.exists()) dir.mkdirs()
        val name = java.security.MessageDigest.getInstance("SHA-1")
            .digest(url.toByteArray()).joinToString("") { "%02x".format(it) }
        return File(dir, "$name.pdf")
    }

    /** كنخلي غير آخر ~300 ميغا من الملفات المؤقتة، ونمسحو الأقدم */
    private fun trimCache(keep: File) {
        val dir = keep.parentFile ?: return
        val files = dir.listFiles()?.filter { it != keep }?.sortedBy { it.lastModified() } ?: return
        var total = files.sumOf { it.length() } + keep.length()
        val limit = 300L * 1024 * 1024
        for (f in files) {
            if (total <= limit) break
            total -= f.length()
            f.delete()
        }
    }

    private fun loadRemotePdf(url: String) {
        lifecycleScope.launch {
            try {
                val cached = cachedFileFor(url)
                val hit = withContext(Dispatchers.IO) {
                    cached.exists() && cached.length() > 0 && PdfRepository(applicationContext).isRealPdf(cached.absolutePath)
                }
                if (hit) {
                    cached.setLastModified(System.currentTimeMillis())
                    binding.tvDownloadProgress.visibility = View.GONE
                    openFile(cached)
                    return@launch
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
                    trimCache(cached)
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
}
