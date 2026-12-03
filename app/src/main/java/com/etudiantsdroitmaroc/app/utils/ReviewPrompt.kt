package com.etudiantsdroitmaroc.app.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * طلب تقييم التطبيق فبلاي ستور بعد 6 أيام من الاستعمال (أيام مختلفة ماشي متتابعة).
 * كيتعرض مرة وحدة بالكثير كل 30 يوم، وبالكثير 3 مرات. ما كاينش إجبار ولا مكافأة (سياسة Google Play).
 * نافذة التقييم كتحكم فيها Google، وهي اللي كتقرر واش تبان ولا لا.
 */
object ReviewPrompt {
    private const val PREFS = "review_prompt"
    private const val KEY_DAYS = "use_days"
    private const val KEY_LAST_DAY = "last_day"
    private const val KEY_SHOWN = "shown_count"
    private const val KEY_LAST_SHOWN = "last_shown"
    private const val REQUIRED_DAYS = 6
    private const val MAX_SHOWN = 3
    private const val GAP_MS = 30L * 24 * 60 * 60 * 1000

    private const val PACKAGE = "com.etudiantsdroitmaroc.app"

    /** كتنادى فـ onResume ديال الشاشة الرئيسية */
    fun onAppUsed(activity: Activity) {
        val p = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today = System.currentTimeMillis() / 86_400_000L
        var days = p.getInt(KEY_DAYS, 0)
        if (p.getLong(KEY_LAST_DAY, -1L) != today) {
            days += 1
            p.edit().putInt(KEY_DAYS, days).putLong(KEY_LAST_DAY, today).apply()
        }
        val shown = p.getInt(KEY_SHOWN, 0)
        val last = p.getLong(KEY_LAST_SHOWN, 0L)
        val now = System.currentTimeMillis()
        if (days < REQUIRED_DAYS || shown >= MAX_SHOWN || now - last < GAP_MS) return
        p.edit().putInt(KEY_SHOWN, shown + 1).putLong(KEY_LAST_SHOWN, now).apply()
        requestReview(activity)
    }

    private fun requestReview(activity: Activity) {
        try {
            val manager = ReviewManagerFactory.create(activity)
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (task.isSuccessful && !activity.isFinishing) {
                    manager.launchReviewFlow(activity, task.result)
                }
            }
        } catch (_: Exception) { }
    }

    /** زر "قيّم التطبيق" فالإعدادات: كيفتح صفحة التطبيق فبلاي ستور */
    fun openStorePage(context: Context) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$PACKAGE")))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$PACKAGE")))
            } catch (_: Exception) { }
        }
    }

    /** زر "شارك التطبيق" */
    fun shareApp(context: Context) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "طبق ÉTUDIANTS EN DROIT MAROC: دروس وملخصات وأطروحات القانون المغربي بالمجان\nhttps://play.google.com/store/apps/details?id=$PACKAGE")
        }
        context.startActivity(Intent.createChooser(send, "شارك التطبيق"))
    }
}
