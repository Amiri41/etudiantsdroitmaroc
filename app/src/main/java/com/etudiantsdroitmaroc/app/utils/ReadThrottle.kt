package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock

/**
 * كابح للقراءات من السيرفر: كل مفتاح عندو وقت آخر مرة قرى من السيرفر،
 * وحتى يدوز الوقت المحدد ما كنعاودوش نقراو.
 *
 * علاش: التطبيق كان كيعاود يقرا نفس اللوائح (فصول، مواد، ملفات، محادثات)
 * من السيرفر فكل مرة تتحل فيها الشاشة، وهادشي هو اللي كياكل الكوطا اليومية.
 * الكاش المحلي ديال Firestore كيبقى هو المصدر فالوسط، والسيرفر كيتسأل غير
 * مرة فكل مدة قصيرة (ولا فاش الكاش خاوي).
 *
 * الوقت كيتسجل فالهاتف (SharedPreferences) ماشي غير فالذاكرة: إلا سد التطبيق
 * وعاود تحل، الكابح كيبقى شاد بلاصتو، وإلا كان كل فتحة جديدة كترجع تقرا من السيرفر.
 */
object ReadThrottle {

    private const val PREFS = "read_throttle"
    private var prefs: SharedPreferences? = null

    /** كيتنادى مرة وحدة فـ EtudiantsApp.onCreate */
    fun init(c: Context) {
        prefs = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    /** واش خاصنا نقراو من السيرفر دابا؟ كيسجل الوقت إلا رجع true */
    fun shouldHitServer(key: String, ttlMs: Long = DEFAULT_TTL_MS): Boolean {
        val now = System.currentTimeMillis()
        val last = prefs?.getLong(key, 0L) ?: 0L
        // آخر قراية قريبة (وما كانتش ساعة الهاتف رجعت للوراء): ما نقراوش
        if (last > 0L && now >= last && now - last < ttlMs) return false
        prefs?.edit()?.putLong(key, now)?.apply()
        return true
    }

    /** كيخلي المرة الجاية تقرا من السيرفر (بعد تعديل، ولا pull-to-refresh) */
    fun invalidate(key: String) {
        prefs?.edit()?.remove(key)?.apply()
    }

    fun invalidateAll() {
        prefs?.edit()?.clear()?.apply()
    }

    /** 5 دقايق: اللوائح ما كتتبدلش بزاف، والكاش كيبقى يبان فوري */
    const val DEFAULT_TTL_MS = 5 * 60 * 1000L

    /** 60 دقيقة: محتوى الملفات والمواد كيتبدل شي مرات فالسيمانة، ماشي كل ساعة */
    const val CONTENT_TTL_MS = 60 * 60 * 1000L
}
