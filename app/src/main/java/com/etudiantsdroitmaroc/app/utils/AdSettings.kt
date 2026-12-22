package com.etudiantsdroitmaroc.app.utils

import android.content.Context

/**
 * إعدادات الإعلانات اللي كتجي من لوحة الأدمن (app_config/ads)
 * وكتتخزن فـ ad_prefs. كل قيمة عندها افتراضي معقول،
 * باش أي حقل ناقص ما يخربش التطبيق.
 */
object AdSettings {
    const val SCREEN_HOME = "home"
    const val SCREEN_FILES = "files"
    const val SCREEN_FORUM = "forum"
    const val SCREEN_ACCOUNT = "account"

    private fun prefs(c: Context) = c.getSharedPreferences("ad_prefs", Context.MODE_PRIVATE)

    fun bannerEnabled(c: Context): Boolean = prefs(c).getBoolean("banner_on", true)

    /** واش البانر مسموح فهاد الشاشة. أي شاشة ماعرفناها كتبقى مسموحة. */
    fun bannerOn(c: Context, screen: String): Boolean {
        if (!bannerEnabled(c)) return false
        val key = when (screen) {
            SCREEN_HOME -> "banner_home"
            SCREEN_FILES -> "banner_files"
            SCREEN_FORUM -> "banner_forum"
            SCREEN_ACCOUNT -> "banner_account"
            else -> return true
        }
        return prefs(c).getBoolean(key, true)
    }

    fun rewardedEnabled(c: Context): Boolean = prefs(c).getBoolean("rewarded_on", true)

    /** شحال من تحميل قبل ما يبدا الإعلان. 0 = من أول تحميل. */
    fun rewardedAfterDownloads(c: Context): Int = prefs(c).getInt("rewarded_after", 0).coerceIn(0, 50)

    fun downloadsCount(c: Context): Int = prefs(c).getInt("downloads_count", 0)

    fun noteDownload(c: Context) {
        prefs(c).edit().putInt("downloads_count", downloadsCount(c) + 1).apply()
    }

    /** الإعلان المكافأة كيبان غير إلا كان مفعّل والمستخدم وصل للحد. */
    fun shouldOfferRewarded(c: Context): Boolean =
        rewardedEnabled(c) && downloadsCount(c) >= rewardedAfterDownloads(c)
}
