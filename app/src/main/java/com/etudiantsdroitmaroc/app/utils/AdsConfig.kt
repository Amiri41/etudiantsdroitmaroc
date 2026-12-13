package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * إعدادات الإعلانات اللي كتجي من لوحة التحكم (app_config/ads) وكتتخزن فـ ad_prefs فاش
 * التطبيق كيتفتح. كل قراية عندها قيمة افتراضية آمنة: الإعلانات خدامة، إعلان فالخلاصة
 * كل 10 منشورات، وإلا كان المستند ماشي مقروء ولا ناقص التطبيق كيخدم عادي.
 */
object AdsConfig {

    const val DEFAULT_POSTS_BETWEEN_ADS = 10
    private const val PREFS = "ad_prefs"

    private fun prefs(c: Context): SharedPreferences =
        c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun bannerEnabled(c: Context): Boolean = prefs(c).getBoolean("banner_on", true)

    fun feedAdEnabled(c: Context): Boolean = prefs(c).getBoolean("feed_ad_on", true)

    // المجموعات: مطفية افتراضيا، حيت التطبيق ما كانش فيه إعلانات داخل المجموعات
    fun groupsAdEnabled(c: Context): Boolean = prefs(c).getBoolean("groups_ad_on", false)

    /** شحال من منشور بين كل إعلان فالخلاصة (3 حتى 50) */
    fun postsBetweenAds(c: Context): Int =
        prefs(c).getInt("posts_between_ads", DEFAULT_POSTS_BETWEEN_ADS).coerceIn(3, 50)

    fun bannerUnitId(c: Context): String =
        prefs(c).getString("banner_unit_id", null)?.takeIf { isValidUnit(it) } ?: AdIds.BANNER

    fun nativeUnitId(c: Context): String =
        prefs(c).getString("native_unit_id", null)?.takeIf { isValidUnit(it) } ?: AdIds.NATIVE_ADVANCED

    private fun isValidUnit(id: String): Boolean =
        id.startsWith("ca-app-pub-") && id.contains("/") && id.length >= 25
}
