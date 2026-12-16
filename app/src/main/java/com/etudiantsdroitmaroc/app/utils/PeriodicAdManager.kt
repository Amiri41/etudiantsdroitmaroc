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

    /** 8 دقايق فالإصدار العادي، و20 ثانية غير فنسخة الاختبار (BuildConfig.TEST_ADS) */
    private val intervalMs: Long =
        if (com.etudiantsdroitmaroc.app.BuildConfig.TEST_ADS) 20_000L else 8 * 60 * 1000L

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

    fun isEligible(): Boolean = usedMs() >= intervalMs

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
        if (!isEligible()) {
            onDone()
            return
        }
        showing = true
        val shown = AdManager.showInterstitialOrContinue(activity) {
            showing = false
            if (com.etudiantsdroitmaroc.app.BuildConfig.TEST_ADS) shownInDebug = true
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
