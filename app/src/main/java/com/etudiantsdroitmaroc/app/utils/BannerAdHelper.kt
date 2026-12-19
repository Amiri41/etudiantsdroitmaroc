package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.FrameLayout
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

/**
 * كيزيد بانر إعلان فأي container، كيستعمل فكل الصفحات الرئيسية.
 *
 * باش ما نكثروش الطلبات بلا فايدة (قبل: AdView جديد + طلب جديد فكل مرة كتتصدر فيها الشاشة):
 * - كنعاودو نستعملو نفس الـ AdView إلا كان ديجا محمّل فنفس الـ container.
 * - الحجم تكيّفي (adaptive) على عرض الشاشة بدل 320x50 ثابت.
 * - الطلب كيتم غير ملي الكونتينر يكون فعلا فالواجهة، وكيتدمر الـ AdView ملي تخرج الشاشة.
 *
 * زيادة على هادشي (إصلاح «البانر ما كيبانش»):
 * - إلا ما كانتش الموافقة (UMP) جاهزة وقت ما تفتحت الشاشة، ما كنخسروش الطلب: كنسجلو
 *   الطلب حتى تولي الموافقة جاهزة، ومن بعد كيتصيفط وحدو.
 * - إلا فشل التحميل كنعاودو حتى 3 مرات بـbackoff، بحال ما كيدير الـ interstitial،
 *   باش فشل ولا «no fill» ما يبقاش نهائي فهاد الشاشة.
 */
object BannerAdHelper {

    private const val TAG_AD_VIEW = "banner_ad_view"
    private const val MAX_RETRIES = 3
    private const val RETRY_BASE_MS = 30_000L

    private val handler = Handler(Looper.getMainLooper())

    fun attach(context: Context, container: FrameLayout, screen: String = "") {
        // إعدادات اللوحة: البانر مطفي ولا مطفي فهاد الشاشة
        if (!AdSettings.bannerOn(context, screen)) {
            container.removeAllViews()
            container.visibility = View.GONE
            return
        }
        container.visibility = View.VISIBLE

        // 1) الموافقة مازال ما جاهزة: ما نطلبو حتى والو، ونسجلو الطلب حتى تولي جاهزة
        if (!ConsentManager.canRequestAds(context)) {
            ConsentManager.whenReady(context) { attach(context, container, screen) }
            return
        }

        // 2) ديجا كاين بانر فهاد الكونتينر؟ ما كنعاودوش الطلب
        if (container.findViewWithTag<AdView>(TAG_AD_VIEW) != null) return

        container.removeAllViews()

        val adView = AdView(context)
        adView.tag = TAG_AD_VIEW
        adView.adUnitId = AdIds.BANNER

        // عدد المحاولات ديال هاد الـ AdView بوحدو
        var attempt = 0

        adView.adListener = object : AdListener() {
            override fun onAdLoaded() {
                attempt = 0
                AdDiag.log(context, "ad_ok", "banner")
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                AdDiag.log(context, "ad_fail", "banner", error.code, error.message)
                attempt++
                if (attempt > MAX_RETRIES) return
                handler.postDelayed({
                    // إلا تبدل ولا تمسح الـ AdView، ولا الموافقة ما بقاتش، ما نديرو والو
                    if (container.findViewWithTag<AdView>(TAG_AD_VIEW) !== adView) return@postDelayed
                    if (!ConsentManager.canRequestAds(context)) return@postDelayed
                    adView.loadAd(AdRequest.Builder().build())
                }, RETRY_BASE_MS * attempt)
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

        // 3) الطلب غير ملي الكونتينر يكون فعلا فالواجهة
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

        // 4) ملي تخرج الشاشة: نحبسو الطلبات ونمسحو الـ AdView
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
