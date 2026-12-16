package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.content.SharedPreferences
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
    private const val DAY_MS = 24L * 60L * 60L * 1000L
    private var prefs: SharedPreferences? = null

    fun init(c: Context) {
        prefs = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    private fun store(c: Context): SharedPreferences =
        prefs ?: c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).also { prefs = it }

    /** واش خاصنا نديرو التحديث اليومي لهاد الشاشة دابا؟ كيسجل النهار إلا رجع true */
    fun claim(c: Context, key: String): Boolean {
        val p = store(c)
        val today = today()
        val last = p.getLong(key, 0L)
        if (last == today) return false
        p.edit().putLong(key, today).apply()
        return true
    }

    /** كنسجلو وقت آخر قراية ناجحة من السيرفر لهاد الشاشة (باش نبينو سطر صادق إلا قدم) */
    fun markRefreshed(c: Context, key: String) {
        store(c).edit().putLong("t:$key", System.currentTimeMillis()).apply()
    }

    /**
     * سطر صادق إلا كان المعروض على الشاشة من الكاش وقديم أكثر من نهار.
     * null = ما كتبينش حتى شي حاجة (تحديث النهار، ولا ما عندناش وقت مسجل).
     */
    fun staleLine(c: Context, key: String): String? {
        val last = store(c).getLong("t:$key", 0L)
        if (last <= 0L) return null
        val age = System.currentTimeMillis() - last
        if (age < DAY_MS) return null
        val days = (age / DAY_MS).toInt()
        return if (days <= 1) "آخر تحديث قبل يوم" else "آخر تحديث قبل $days أيام"
    }

    /** نهار محلي كرقم: كيتغير مع منتصف الليل ديال الهاتف */
    private fun today(): Long {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 1000L + cal.get(Calendar.DAY_OF_YEAR)
    }
}
