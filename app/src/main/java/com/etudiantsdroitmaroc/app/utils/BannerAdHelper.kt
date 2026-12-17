package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/**
 * كيزيد بانر إعلان فأي container، كيستعمل فكل الصفحات الرئيسية.
 *
 * باش ما نكثروش الطلبات بلا فايدة (قبل: AdView جديد + طلب جديد فكل مرة كتتصدر فيها الشاشة):
 * - كنعاودو نستعملو نفس الـ AdView إلا كان ديجا محمّل فنفس الـ container.
 * - الحجم تكيّفي (adaptive) على عرض الشاشة بدل 320x50 ثابت.
 * - الطلب كيتم غير ملي الكونتينر يكون فعلا فالواجهة، وكيتدمر الـ AdView ملي تخرج الشاشة.
 */
object BannerAdHelper {

    private const val TAG_AD_VIEW = "banner_ad_view"

    fun attach(context: Context, container: FrameLayout, screen: String = "") {
        // إعدادات اللوحة: البانر مطفي ولا مطفي فهاد الشاشة
        if (!AdSettings.bannerOn(context, screen)) {
            container.removeAllViews()
            container.visibility = View.GONE
            return
        }
        container.visibility = View.VISIBLE
        if (!ConsentManager.canRequestAds(context)) return

        // 1) ديجا كاين بانر فهاد الكونتينر؟ ما كنعاودوش الطلب
        if (container.findViewWithTag<AdView>(TAG_AD_VIEW) != null) return

        container.removeAllViews()

        val adView = AdView(context)
        adView.tag = TAG_AD_VIEW
        adView.adUnitId = AdIds.BANNER
        adView.adListener = object : AdListener() {
            override fun onAdLoaded() { AdDiag.log(context, "ad_ok", "banner") }
            override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                AdDiag.log(context, "ad_fail", "banner", error.code, error.message)
            }
        }

        val widthDp = context.resources.configuration.screenWidthDp
        val size = try {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
        } catch (_: Throwable) {
            null
        } ?: AdSize.BANNER
        adView.setAdSize(size)

        container.addView(adView)

        // 2) الطلب غير ملي الكونتينر يكون فعلا فالواجهة
        if (container.isAttachedToWindow) {
            adView.loadAd(AdRequest.Builder().build())
        } else {
            container.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {
                    container.removeOnAttachStateChangeListener(this)
                    adView.loadAd(AdRequest.Builder().build())
                }
                override fun onViewDetachedFromWindow(v: View) = Unit
            })
        }

        // 3) ملي تخرج الشاشة: نحبسو الطلبات ونمسحو الـ AdView
        container.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = Unit
            override fun onViewDetachedFromWindow(v: View) {
                container.removeOnAttachStateChangeListener(this)
                adView.destroy()
                container.removeAllViews()
            }
        })
    }
}
