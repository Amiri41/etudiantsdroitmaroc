package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import java.util.Calendar

/**
 * تحديث يومي صامت: أول مرة كتحل فيها الشاشة فكل نهار، كنقرو من السيرفر فالخلفية
 * باش المحتوى ما يبقاش قديم بالشهور عند الطالب اللي ما كيسحبش للأسفل.
 *
 * القاعدة: مرة وحدة فالنهار لكل شاشة (مفتاح)، ماشي فكل فتحة.
 * إلا فشلت القراية ما كيتدير والو: المحتوى المحفوظ كيبقى كيبان، بلا رسالة خطأ.
 */
object DailyRefresh {

    private const val PREFS = "daily_refresh"
    private var prefs: android.content.SharedPreferences? = null

    fun init(c: Context) {
        prefs = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    /** واش خاصنا نديرو التحديث اليومي لهاد الشاشة دابا؟ كيسجل النهار إلا رجع true */
    fun claim(c: Context, key: String): Boolean {
        val p = prefs ?: c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).also { prefs = it }
        val today = today()
        val last = p.getLong(key, 0L)
        if (last == today) return false
        p.edit().putLong(key, today).apply()
        return true
    }

    /** نهار محلي كرقم: كيتغير مع منتصف الليل ديال الهاتف */
    private fun today(): Long {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 1000L + cal.get(Calendar.DAY_OF_YEAR)
    }
}
