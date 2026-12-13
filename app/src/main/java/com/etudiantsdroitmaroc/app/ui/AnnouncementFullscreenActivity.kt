package com.etudiantsdroitmaroc.app.ui

import android.content.Intent
import android.graphics.Color
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.AppAnnouncement
import com.etudiantsdroitmaroc.app.data.remote.AnnouncementRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityAnnouncementFullscreenBinding
import com.etudiantsdroitmaroc.app.ui.videos.VideoPlayerActivity
import com.etudiantsdroitmaroc.app.utils.AdCreative
import com.etudiantsdroitmaroc.app.utils.AnnouncementManager
import kotlinx.coroutines.launch

/**
 * الإعلان بحال إعلان مكافأة (rewarded): شاشة كاملة، ماشي كارط داخل الصفحة.
 *
 * - الإبداع كيعمّر الشاشة: فيديو mp4، ولا قالب HTML5 (بحال فيديو)، ولا صفحة HTML من اللوحة، ولا صورة.
 * - الفيديو كيبدا بوحدو بلا صوت، وأول ضغطة كتشعل الصوت.
 * - الزر الذهبي وعلامة "إعلان" كيبقاو ظاهرين من الأول حتى الآخر.
 * - العد التنازلي 5 ثواني حقيقية، ومن بعد كيبان زر الإغلاق. زر الرجوع كيسد فاي وقت.
 * - إلا ما تحملش الإبداع (فيديو/HTML)، الشاشة كتسد بوحدها والمنتدى كيبقى خدام.
 * - سطر المكافأة: إلا كان فارغ كيبقى "شاهد" بوحدها (عمرها ما كتولي "اربح").
 */
class AnnouncementFullscreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnnouncementFullscreenBinding

    private var creativeKind = KIND_NONE
    private var creativeReady = false
    private var creativeUnmuted = false
    private var videoLoaded = false
    private var player: MediaPlayer? = null
    private var countdown: CountDownTimer? = null
    private var closed = false
    private var updatedAt = 0L
    private var fallbackImageUrl = ""

    private val watchdog = Handler(Looper.getMainLooper())
    private val closeIfStuck = Runnable {
        if (!creativeReady && !closed) dismiss()   // الإبداع ما تحملش: ما كنحبسوش المنتدى
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnnouncementFullscreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // الإبداع كيدخل تحت شريط الحالة
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, binding.root).isAppearanceLightStatusBars = false
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.topBar.updatePadding(top = bars.top + dp(14))
            binding.bottomBlock.updatePadding(bottom = bars.bottom + dp(20))
            insets
        }

        val type = intent.getStringExtra("type") ?: "promo"
        val title = intent.getStringExtra("title") ?: ""
        val message = intent.getStringExtra("message") ?: ""
        fallbackImageUrl = intent.getStringExtra("imageUrl") ?: ""
        val linkUrl = intent.getStringExtra("linkUrl") ?: ""
        val buttonText = intent.getStringExtra("buttonText") ?: ""
        val rewardText = intent.getStringExtra("rewardText") ?: ""
        val videoUrl = intent.getStringExtra("videoUrl") ?: ""
        val hasHtml = intent.getBooleanExtra("hasHtml", false)
        updatedAt = intent.getLongExtra("updatedAt", 0L)
        val ytId = youtubeId(videoUrl)
        if (fallbackImageUrl.isBlank() && ytId != null) {
            fallbackImageUrl = "https://img.youtube.com/vi/$ytId/hqdefault.jpg"
        }

        binding.tvBadge.text = if (type == "update") "🚀 تحديث جديد" else getString(R.string.ad_tag)
        binding.btnClose.setOnClickListener { dismiss() }
        // زر الرجوع كيسد فاي وقت، حتى قبل ما يسالي العد
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = dismiss()
        })

        bindTexts(title, message, rewardText, linkUrl, buttonText, videoUrl)
        startCountdown()

        // الترتيب: فيديو حقيقي أولا، ومن بعد قالب HTML، وإلا صفحة HTML، وإلا الصورة
        when {
            isDirectVideo(videoUrl) -> showVideoFullscreen(videoUrl)
            hasHtml -> loadCreativeOrPage()
            else -> showImageCreative()
        }
    }

    // ---------------------------------------------------------------- النصوص

    private fun bindTexts(
        title: String, message: String, rewardText: String,
        linkUrl: String, buttonText: String, videoUrl: String
    ) {
        binding.tvTitle.text = title
        binding.tvTitle.visibility = if (title.isBlank()) View.GONE else View.VISIBLE
        binding.tvMessage.text = message
        binding.tvMessage.visibility = if (message.isBlank()) View.GONE else View.VISIBLE

        // سطر المكافأة: فارغ = "شاهد" بوحدها
        val reward = rewardText.trim()
        binding.tvReward.text =
            if (reward.isBlank()) getString(R.string.ad_reward_watch)
            else getString(R.string.ad_reward_line, reward)

        // الزر الذهبي: كيبان غير إلا كان شي حاجة تتحل
        val target = linkUrl.trim()
        val label = buttonText.trim()
        val ytId = youtubeId(videoUrl)
        when {
            target.isNotEmpty() -> {
                showCta(label.ifBlank { getString(R.string.ad_cta_default) }) {
                    openExternal(Uri.parse(target))
                }
            }
            ytId != null -> {
                // يوتيوب: كيتحل فمشغل التطبيق
                showCta(label.ifBlank { "شاهد الفيديو" }) {
                    startActivity(
                        Intent(this, VideoPlayerActivity::class.java)
                            .putExtra("title", title)
                            .putExtra("description", message)
                            .putExtra("youtubeId", videoUrl)
                    )
                }
            }
            videoUrl.isNotBlank() && !isDirectVideo(videoUrl) -> {
                // فيسبوك/إنستغرام/أي رابط آخر: كيتحل برا
                showCta(label.ifBlank { "شاهد الفيديو" }) { openExternal(Uri.parse(videoUrl)) }
            }
            else -> binding.btnAction.visibility = View.GONE
        }
    }

    private fun showCta(label: String, onClick: () -> Unit) {
        binding.btnAction.visibility = View.VISIBLE
        binding.btnAction.text = label
        binding.btnAction.setOnClickListener { onClick() }
    }

    // ---------------------------------------------------------------- العد التنازلي

    private fun startCountdown() {
        binding.btnClose.visibility = View.GONE
        binding.tvCountdown.visibility = View.VISIBLE
        binding.tvCountdown.text = getString(R.string.ad_closes_in, CLOSE_AFTER_SEC)
        countdown = object : CountDownTimer(CLOSE_AFTER_SEC * 1000L, 200L) {
            override fun onTick(msUntilFinished: Long) {
                val left = ((msUntilFinished + 999) / 1000).toInt().coerceAtLeast(1)
                binding.tvCountdown.text = getString(R.string.ad_closes_in, left)
            }

            override fun onFinish() {
                binding.tvCountdown.visibility = View.GONE
                binding.btnClose.visibility = View.VISIBLE
                binding.btnClose.alpha = 0f
                binding.btnClose.animate().alpha(1f).setDuration(180L).start()
            }
        }.start()
    }

    // ---------------------------------------------------------------- الإبداع

    /** صورة الإعلان كإبداع كامل الشاشة (التصميم العادي) */
    private fun showImageCreative() {
        creativeKind = KIND_IMAGE
        creativeReady = true          // النصوص والزر هوما الإبداع، ما كنقفلوش الشاشة
        binding.adCreativeTap.visibility = View.GONE
        if (fallbackImageUrl.isBlank()) return
        Glide.with(this).load(fallbackImageUrl).centerCrop().into(binding.ivCreative)
    }

    /** فيديو mp4: كيعمّر الشاشة، بوحدو بلا صوت، والضغطة كتشعل الصوت */
    private fun showVideoFullscreen(url: String) {
        creativeKind = KIND_VIDEO
        binding.videoView.visibility = View.VISIBLE
        binding.adCreativeTap.visibility = View.VISIBLE
        binding.adCreativeTap.setOnClickListener { unmuteVideo() }

        binding.videoView.setOnPreparedListener { mp ->
            player = mp
            mp.isLooping = true
            mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
            mp.setVolume(0f, 0f)
            binding.videoView.start()
            videoLoaded = true
            creativeReady = true
            showSoundHint()
        }
        binding.videoView.setOnErrorListener { _, _, _ ->
            // الفيديو ما قدرش يتشغل: إلا كانة صورة كنعرضوها، وإلا الشاشة كتسد بوحدها
            binding.videoView.visibility = View.GONE
            binding.adCreativeTap.visibility = View.GONE
            binding.tvSoundHint.visibility = View.GONE
            videoLoaded = false
            if (fallbackImageUrl.isNotBlank()) {
                creativeKind = KIND_IMAGE
                creativeReady = true
                Glide.with(this).load(fallbackImageUrl).centerCrop().into(binding.ivCreative)
            } else {
                dismiss()
            }
            true
        }

        watchdog.postDelayed(closeIfStuck, STUCK_MS)
        binding.videoView.setVideoURI(Uri.parse(url))
    }

    /** قالب HTML5 (بحال فيديو) ولا صفحة HTML كاملة: كنعرفو من اللوحة */
    private fun loadCreativeOrPage() {
        lifecycleScope.launch {
            val ann = AnnouncementRepository.getCurrentAnnouncement()
            val html = ann?.htmlContent.orEmpty()
            when {
                ann != null && AdCreative.isCreative(ann) -> showCreativeWeb(ann)
                html.isNotBlank() -> showHtmlPage(html)
                else -> showImageCreative()
            }
        }
    }

    /** القالب: كتبدا بوحدها بلا صوت، الضغطة كتشعل الصوت. النصوص والزر ديال الشاشة ماشي داخل الـ HTML */
    private fun showCreativeWeb(ann: AppAnnouncement) {
        creativeKind = KIND_CREATIVE
        val web = binding.adCreativeWeb
        web.visibility = View.VISIBLE
        web.setBackgroundColor(Color.parseColor("#0A1F3D"))
        web.settings.apply {
            javaScriptEnabled = true          // غير للقالب ديالنا: باش يشعل الصوت ويتوقف
            mediaPlaybackRequiresUserGesture = false
            domStorageEnabled = false
            allowFileAccess = false
            allowContentAccess = false
            cacheMode = WebSettings.LOAD_NO_CACHE
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                // النصوص داخل القالب كتخبى: العنوان والنص والزر ديال الشاشة هوما اللي كيبانو
                view.evaluateJavascript(
                    "(function(){var c=document.querySelector('.content');if(c)c.style.display='none';})();" +
                        "window.__adStart&&window.__adStart();",
                    null
                )
                creativeReady = true
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) dismiss()
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                openExternal(request.url)   // الروابط كتحل برا، الـ WebView ما كيتنقلش
                return true
            }
        }

        binding.adCreativeTap.visibility = View.VISIBLE
        binding.adCreativeTap.setOnClickListener { unmuteCreative() }
        showSoundHint()
        watchdog.postDelayed(closeIfStuck, STUCK_MS)

        web.loadDataWithBaseURL(
            "https://amiri41.github.io/",
            AdCreative.build(this, ann),
            "text/html",
            "utf-8",
            null
        )
    }

    /** صفحة HTML كاملة كتبها الأدمن: كتعمّر الشاشة، وفوقها غير علامة إعلان والعد/الإغلاق */
    private fun showHtmlPage(html: String) {
        creativeKind = KIND_PAGE
        val wv = binding.webView
        wv.settings.javaScriptEnabled = false          // HTML+CSS فقط
        wv.settings.allowFileAccess = false
        wv.settings.allowContentAccess = false
        wv.settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        wv.setBackgroundColor(Color.parseColor("#0A1F3D"))
        wv.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                creativeReady = true
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) dismiss()
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                openExternal(request.url)
                return true
            }
        }
        binding.adCreativeTap.visibility = View.GONE
        // صفحة كاملة من اللوحة: ما كنزيدوش فوقها غير علامة إعلان والعد/الإغلاق
        binding.bottomBlock.visibility = View.GONE
        watchdog.postDelayed(closeIfStuck, STUCK_MS)
        wv.loadDataWithBaseURL("https://amiri41.github.io/", html, "text/html", "utf-8", null)
        wv.visibility = View.VISIBLE
    }

    private fun showSoundHint() {
        if (creativeUnmuted) return
        binding.tvSoundHint.visibility = View.VISIBLE
    }

    private fun unmuteVideo() {
        if (!videoLoaded || creativeUnmuted) return
        creativeUnmuted = true
        player?.setVolume(1f, 1f)
        binding.tvSoundHint.visibility = View.GONE
    }

    private fun unmuteCreative() {
        if (creativeUnmuted) return
        creativeUnmuted = true
        binding.adCreativeWeb.evaluateJavascript("window.__adUnmute&&window.__adUnmute()", null)
        binding.tvSoundHint.visibility = View.GONE
    }

    // ---------------------------------------------------------------- الإغلاق

    /** زر الإغلاق، زر الرجوع، ولا فشل الإبداع: تسد الشاشة وكتسجل الإغلاق فهاد الجلسة */
    private fun dismiss() {
        if (closed) return
        closed = true
        AnnouncementManager.markDismissed(updatedAt)
        finish()
    }

    override fun onPause() {
        super.onPause()
        if (videoLoaded) {
            player?.setVolume(0f, 0f)
            binding.videoView.pause()
        }
        if (creativeKind == KIND_CREATIVE) {
            binding.adCreativeWeb.evaluateJavascript("window.__adPause&&window.__adPause()", null)
            binding.adCreativeWeb.onPause()
        }
        if (creativeKind == KIND_PAGE) binding.webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (videoLoaded && binding.videoView.visibility == View.VISIBLE) {
            binding.videoView.start()
            val v = if (creativeUnmuted) 1f else 0f
            player?.setVolume(v, v)
        }
        if (creativeKind == KIND_CREATIVE) {
            binding.adCreativeWeb.onResume()
            binding.adCreativeWeb.evaluateJavascript("window.__adResume&&window.__adResume()", null)
        }
        if (creativeKind == KIND_PAGE) binding.webView.onResume()
    }

    override fun onDestroy() {
        countdown?.cancel()
        countdown = null
        watchdog.removeCallbacks(closeIfStuck)
        if (videoLoaded) {
            player?.setVolume(0f, 0f)
            binding.videoView.stopPlayback()
            player = null
            videoLoaded = false
        }
        if (creativeKind == KIND_CREATIVE) {
            binding.adCreativeWeb.evaluateJavascript("window.__adMute&&window.__adMute()", null)
            binding.adCreativeWeb.loadUrl("about:blank")
            binding.adCreativeWeb.destroy()
        }
        super.onDestroy()
    }

    // ---------------------------------------------------------------- مساعدين

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun youtubeId(url: String): String? = YT_REGEX.find(url)?.groupValues?.get(1)

    private fun isDirectVideo(url: String): Boolean {
        val path = url.substringBefore('?').lowercase()
        return url.startsWith("https://") && (path.endsWith(".mp4") || path.endsWith(".webm") ||
            path.endsWith(".3gp") || path.endsWith(".m3u8"))
    }

    /** كنفتحو غير http/https/mailto/tel، وبلا crash إلا ما كاين حتى تطبيق */
    private fun openExternal(uri: Uri) {
        val scheme = uri.scheme?.lowercase()
        if (scheme !in listOf("https", "http", "mailto", "tel")) return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: Exception) {
        }
    }

    private companion object {
        const val CLOSE_AFTER_SEC = 5
        const val STUCK_MS = 7000L
        const val KIND_NONE = 0
        const val KIND_IMAGE = 1
        const val KIND_VIDEO = 2
        const val KIND_CREATIVE = 3
        const val KIND_PAGE = 4
        val YT_REGEX = Regex("""(?:youtube\.com/(?:watch\?v=|embed/|shorts/|live/)|youtu\.be/)([A-Za-z0-9_-]{11})""")
    }
}
