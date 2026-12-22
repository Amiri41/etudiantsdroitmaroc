package com.etudiantsdroitmaroc.app.utils

/**
 * جمع الكلمات فالعربية: من 3 حتى 10 جمع، والباقي (0، 1، 2، 11 وفوق) مفرد.
 * كنستعملوها فعدادات المنشور: "3 تعليقات" و"14 إعجاب"، ماشي "3 تعليق".
 */
object Plural {
    fun label(count: Int, singular: String, plural: String): String =
        if (count in 3..10) plural else singular

    /**
     * صيغة عربية كاملة: مفرد، مثنى، جمع (3-10)، و11-99.
     * كنستعملوها فالعدادات اللي كيتقراو كجملة كاملة (حسابي: «3 منشورات»، «14 منشورا»، «منشوران»).
     */
    fun stats(count: Int, one: String, two: String, few: String, many: String): String {
        val n = if (count < 0) 0 else count
        val r = n % 100
        val word = when {
            r == 1 -> one
            r == 2 -> two
            r in 3..10 -> few
            r in 11..99 -> many
            else -> one
        }
        return "$n $word"
    }
}
