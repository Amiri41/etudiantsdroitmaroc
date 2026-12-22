package com.etudiantsdroitmaroc.app.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.etudiantsdroitmaroc.app.data.model.Post

/**
 * حل الروابط من داخل المنشورات: روابط Play Store كيتحلو فـ Play Store،
 * وإلا كيتحلو فالمتصفح. وإلا ماكاينش Play Store كيرجع للمتصفح.
 */
object LinkOpener {

    const val PACKAGE = "com.etudiantsdroitmaroc.app"
    const val PLAY_WEB = "https://play.google.com/store/apps/details?id=$PACKAGE"

    /** واش الرابط ديال صفحة التطبيق فـ Play Store */
    fun isPlayStore(url: String): Boolean =
        url.startsWith("market://") || url.contains("play.google.com/store/apps/details")

    /**
     * الرابط اللي خاصو يتفتح من هاد المنشور:
     * - linkUrl إلا كان معمور
     * - وإلا، إلا كان منشور مثبت (إعلان) كنفتحو صفحة التطبيق فـ Play Store
     * - وإلا ماكاين والو (المنشور عادي: الصورة كتحل بالكامل كيف كان)
     */
    fun targetFor(post: Post): String = when {
        post.linkUrl.isNotBlank() -> post.linkUrl.trim()
        post.announcement -> PLAY_WEB
        else -> ""
    }

    /** نص الزر: linkLabel إلا كان، وإلا نص أوتوماتيكي حسب نوع الرابط */
    fun buttonLabel(post: Post): String = when {
        post.linkLabel.isNotBlank() -> post.linkLabel.trim()
        isPlayStore(targetFor(post)) -> "قيّم التطبيق"
        else -> "فتح الرابط"
    }

    fun open(context: Context, rawUrl: String) {
        val url = rawUrl.trim()
        if (url.isEmpty()) return
        if (isPlayStore(url)) openPlayStore(context, url) else openExternal(context, url)
    }

    /** Play Store: market:// أولاً (كيتحل فالتطبيق)، وإلا المتصفح */
    private fun openPlayStore(context: Context, url: String) {
        val pkg = packageFrom(url) ?: PACKAGE
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + pkg))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(market)
        } catch (_: ActivityNotFoundException) {
            openExternal(context, if (url.startsWith("market://")) PLAY_WEB else url)
        } catch (_: Exception) {
            openExternal(context, if (url.startsWith("market://")) PLAY_WEB else url)
        }
    }

    private fun openExternal(context: Context, url: String) {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            // ماكاينش حتى متصفح: ما نديرو والو
        }
    }

    private fun packageFrom(url: String): String? {
        val marker = "id="
        val i = url.indexOf(marker)
        if (i < 0) return null
        val pkg = url.substring(i + marker.length).substringBefore('&').trim()
        return pkg.ifEmpty { null }
    }
}
