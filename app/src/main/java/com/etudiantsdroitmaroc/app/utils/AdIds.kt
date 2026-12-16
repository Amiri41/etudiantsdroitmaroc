package com.etudiantsdroitmaroc.app.utils

/**
 * كل الـ AdMob Ad Unit IDs ديال التطبيق فمكان واحد
 */
object AdIds {
    const val APP_ID = "ca-app-pub-5606142224218961~6352185037"
    const val BANNER = "ca-app-pub-5606142224218961/8284495649"
    const val INTERSTITIAL = "ca-app-pub-5606142224218961/9177106619"
    const val REWARDED_INTERSTITIAL = "ca-app-pub-5606142224218961/9751821689"
    const val REWARDED = "ca-app-pub-5606142224218961/3555893088"
    const val NATIVE_ADVANCED = "ca-app-pub-5606142224218961/5382169555"
    const val APP_OPEN = "ca-app-pub-5606142224218961/5812576673"

    // وحدات الاختبار الرسمية ديال Google: كتبان غير فنسخة الاختبار (-PtestAds=true)
    const val TEST_BANNER = "ca-app-pub-3940256099942544/9214589741"
    const val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_REWARDED = "ca-app-pub-3940256099942544/5224354917"

    fun banner(): String = if (com.etudiantsdroitmaroc.app.BuildConfig.TEST_ADS) TEST_BANNER else BANNER
    fun interstitial(): String = if (com.etudiantsdroitmaroc.app.BuildConfig.TEST_ADS) TEST_INTERSTITIAL else INTERSTITIAL
    fun rewarded(): String = if (com.etudiantsdroitmaroc.app.BuildConfig.TEST_ADS) TEST_REWARDED else REWARDED
}
