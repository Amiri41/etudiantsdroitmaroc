package com.etudiantsdroitmaroc.app.ui

import android.content.Intent
import android.graphics.Color
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.MediaController
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.remote.AnnouncementRepository
import com.etudiantsdroitmaroc.app.utils.AdCreative
import com.etudiantsdroitmaroc.app.databinding.ActivityAnnouncementFullscreenBinding
import com.etudiantsdroitmaroc.app.ui.videos.VideoPlayerActivity
import kotlinx.coroutines.launch

/**
 * إعلان بشاشة كاملة. أشكال:
 * 1) تصميم جاهز: صورة مدورة + عنوان + نص + زر (من حقول لوحة الأدمن)
 * 2) فيديو: يوتيوب (كيفتح مشغل التطبيق) أو mp4 مباشر (كيشتغل داخل الإعلان)
 * 3) HTML+CSS من لوحة الأدمن (JavaScript معطل): إلا كان htmlContent موجود
 * دايما كاينة علامة "إعلان" وزر إغلاق واضح.
 */
class AnnouncementFullscreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnnouncementFullscreenBinding

    // الإعلان بحال فيديو (قالب HTML5): كتبدا بوحدها بلا صوت، والضغطة كتشعل الصوت
    private var creativeLoaded = false
    private var creativeUnmuted = false

    // فيديو حقيقي فالكارط: كيتلعب بوحدو بلا صوت، والضغطة كتشعل الصوت
    private var videoLoaded = false
    private var videoUnmuted = false
    private var cardPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnnouncementFullscreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val type = intent.getStringExtra("type") ?: "promo"
        val title = intent.getStringExtra("title") ?: ""
        val message = intent.getStringExtra("message") ?: ""
        val imageUrl = intent.getStringExtra("imageUrl") ?: ""
        val linkUrl = intent.getStringExtra("linkUrl") ?: ""
        val buttonText = intent.getStringExtra("buttonText") ?: ""
        val videoUrl = intent.getStringExtra("videoUrl") ?: ""
        val hasHtml = intent.getBooleanExtra("hasHtml", false)

        binding.tvBadge.text = if (type == "update") "🚀 تحديث جديد" else "إعلان"
        binding.btnClose.setOnClickListener { finish() }

        bindNative(title, message, imageUrl, linkUrl, buttonText, videoUrl)

        // الترتيب: فيديو حقيقي أولا، ومن بعد قالب HTML، وإلا التصميم العادي
        if (isDirectVideo(videoUrl)) {
            showVideoCard(videoUrl)
        } else if (hasHtml) {
            // نخبيو التصميم الجاهز حتى نعرفو واش هاد الإعلان قالب كارط ولا صفحة HTML كاملة
            binding.scrollNative.visibility = View.INVISIBLE
            lifecycleScope.launch {
                val ann = AnnouncementRepository.getCurrentAnnouncement()
                val html = ann?.htmlContent.orEmpty()
                if (ann != null && AdCreative.isCreative(ann)) {
                    binding.scrollNative.visibility = View.VISIBLE
                    showCreative(ann)
                } else if (html.isNotBlank()) {
                    showHtml(html)
                } else {
                    binding.scrollNative.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun bindNative(
        title: String, message: String, imageUrl: String,
        linkUrl: String, buttonText: String, videoUrl: String
    ) {
        binding.tvTitle.text = title
        binding.tvMessage.text = message
        binding.tvTitle.visibility = if (title.isBlank()) View.GONE else View.VISIBLE
        binding.tvMessage.visibility = if (message.isBlank()) View.GONE else View.VISIBLE

        var targetLink = linkUrl
        var label = buttonText
        val ytId = youtubeId(videoUrl)

        when {
            ytId != null -> {
                // يوتيوب: صورة مصغرة + زر تشغيل، والضغط كيفتح مشغل التطبيق
                showMedia(imageUrl.ifBlank { "https://img.youtube.com/vi/$ytId/hqdefault.jpg" }, video = true)
                binding.mediaFrame.setOnClickListener {
                    startActivity(
                        Intent(this, VideoPlayerActivity::class.java)
                            .putExtra("title", binding.tvTitle.text.toString())
                            .putExtra("description", binding.tvMessage.text.toString())
                            .putExtra("youtubeId", videoUrl)
                    )
                }
            }
            isDirectVideo(videoUrl) -> {
                showMedia(imageUrl, video = true)
                binding.mediaFrame.setOnClickListener { playInline(videoUrl) }
            }
            else -> {
                if (imageUrl.isNotEmpty()) showMedia(imageUrl, video = false)
                // فيسبوك/إنستغرام/أي رابط آخر: كيتحل برا عبر الزر
                if (videoUrl.isNotBlank() && targetLink.isBlank()) {
                    targetLink = videoUrl
                    if (label.isBlank()) label = "شاهد الفيديو"
                }
            }
        }

        if (targetLink.isNotEmpty()) {
            binding.btnAction.visibility = View.VISIBLE
            if (label.isNotBlank()) binding.btnAction.text = label
            binding.btnAction.setOnClickListener { openExternal(Uri.parse(targetLink)) }
        }
    }

    /**
     * فيديو حقيقي فالكارط: كيتلعب بوحدو بلا صوت (autoplay muted)، والضغطة كتشعل الصوت.
     * العلامة "إعلان" والزر الذهبي ديال الشاشة، وكيبقاو كيخدمو فوق الكارط.
     */
    private fun showVideoCard(url: String) {
        binding.cardImage.visibility = View.VISIBLE
        val w = resources.displayMetrics.widthPixels - (56 * resources.displayMetrics.density).toInt()
        binding.mediaFrame.layoutParams = FrameLayout.LayoutParams(w, w * 9 / 16)
        binding.ivAnnouncementImage.visibility = View.GONE
        binding.ivPlay.visibility = View.GONE

        val vv = binding.videoView
        vv.visibility = View.VISIBLE
        vv.setOnPreparedListener { mp ->
            cardPlayer = mp
            mp.isLooping = true
            mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
            mp.setVolume(0f, 0f)     // بلا صوت حتى يضغط
            vv.start()
        }
        vv.setOnErrorListener { _, _, _ ->
            // إلا ما قدرش يشغل الفيديو، كنرجعو للصورة بلا ما نطيحو الشاشة
            vv.visibility = View.GONE
            binding.adCreativeTap.visibility = View.GONE
            binding.tvSoundHint.visibility = View.GONE
            if (binding.ivAnnouncementImage.drawable != null) {
                binding.ivAnnouncementImage.visibility = View.VISIBLE
            }
            videoLoaded = false
            true
        }

        binding.adCreativeTap.visibility = View.VISIBLE
        binding.adCreativeTap.setOnClickListener { unmuteVideoCard() }
        binding.tvSoundHint.visibility = View.VISIBLE

        videoLoaded = true
        vv.setVideoURI(Uri.parse(url))
    }

    private fun unmuteVideoCard() {
        if (!videoLoaded || videoUnmuted) return
        videoUnmuted = true
        cardPlayer?.setVolume(1f, 1f)
        binding.tvSoundHint.visibility = View.GONE
    }

    /**
     * الكارط بحال فيديو: الـ WebView كيلعب القالب بلا صوت، والضغطة كتشعل الصوت.
     * العلامة "إعلان" والزر الذهبي كيبقاو ديال الشاشة، ماشي داخل الـ HTML.
     */
    private fun showCreative(ann: com.etudiantsdroitmaroc.app.data.model.AppAnnouncement) {
        binding.cardImage.visibility = View.VISIBLE
        val w = resources.displayMetrics.widthPixels - (56 * resources.displayMetrics.density).toInt()
        binding.mediaFrame.layoutParams = FrameLayout.LayoutParams(w, w * 9 / 16)
        binding.ivAnnouncementImage.visibility = View.GONE
        binding.ivPlay.visibility = View.GONE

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
                view.evaluateJavascript("window.__adStart&&window.__adStart()", null)
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                openExternal(request.url)   // الروابط كتحل برا، الـ WebView ما كيتنقلش
                return true
            }
        }

        binding.adCreativeTap.visibility = View.VISIBLE
        binding.adCreativeTap.setOnClickListener { unmuteCreative() }
        binding.tvSoundHint.visibility = View.VISIBLE

        creativeLoaded = true
        web.loadDataWithBaseURL(
            "https://amiri41.github.io/",
            AdCreative.build(this, ann),
            "text/html",
            "utf-8",
            null
        )
    }

    private fun unmuteCreative() {
        if (!creativeLoaded || creativeUnmuted) return
        creativeUnmuted = true
        binding.adCreativeWeb.evaluateJavascript("window.__adUnmute&&window.__adUnmute()", null)
        binding.tvSoundHint.visibility = View.GONE
    }

    override fun onPause() {
        super.onPause()
        if (videoLoaded) {
            // الفيديو كيتسد وكيتصمت ملي كتخرج الشاشة
            cardPlayer?.setVolume(0f, 0f)
            binding.videoView.pause()
        }
        if (creativeLoaded) {
            // الصوت كيتسد ملي كتخرج الشاشة
            binding.adCreativeWeb.evaluateJavascript("window.__adPause&&window.__adPause()", null)
            binding.adCreativeWeb.onPause()
        }
    }

    override fun onResume() {
        super.onResume()
        if (videoLoaded && binding.videoView.visibility == View.VISIBLE) {
            binding.videoView.start()
            cardPlayer?.setVolume(if (videoUnmuted) 1f else 0f, if (videoUnmuted) 1f else 0f)
        }
        if (creativeLoaded) {
            binding.adCreativeWeb.onResume()
            binding.adCreativeWeb.evaluateJavascript("window.__adResume&&window.__adResume()", null)
        }
    }

    override fun onDestroy() {
        if (videoLoaded) {
            cardPlayer?.setVolume(0f, 0f)
            binding.videoView.stopPlayback()
            cardPlayer = null
            videoLoaded = false
        }
        if (creativeLoaded) {
            binding.adCreativeWeb.evaluateJavascript("window.__adMute&&window.__adMute()", null)
            binding.adCreativeWeb.loadUrl("about:blank")
            binding.adCreativeWeb.destroy()
            creativeLoaded = false
        }
        super.onDestroy()
    }

    private fun showMedia(url: String, video: Boolean) {
        binding.cardImage.visibility = View.VISIBLE
        if (video) {
            // 16:9 بعرض الشاشة (ناقص الهوامش)
            val w = resources.displayMetrics.widthPixels - (56 * resources.displayMetrics.density).toInt()
            binding.mediaFrame.layoutParams = FrameLayout.LayoutParams(w, w * 9 / 16)
            binding.ivAnnouncementImage.layoutParams =
                FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            binding.ivPlay.visibility = View.VISIBLE
        }
        if (url.isNotEmpty()) Glide.with(this).load(url).into(binding.ivAnnouncementImage)
    }

    private fun playInline(url: String) {
        binding.mediaFrame.setOnClickListener(null)
        binding.ivPlay.visibility = View.GONE
        binding.ivAnnouncementImage.visibility = View.GONE
        val vv = binding.videoView
        vv.visibility = View.VISIBLE
        vv.setMediaController(MediaController(this).also { it.setAnchorView(vv) })
        vv.setOnErrorListener { _, _, _ ->
            Toast.makeText(this, "ما قدرناش نشغلو الفيديو", Toast.LENGTH_SHORT).show()
            openExternal(Uri.parse(url))
            true
        }
        vv.setVideoURI(Uri.parse(url))
        vv.setOnPreparedListener { it.start() }
    }

    private fun youtubeId(url: String): String? =
        YT_REGEX.find(url)?.groupValues?.get(1)

    private fun isDirectVideo(url: String): Boolean {
        val path = url.substringBefore('?').lowercase()
        return url.startsWith("https://") && (path.endsWith(".mp4") || path.endsWith(".webm") ||
            path.endsWith(".3gp") || path.endsWith(".m3u8"))
    }

    private fun showHtml(html: String) {
        val wv = binding.webView
        wv.settings.javaScriptEnabled = false          // HTML+CSS فقط
        wv.settings.allowFileAccess = false
        wv.settings.allowContentAccess = false
        wv.settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        wv.setBackgroundColor(Color.WHITE)
        wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                openExternal(request.url)   // ما كنخليوش الـ WebView يتنقل، الروابط كتحل برا
                return true
            }
        }
        wv.loadDataWithBaseURL("https://amiri41.github.io/", html, "text/html", "utf-8", null)
        wv.visibility = View.VISIBLE
        binding.scrollNative.visibility = View.GONE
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
        val YT_REGEX = Regex("""(?:youtube\.com/(?:watch\?v=|embed/|shorts/|live/)|youtu\.be/)([A-Za-z0-9_-]{11})""")
    }
}
