package com.etudiantsdroitmaroc.app.utils

/**
 * مطابقة "فين ما كانت الكلمة" محليا: كنطبعو النص (حروف كبيرة/صغيرة، التشكيل،
 * أشكال الألف والهمزة، التاء المربوطة، الياء) ومن بعد كنقلبو على contains.
 */
object SearchText {

    fun fold(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '\u064B'..'\u0652' -> Unit                 // تشكيل
                '\u0623', '\u0625', '\u0622' -> sb.append('ا') // أ إ آ
                '\u0649' -> sb.append('ي')                       // ى
                '\u0629' -> sb.append('ه')                       // ة
                '\u0624' -> sb.append('و')                       // ؤ
                '\u0626' -> sb.append('ي')                       // ئ
                else -> sb.append(ch)
            }
        }
        return sb.toString().lowercase().trim()
    }

    /** needle خاصو يكون مطبوع من قبل بـ fold */
    fun matches(haystack: String?, foldedNeedle: String): Boolean {
        if (foldedNeedle.isEmpty()) return false
        if (haystack.isNullOrEmpty()) return false
        return fold(haystack).contains(foldedNeedle)
    }
}
