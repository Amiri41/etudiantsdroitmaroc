package com.etudiantsdroitmaroc.app.utils

import android.os.SystemClock

/**
 * كابح للقراءات من السيرفر: كل مفتاح عندو وقت آخر مرة قرى من السيرفر،
 * وحتى يدوز الوقت المحدد ما كنعاودوش نقراو.
 *
 * علاش: التطبيق كان كيعاود يقرا نفس اللوائح (فصول، مواد، ملفات، محادثات)
 * من السيرفر فكل مرة تتحل فيها الشاشة، وهادشي هو اللي كياكل الكوطا اليومية.
 * الكاش المحلي ديال Firestore كيبقى هو المصدر فالوسط، والسيرفر كيتسأل غير
 * مرة فكل مدة قصيرة (ولا فاش الكاش خاوي).
 */
object ReadThrottle {

    private val lastServerRead = HashMap<String, Long>()

    /** واش خاصنا نقراو من السيرفر دابا؟ كيسجل الوقت إلا رجع true */
    fun shouldHitServer(key: String, ttlMs: Long = DEFAULT_TTL_MS): Boolean {
        val now = SystemClock.elapsedRealtime()
        val prev = lastServerRead[key]
        if (prev != null && now - prev < ttlMs) return false
        lastServerRead[key] = now
        return true
    }

    /** كيخلي المرة الجاية تقرا من السيرفر (بعد تعديل، ولا pull-to-refresh) */
    fun invalidate(key: String) {
        lastServerRead.remove(key)
    }

    fun invalidateAll() {
        lastServerRead.clear()
    }

    /** 5 دقايق: اللوائح ما كتتبدلش بزاف، والكاش كيبقى يبان فوري */
    const val DEFAULT_TTL_MS = 5 * 60 * 1000L
}
