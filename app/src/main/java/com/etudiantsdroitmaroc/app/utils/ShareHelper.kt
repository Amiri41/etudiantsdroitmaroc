package com.etudiantsdroitmaroc.app.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * نص المشاركة الموحد: اقتباس من المنشور، سطر بالعربية، ورابط التطبيق فالـ Play Store.
 * ما كاينش رابط كيحل المنشور بعينه فالتطبيق، فالرابط هو صفحة التطبيق.
 */
object ShareHelper {

    const val PACKAGE = "com.etudiantsdroitmaroc.app"
    const val PLAY_URL = "https://play.google.com/store/apps/details?id=" + PACKAGE

    private const val EXCERPT_MAX = 140
    private const val LINE = "شارك هذا المنشور من تطبيق طلبة القانون بالمغرب"

    /** نفس النص فكل بلايص: الكارط، صفحة المنشور، والشيت */
    fun postText(content: String): String {
        val body = content.trim()
        val excerpt = if (body.length > EXCERPT_MAX) body.take(EXCERPT_MAX).trimEnd() + "…" else body
        return buildString {
            if (excerpt.isNotEmpty()) append("«").append(excerpt).append("»\n\n")
            append(LINE).append("\n")
            append(PLAY_URL)
        }
    }

    /** واتساب مباشرة، وإلا واتساب بزنس، وإلا رابط wa.me */
    fun toWhatsApp(context: Context, text: String) {
        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
                setPackage(pkg)
            }
            try {
                context.startActivity(intent)
                return
            } catch (_: ActivityNotFoundException) {
                // نجربو اللي من بعدو
            } catch (_: Exception) {
            }
        }
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=" + Uri.encode(text)))
            )
        } catch (_: Exception) {
            toOther(context, text)
        }
    }

    /**
     * فيسبوك مباشرة، وإلا فيسبوك لايت، وإلا الموقع.
     * ملاحظة: فيسبوك فالويب كياخد غير الرابط (sharer.php)، النص ما كيتصيفطش معاه.
     */
    fun toFacebook(context: Context, text: String) {
        for (pkg in listOf("com.facebook.katana", "com.facebook.lite")) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
                setPackage(pkg)
            }
            try {
                context.startActivity(intent)
                return
            } catch (_: ActivityNotFoundException) {
            } catch (_: Exception) {
            }
        }
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.facebook.com/sharer/sharer.php?u=" + Uri.encode(PLAY_URL))
                )
            )
        } catch (_: Exception) {
            toOther(context, text)
        }
    }

    /** شوازر ديال النظام */
    fun toOther(context: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent.createChooser(send, "شارك المنشور"))
        } catch (_: Exception) {
        }
    }
}
