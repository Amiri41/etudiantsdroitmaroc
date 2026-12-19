package com.etudiantsdroitmaroc.app.utils

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean

/**
 * كيدبر موافقة المستعمل على الإعلانات (Google UMP).
 * الإعلانات ما كتبداش (initialize + load) حتى كتولي canRequestAds() = true.
 * خارج المناطق اللي كتطلب الموافقة (بحال المغرب) كتبدا مباشرة بلا نافذة.
 *
 * whenReady(): باش أي حاجة (بحال البانر) تقدر تسجل طلبها حتى تولي الموافقة جاهزة،
 * بدل ما تخسر الطلب إلا كانت الشاشة تحلات قبل ما تسالي الموافقة.
 */
object ConsentManager {

    private val adsStarted = AtomicBoolean(false)
    private val readyCallbacks = CopyOnWriteArrayList<() -> Unit>()

    @Volatile
    private var adsReady = false

    fun canRequestAds(context: Context): Boolean =
        UserMessagingPlatform.getConsentInformation(context.applicationContext).canRequestAds()

    /** كينفذ cb دغيا إلا كانت الموافقة جاهزة، وإلا كيسجلو حتى تولي جاهزة. */
    fun whenReady(context: Context, cb: () -> Unit) {
        if (adsReady || canRequestAds(context)) {
            adsReady = true
            cb()
            return
        }
        readyCallbacks.add(cb)
    }

    private fun markReady() {
        adsReady = true
        if (readyCallbacks.isEmpty()) return
        val list = readyCallbacks.toList()
        readyCallbacks.clear()
        list.forEach { runCatching { it() } }
    }

    /** كيتنادى من SplashActivity فكل فتح. onDone كيتنادى مرة وحدة مهما كانت النتيجة. */
    fun gather(activity: Activity, onDone: () -> Unit) {
        val app = activity.applicationContext
        val info = UserMessagingPlatform.getConsentInformation(app)
        val done = AtomicBoolean(false)
        val finish = {
            AdDiag.log(app, "consent_state", if (info.canRequestAds()) "can_request" else "cannot_request", info.consentStatus)
            if (info.canRequestAds()) {
                startAds(app)
                markReady()
            }
            if (done.compareAndSet(false, true)) onDone()
        }

        // موافقة محفوظة من قبل: نبداو الإعلانات دغيا بلا ما نستناو الشبكة
        if (info.canRequestAds()) {
            startAds(app)
            markReady()
        }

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

    private fun startAds(app: Context) {
        if (!adsStarted.compareAndSet(false, true)) return
        MobileAds.initialize(app)
        AdManager.loadInterstitial(app)
        AdManager.loadRewarded(app)
        AdManager.loadAppOpenAd(app)
    }
}
