package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * إعدادات الإعلانات اللي كتجي من لوحة التحكم (app_config/ads) وكتتخزن فـ ad_prefs فاش
 * التطبيق كيتفتح. كل قراية عندها قيمة افتراضية آمنة: الإعلانات خدامة، إعلان فالخلاصة
 * كل 10 منشورات، وإلا كان المستند ماشي مقروء ولا ناقص التطبيق كيخدم عادي.
 */
/** إعلان مخصص كيصنعو الأدمين من لوحة التحكم: صورة + رابط + سطر نص */
data class CustomAd(
    val id: String,
    val title: String,
    val imageUrl: String,
    val linkUrl: String
)

object AdsConfig {

    const val DEFAULT_POSTS_BETWEEN_ADS = 10
    const val DEFAULT_ROTATE_SECONDS = 6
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

    /** حركة دخول أسطر الرئيسية (مفعّلة افتراضيا، وكتطفى من لوحة التحكم) */
    fun homeAnimEnabled(c: Context): Boolean = prefs(c).getBoolean("home_anim_on", true)

    /** شحال من ثانية بين كل تبديل للإعلان المخصص (4 حتى 20) */
    fun customRotateSeconds(c: Context): Int =
        prefs(c).getInt("custom_rotate_sec", DEFAULT_ROTATE_SECONDS).coerceIn(4, 20)

    /**
     * الإعلانات المخصصة اللي كتبعتهم لوحة التحكم، بلا قراية زايدة من Firestore:
     * كيتخزنو JSON فـ ad_prefs فاش التطبيق كيتفتح (نفس قراية app_config/ads).
     */
    fun customAds(c: Context): List<CustomAd> {
        val raw = prefs(c).getString("custom_ads_json", null) ?: return emptyList()
        return try {
            val arr = org.json.JSONArray(raw)
            val out = ArrayList<CustomAd>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val image = o.optString("imageUrl", "").trim()
                if (image.isEmpty()) continue
                out.add(
                    CustomAd(
                        id = o.optString("id", "").ifBlank { "custom$i" },
                        title = o.optString("title", "").trim(),
                        imageUrl = image,
                        linkUrl = o.optString("linkUrl", "").trim()
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun isValidUnit(id: String): Boolean =
        id.startsWith("ca-app-pub-") && id.contains("/") && id.length >= 25
}
