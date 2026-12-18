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

    private const val MAX_RETRIES = 1
    private const val CONSENT_WAIT_SECONDS = 12

    fun attach(context: Context, container: FrameLayout) {
        container.removeAllViews()
        // الإعلانات كيتحكمو فيها من لوحة التحكم: إلا كان البانر مطفي ما كنحملو حتى حاجة
        if (!AdsConfig.bannerEnabled(context)) {
            container.visibility = View.GONE
            AdDiag.log(context, "ad_skip", "banner_disabled")
            return
        }
        container.visibility = View.VISIBLE
        // كنتسناو القياس: الطلب كيتم بعرض البلاصة الحقيقي ماشي بعرض الشاشة،
        // حيت طلب بحجم غالط كيرجع بلا إعلان وكينقص من نسبة التطابق
        container.post { waitForConsent(context, container, 0) }
    }

    private fun waitForConsent(context: Context, container: FrameLayout, waited: Int) {
        if (ConsentManager.canRequestAds(context)) {
            load(context, container, 0)
            return
        }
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
        // بلا قياس ما كنطلبوش إعلان: طلب بلا حجم صالح كيتحسب فـ AdMob ومـا كيتطابقش
        if (!container.isAttachedToWindow || container.width <= 0) {
            container.visibility = View.GONE
            AdDiag.log(context, "ad_skip", "banner_no_size")
            return
        }
        val adView = AdView(context)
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
                        container.removeAllViews()
                        load(context, container, attempt + 1)
                    }, 3000L * (attempt + 1))
                } else {
                    container.removeAllViews()
                    container.visibility = View.GONE
                }
            }
        }
        container.addView(adView)
        adView.loadAd(AdRequest.Builder().build())
    }
}
