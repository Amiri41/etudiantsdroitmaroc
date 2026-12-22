package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import com.etudiantsdroitmaroc.app.data.model.AppAnnouncement

/**
 * الإعلان بحال فيديو: قالب HTML5 كيتعمر من حقول الإعلان وكيتلعب فـ WebView.
 *
 * - الكارط كتبدا بوحدها بلا صوت (muted)، والضغطة كتشعل الصوت.
 * - إلا كان htmlContent فيه علامة [MARKER] كنستعملو ديال الأدمن (باش يقدر يبدل الستيل)،
 *   وإلا كنستعملو القالب اللي فـ assets/ad_creative.html.
 * - إلا ما كانش htmlContent بالمرة، الشاشة كتبقى على التصميم العادي (fallback).
 */
object AdCreative {

    /** علامة فـ htmlContent: إلا كانت، هاد الـ HTML هو قالب الكارط ماشي صفحة كاملة */
    const val MARKER = "<!--ad-creative-->"

    private const val ASSET = "ad_creative.html"

    /** واش هاد الإعلان خاصو يتلعب بحال فيديو فالكارط */
    fun isCreative(ann: AppAnnouncement): Boolean {
        val html = ann.htmlContent
        return html.isNotBlank() && html.contains(MARKER)
    }

    /** الـ HTML النهائي: القالب + القيم ديال الإعلان */
    fun build(context: Context, ann: AppAnnouncement): String {
        val template = if (ann.htmlContent.contains(MARKER)) {
            ann.htmlContent
        } else {
            runCatching {
                context.assets.open(ASSET).bufferedReader().use { it.readText() }
            }.getOrDefault("")
        }
        val video = ann.videoUrl.trim()
        val isVideoFile = isVideo(video)
        val audio = if (isAudio(video)) video else ""
        return template
            .replace("{{title}}", esc(ann.title))
            .replace("{{message}}", esc(ann.message))
            .replace("{{imageUrl}}", esc(ann.imageUrl))
            .replace("{{videoUrl}}", if (isVideoFile) esc(video) else "")
            .replace("{{videoStyle}}", if (isVideoFile) "" else "display:none")
            .replace("{{imgStyle}}", if (isVideoFile) "display:none" else "")
            .replace("{{audioUrl}}", esc(audio))
    }

    /** واش الفيديو المباشر (mp4/webm) هو اللي كيلعب فبلاصة الصورة */
    fun usesVideo(ann: AppAnnouncement): Boolean = isVideo(ann.videoUrl.trim())

    private fun isVideo(url: String): Boolean {
        if (!url.startsWith("https://")) return false
        val p = url.substringBefore('?').lowercase()
        return p.endsWith(".mp4") || p.endsWith(".webm")
    }

    private fun isAudio(url: String): Boolean {
        if (!url.startsWith("https://")) return false
        val p = url.substringBefore('?').lowercase()
        return p.endsWith(".mp3") || p.endsWith(".m4a") || p.endsWith(".aac") || p.endsWith(".ogg")
    }

    /** ما كنخليوش نص الأدمن يولي HTML */
    private fun esc(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")
}
