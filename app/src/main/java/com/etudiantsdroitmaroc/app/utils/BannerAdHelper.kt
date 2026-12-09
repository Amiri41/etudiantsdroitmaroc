package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.widget.FrameLayout
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/** كيزيد بانر إعلان (Banner) فأي container، كيستعمل فكل الصفحات الرئيسية */
object BannerAdHelper {
    fun attach(context: Context, container: FrameLayout) {
        container.removeAllViews()
        if (!ConsentManager.canRequestAds(context)) return
        val adView = AdView(context)
        adView.setAdSize(AdSize.BANNER)
        adView.adUnitId = AdIds.BANNER
        adView.adListener = object : com.google.android.gms.ads.AdListener() {
            override fun onAdLoaded() { AdDiag.log(context, "ad_ok", "banner") }
            override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                AdDiag.log(context, "ad_fail", "banner", error.code, error.message)
            }
        }
        container.addView(adView)
        adView.loadAd(AdRequest.Builder().build())
    }
}
