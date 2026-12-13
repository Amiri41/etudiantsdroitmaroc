package com.etudiantsdroitmaroc.app.utils

/**
 * جمع الكلمات فالعربية: من 3 حتى 10 جمع، والباقي (0، 1، 2، 11 وفوق) مفرد.
 * كنستعملوها فعدادات المنشور: "3 تعليقات" و"14 إعجاب"، ماشي "3 تعليق".
 */
object Plural {
    fun label(count: Int, singular: String, plural: String): String =
        if (count in 3..10) plural else singular
}
