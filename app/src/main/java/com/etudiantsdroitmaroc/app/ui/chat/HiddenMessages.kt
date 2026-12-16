package com.etudiantsdroitmaroc.app.ui.chat

import android.content.Context

/**
 * "حذف عندي": رسائل مخبية غير عندي أنا فالهاتف.
 * ما كتمسحش من السيرفر، وما كيتأثرش الطرف الآخر، وكتفضل مخبية حتى بعد ما يتعاود التحميل.
 */
object HiddenMessages {

    private const val PREFS = "chat_hidden_msgs"

    private fun key(threadId: String) = "hidden_$threadId"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun ids(context: Context, threadId: String): MutableSet<String> =
        (prefs(context).getStringSet(key(threadId), emptySet()) ?: emptySet()).toMutableSet()

    fun hide(context: Context, threadId: String, messageId: String) {
        if (messageId.isEmpty()) return
        val ids = ids(context, threadId).apply { add(messageId) }
        prefs(context).edit().putStringSet(key(threadId), ids).apply()
    }

    /** ملي كيمسح المحادثة كاملة عندو، ما بقاش معنى للرسائل المخبية */
    fun clear(context: Context, threadId: String) {
        prefs(context).edit().remove(key(threadId)).apply()
    }
}
