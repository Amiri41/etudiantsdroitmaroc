package com.etudiantsdroitmaroc.app.utils

import android.content.Context

/**
 * إعدادات الدردشة العامة ديال المستعمل فهاد الهاتف (ماشي خاصة بمحادثة وحدة).
 * "إشعارات القراءة": إلا طفّاها، التطبيق ما كيكتبش "تقرات" فحتى رسالة، وما كيبينش
 * نجمة القراية فـالرسائل اللي صيفط (بحال واتساب: اللي كيخبي القراية ما كيشوفش حتى هو).
 */
object ChatPrefs {

    private const val FILE = "chat_prefs"
    private const val KEY_READ_RECEIPTS = "read_receipts"

    fun readReceiptsEnabled(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(KEY_READ_RECEIPTS, true)

    fun setReadReceiptsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_READ_RECEIPTS, enabled).apply()
    }
}
