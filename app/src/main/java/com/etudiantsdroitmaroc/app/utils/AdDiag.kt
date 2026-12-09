package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * تسجيل بسيط (Firebase Analytics) باش نعرفو علاش الإعلانات ما كيبانوش:
 * ad_ok / ad_fail (نوع الإعلان + كود الخطأ) و consent_state. ما كيتسجل حتى معطى شخصي.
 */
object AdDiag {
    fun log(context: Context, name: String, kind: String, code: Int = -1, extra: String = "") {
        try {
            val b = Bundle()
            b.putString("ad_kind", kind)
            b.putInt("ad_code", code)
            if (extra.isNotEmpty()) b.putString("ad_info", extra.take(90))
            FirebaseAnalytics.getInstance(context.applicationContext).logEvent(name, b)
        } catch (_: Throwable) {
        }
    }
}
