package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

/**
 * بانر إعلان كياخد عرض الشاشة كامل (Adaptive)، وكيصبر على الموافقة، وكيعاود 3 مرات.
 * إلا ما جاش إعلان، البلاصة كتطوى (GONE) باش ما تبقاش فراغ.
 */
object BannerAdHelper {

    // بحال الـ interstitial: 3 محاولات، والفاصل 30 ثانية × رقم المحاولة
    private const val MAX_RETRIES = 3
    private const val CONSENT_WAIT_SECONDS = 12
    private const val TAG_AD_VIEW = "banner_ad_view"

    fun attach(context: Context, container: FrameLayout, screen: String = "") {
        // البانر ديجا محمّل فهاد الكونتينر؟ ما كنعاودوش الطلب.
        // قبل، كل مرة كتتصدر فيها الشاشة ولا يتبدل تاب كانت كتتصيفط طلب جديدة وكيبقى
        // الـ AdView القديم حي فـ الذاكرة (4.2 طلبات لكل إعلان كيبان فـ AdMob).
        if (container.findViewWithTag<AdView>(TAG_AD_VIEW) != null) return
        container.removeAllViews()
        // الإعلانات كيتحكمو فيها من لوحة التحكم: إلا كان البانر مطفي ما كنحملو حتى حاجة
        if (!AdsConfig.bannerOn(context, screen)) {
            container.visibility = View.GONE
            AdDiag.log(context, "ad_skip", "banner_disabled")
            return
        }
        container.visibility = View.VISIBLE
        waitForConsent(context, container, 0)
    }

    private fun waitForConsent(context: Context, container: FrameLayout, waited: Int) {
        if (ConsentManager.canRequestAds(context)) {
            load(context, container, 0)
            return
        }
        if (!container.isAttachedToWindow && waited > 0) return
        if (waited >= CONSENT_WAIT_SECONDS) {
            container.visibility = View.GONE
            AdDiag.log(context, "ad_skip", "banner_no_consent")
            return
        }
        container.postDelayed({ waitForConsent(context, container, waited + 1) }, 1000L)
    }

    /** عرض البلاصة بالـ dp (بعد ما تتقاس)، وإلا عرض الشاشة */
    private fun adWidthDp(context: Context, container: FrameLayout): Int {
        val dm = context.resources.displayMetrics
        val px = if (container.width > 0) container.width else dm.widthPixels
        return (px / dm.density).toInt().coerceAtLeast(160)
    }

    private fun load(context: Context, container: FrameLayout, attempt: Int) {
        if (!container.isAttachedToWindow && attempt > 0) return
        val adView = AdView(context)
        adView.tag = TAG_AD_VIEW
        adView.adUnitId = AdsConfig.bannerUnitId(context)
        adView.setAdSize(
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidthDp(context, container))
        )
        adView.adListener = object : AdListener() {
            override fun onAdLoaded() {
                container.visibility = View.VISIBLE
                // كنحجزو الارتفاع الحقيقي اللي قاسه الإعلان، ماشي تقدير: البانر الملائم
                // (adaptive) كيقدر يكون أعلى من البلاصة، وكان كيتقطع من تحت شريط التنقل.
                adView.post {
                    val measured = adView.height
                    val minPx = (40 * context.resources.displayMetrics.density).toInt()
                    if (measured in 1 until minPx) {
                        // إعلان مضغوط بزاف: ما كنخليوهش يبان مقصوص تحت الهيدر
                        container.visibility = View.GONE
                        AdDiag.log(context, "ad_skip", "banner_too_short")
                        return@post
                    }
                    if (measured > 0) {
                        val lp = container.layoutParams
                        if (lp != null && lp.height != measured) {
                            lp.height = measured
                            container.layoutParams = lp
                        }
                    }
                    container.requestLayout()
                }
                AdDiag.log(context, "ad_ok", "banner")
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                AdDiag.log(context, "ad_fail", "banner", error.code, error.message)
                if (attempt < MAX_RETRIES) {
                    container.postDelayed({
                        if (!container.isAttachedToWindow) return@postDelayed
                        container.removeAllViews()
                        load(context, container, attempt + 1)
                    }, 30000L * (attempt + 1))
                } else {
                    container.removeAllViews()
                    container.visibility = View.GONE
                }
            }
        }
        container.addView(adView)
        // ملي تخرج الشاشة: نحبسو ونمسحو الـ AdView بدل ما يبقى حي
        container.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = Unit
            override fun onViewDetachedFromWindow(v: View) {
                container.removeOnAttachStateChangeListener(this)
                adView.destroy()
                container.removeAllViews()
            }
        })
        adView.loadAd(AdRequest.Builder().build())
    }
}
