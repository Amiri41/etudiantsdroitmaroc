package com.etudiantsdroitmaroc.app.utils

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

/**
 * كيدبر موافقة المستعمل على الإعلانات (Google UMP).
 * الإعلانات ما كتبداش (initialize + load) حتى كتولي canRequestAds() = true.
 * خارج المناطق اللي كتطلب الموافقة (بحال المغرب) كتبدا مباشرة بلا نافذة.
 */
object ConsentManager {

    private val adsStarted = AtomicBoolean(false)
    private val gatherStarted = AtomicBoolean(false)

    /** وقت أقصى للانتظار ديال callback ديال الموافقة */
    private const val CONSENT_TIMEOUT_MS = 3000L

    /** واش سالا الـcallback ديال الموافقة (بأي نتيجة) */
    @Volatile
    private var settled = false

    /** الطلبات اللي كتسنى الموافقة (إعلانات داخلية فالصفحات) */
    private val pending = mutableListOf<() -> Unit>()

    fun canRequestAds(context: Context): Boolean =
        UserMessagingPlatform.getConsentInformation(context.applicationContext).canRequestAds()

    /**
     * كيتنادى من MainActivity: مرة وحدة فكل فتح للتطبيق، من بعد الدخول، بلا ما يحبس الواجهة.
     * onDone كيتنادى مرة وحدة مهما كانت النتيجة (نجحت الموافقة ولا فشلت).
     */
    fun gatherOnce(activity: Activity, onDone: () -> Unit = {}) {
        if (!gatherStarted.compareAndSet(false, true)) {
            onDone()
            return
        }
        gather(activity, onDone)
    }

    /**
     * الإعلانات الداخلية فالصفحات كيتسناو هاد الـgate: ما كيتطلبش حتى إعلان
     * حتى يرد callback ديال الموافقة. إلا ما كانتش الموافقة، onBlocked كيتنادى
     * والبلاصة كتطوى، والتطبيق كيكمل بلا إعلانات مخصصة.
     */
    fun whenAdsReady(context: Context, onReady: () -> Unit, onBlocked: () -> Unit = {}) {
        val app = context.applicationContext
        val run = {
            if (canRequestAds(app)) onReady() else onBlocked()
        }
        if (settled) {
            run()
            return
        }
        synchronized(pending) { pending.add(run) }
    }

    /** كيتنادى من SplashActivity فكل فتح. onDone كيتنادى مرة وحدة مهما كانت النتيجة. */
    fun gather(activity: Activity, onDone: () -> Unit) {
        val app = activity.applicationContext
        val info = UserMessagingPlatform.getConsentInformation(app)
        val done = AtomicBoolean(false)
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        val timeout = Runnable {
            if (settled) return@Runnable
            AdDiag.log(app, "consent_timeout", "no_callback_in_3s", info.consentStatus, "timeout")
            settled = true
            flushPending()
        }
        val finish = {
            handler.removeCallbacks(timeout)
            AdDiag.log(app, "consent_state", if (info.canRequestAds()) "can_request" else "cannot_request", info.consentStatus)
            if (info.canRequestAds()) startAds(app)
            settled = true
            flushPending()
            if (done.compareAndSet(false, true)) onDone()
        }

        // موافقة محفوظة من قبل: نبداو الإعلانات دغيا بلا ما نتسناو الشبكة
        if (info.canRequestAds()) startAds(app)

        // وقت أقصى 3 ثواني: إلا ما جاش الـcallback، كنقفلو الـgate وكنكملو.
        // البلاصات ديال الإعلانات كتطوى، والتطبيق ما كيتحبسش.
        handler.postDelayed(timeout, CONSENT_TIMEOUT_MS)

        try {
            val params = ConsentRequestParameters.Builder().build()
            info.requestConsentInfoUpdate(
                activity, params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { _ -> finish() }
                },
                { err ->
                    AdDiag.log(app, "consent_error", "update_failed", err.errorCode, err.message)
                    finish()
                }
            )
        } catch (_: Exception) {
            finish()
        }
    }

    /** زر "خيارات الخصوصية" (مطلوب فأوروبا): واش خاصو يبان */
    fun privacyOptionsRequired(context: Context): Boolean =
        UserMessagingPlatform.getConsentInformation(context.applicationContext)
            .privacyOptionsRequirementStatus ==
            com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptions(activity: Activity, onDone: () -> Unit = {}) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { _ -> onDone() }
    }

    /** كيطلق طلبات الإعلانات اللي كانت كتسنى الموافقة، فالمين ثريد */
    private fun flushPending() {
        val list = synchronized(pending) {
            val copy = pending.toList()
            pending.clear()
            copy
        }
        if (list.isEmpty()) return
        android.os.Handler(android.os.Looper.getMainLooper()).post { list.forEach { it() } }
    }

    private fun startAds(app: Context) {
        if (!adsStarted.compareAndSet(false, true)) return
        MobileAds.initialize(app)
        // الإعلان البيني ما كيتطلبش هنا: الطلب كيتم غير ملي يولي ممكن يبان (PeriodicAdManager)،
        // حيت الطلب فكل فتح للتطبيق كيضيع بلا ما يبان وكينقص من نسبة الظهور فـ AdMob.
        AdManager.loadRewarded(app)
        AdManager.loadAppOpenAd(app)
    }
}
