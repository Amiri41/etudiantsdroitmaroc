package com.etudiantsdroitmaroc.app.utils

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.SystemClock

/**
 * الإعلان البيني (interstitial) كيولي مستحق من بعد 8 دقايق استعمال فعلي:
 * كنحسبو غير الوقت اللي التطبيق فيه قدام المستعمل (من onActivityStarted حتى onActivityStopped)،
 * ماشي الوقت اللي التطبيق فالخلفية.
 *
 * ما كيبانش غير فبلاصة واحدة: فاش المستعمل كيخرج من لائحة محتوى (فصول/مواد/فيديوهات).
 * ما كيبانش فوق قارئ PDF، ما كيبانش فوق مشغل الفيديو، وما كيبانش ملي كيتفتح التطبيق.
 * إلا ما كانش إعلان جاهز، الخروج كيكمل عادي: بلا خطأ وبلا حبس.
 */
object PeriodicAdManager : Application.ActivityLifecycleCallbacks {

    /** فنسخة الاختبار كنقصو المدة باش جولة الفحص توصل للإعلان؛ فالإصدار العادي كتجي من لوحة التحكم */
    private val testIntervalMs: Long = 20_000L

    private var activeCount = 0
    private var segmentStart = 0L
    private var accumulatedMs = 0L
    private var showing = false
    /** فنسخة الاختبار: عرض واحد بركة فكل تشغيل، باش جولة الفحص تبقى واضحة */
    private var shownInDebug = false

    fun init(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
    }

    /** الوقت اللي استعمل فيه المستعمل التطبيق فعليا (فالمقدمة) */
    fun usedMs(): Long {
        val live = if (activeCount > 0 && segmentStart > 0L) {
            (SystemClock.elapsedRealtime() - segmentStart).coerceAtLeast(0L)
        } else 0L
        return accumulatedMs + live
    }

    /** المدة المطلوبة: من لوحة التحكم (app_config/ads)، والافتراضي 8 دقايق */
    private fun intervalMs(context: android.content.Context): Long =
        if (com.etudiantsdroitmaroc.app.BuildConfig.TEST_ADS) testIntervalMs
        else AdsConfig.interstitialIntervalMinutes(context) * 60_000L

    fun isEligible(context: android.content.Context): Boolean = usedMs() >= intervalMs(context)

    /** عدّاد النهار: كيترجع للصفر ملي يتبدل التاريخ */
    private fun countToday(context: android.content.Context): Int {
        val p = context.getSharedPreferences("ad_prefs", android.content.Context.MODE_PRIVATE)
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
        return if (p.getString("interstitial_day", "") == today) p.getInt("interstitial_day_count", 0) else 0
    }

    private fun markShownToday(context: android.content.Context) {
        val p = context.getSharedPreferences("ad_prefs", android.content.Context.MODE_PRIVATE)
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
        val n = countToday(context) + 1
        p.edit().putString("interstitial_day", today).putInt("interstitial_day_count", n).apply()
    }

    /**
     * كيتنادى من زر الرجوع فلوائح المحتوى: كيبين الإعلان إلا كان مستحق وجاهز،
     * وإلا كيكمل onDone ديريكت. ما كيتنادىش من قارئ PDF ولا من مشغل الفيديو.
     */
    fun showOnExit(activity: Activity, onDone: () -> Unit) {
        if (showing || activity.isFinishing || activity.isDestroyed) {
            onDone()
            return
        }
        if (com.etudiantsdroitmaroc.app.BuildConfig.TEST_ADS && shownInDebug) {
            onDone()
            return
        }
        val context = activity.applicationContext
        if (!AdsConfig.interstitialEnabled(context)) {
            onDone()
            return
        }
        val cap = AdsConfig.interstitialMaxPerDay(context)
        if (cap > 0 && countToday(context) >= cap) {
            onDone()
            return
        }
        if (!isEligible(context)) {
            onDone()
            return
        }
        showing = true
        val shown = AdManager.showInterstitialOrContinue(activity) {
            showing = false
            if (com.etudiantsdroitmaroc.app.BuildConfig.TEST_ADS) shownInDebug = true
            markShownToday(activity.applicationContext)
            reset()
            onDone()
        }
        // ما كانش إعلان جاهز: ما كنبدلوش العد، والتنقل كيكمل عادي
        if (!shown) {
            showing = false
            onDone()
        }
    }

    /** من بعد ما يبان الإعلان، العد كيبدا من جديد */
    private fun reset() {
        accumulatedMs = 0L
        segmentStart = if (activeCount > 0) SystemClock.elapsedRealtime() else 0L
    }

    override fun onActivityStarted(activity: Activity) {
        if (activeCount == 0) segmentStart = SystemClock.elapsedRealtime()
        activeCount++
        // أول لحظة كيولي فيها الإعلان البيني ممكن يبان: كنطلبو دابا باش يكون واجد فالخروج
        preloadIfPossible(activity)
    }

    /**
     * كيتنادى ملي المستعمل كيدخل لقارئ PDF: كنجهزو الإعلان البيني باش يكون واجد فالخروج،
     * بلا ما نطلبوه فكل ملف كيتفتح. الطلب كيتم غير إلا كان المستخدم قريب يولي مستحق.
     */
    fun prepareForContentExit(activity: Activity) {
        val context = activity.applicationContext
        if (!AdsConfig.interstitialEnabled(context)) return
        val cap = AdsConfig.interstitialMaxPerDay(context)
        if (cap > 0 && countToday(context) >= cap) return
        // كنطلبو غير إلا بقى 2 دقايق ولا أقل على المدة المطلوبة (ولا ديجا مستحق)
        if (usedMs() < intervalMs(context) - 2 * 60_000L) return
        AdManager.loadInterstitial(context)
    }

    /**
     * كيطلب الإعلان البيني غير ملي يولي ممكن يبان (مدة الاستعمال + الحد اليومي)،
     * ماشي فكل فتح للتطبيق. هكذا كل طلب عندو فرصة يبان، والطلبات الضايعة كتقل.
     */
    private fun preloadIfPossible(activity: Activity) {
        val context = activity.applicationContext
        if (!AdsConfig.interstitialEnabled(context)) return
        val cap = AdsConfig.interstitialMaxPerDay(context)
        if (cap > 0 && countToday(context) >= cap) return
        if (!isEligible(context)) return
        AdManager.loadInterstitial(context)
    }

    override fun onActivityStopped(activity: Activity) {
        activeCount = (activeCount - 1).coerceAtLeast(0)
        if (activeCount == 0 && segmentStart > 0L) {
            accumulatedMs += (SystemClock.elapsedRealtime() - segmentStart).coerceAtLeast(0L)
            segmentStart = 0L
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
