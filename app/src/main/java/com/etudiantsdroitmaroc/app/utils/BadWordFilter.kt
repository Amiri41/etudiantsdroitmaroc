package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import com.etudiantsdroitmaroc.app.R

/**
 * فلتر الكلام الماشي مناسب. كيخدم كامل على التلفون بلا إنترنت:
 * - كيقرا اللائحة من res/raw/bad_words.txt مرة وحدة.
 * - كيطبع النص (نحيد التشكيل والمد، نوحد الألف/التاء/الياء، نعاودو الحروف المكررة،
 *   نحيّد الفراغات والرموز اللي كيستعملو باش يهربو من الفلتر).
 * - كيقارن الكلمات كاملة، و2-3 كلمات ملصقين، وكيقلب على الكلمات المدسوسة.
 *
 * ما كيبدلش النص: غير كيرجع أول كلمة لقاها باش الشاشة تقول للمستخدم يبدلها.
 */
object BadWordFilter {

    @Volatile
    private var words: Set<String> = emptySet()

    @Volatile
    private var ready = false

    private val DIACRITICS =
        Regex("[\\u064B-\\u0652\\u0670\\u06D6-\\u06ED\\u0640\\u200C\\u200D\\uFEFF]")
    private val REPEAT = Regex("(\\p{L})\\1{2,}")
    private val NON_WORD = Regex("[^\\p{L}\\p{N}]")
    private val SEPARATORS = Regex("[^\\p{L}\\p{N}]+")

    private fun ensureLoaded(context: Context) {
        if (ready) return
        synchronized(this) {
            if (ready) return
            val set = HashSet<String>()
            try {
                context.applicationContext.resources.openRawResource(R.raw.bad_words)
                    .bufferedReader()
                    .useLines { lines ->
                        lines.forEach { line ->
                            val raw = line.trim()
                            if (raw.isNotEmpty() && !raw.startsWith("#")) {
                                val w = normalize(raw)
                                if (w.length >= 2) set.add(w)
                            }
                        }
                    }
            } catch (_: Exception) {
                // إلا ما قدرناش نقراو اللائحة، الفلتر كيبقى خاوي وماشي كيمنع والو
            }
            words = set
            ready = true
        }
    }

    /** تطبيع الكلمة: تشكيل، مد، همزات، تاء مربوطة، ياء، حروف مكررة، رموز وفراغات */
    fun normalize(input: String): String {
        var s = input.lowercase()
        s = DIACRITICS.replace(s, "")
        s = s.replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
        s = REPEAT.replace(s) { m -> m.groupValues[1] + m.groupValues[1] }
        return NON_WORD.replace(s, "")
    }

    /**
     * كيرجع أول كلمة ممنوعة لقاها فالنص، ولا null إلا كان النص نقي.
     */
    fun firstHit(context: Context, text: String): String? {
        if (text.isBlank()) return null
        ensureLoaded(context)
        val list = words
        if (list.isEmpty()) return null

        val tokens = text.split(SEPARATORS).filter { it.isNotEmpty() }

        // 1) كلمة كاملة
        for (t in tokens) {
            val n = normalize(t)
            if (n.length >= 2 && list.contains(n)) return t
        }

        // 2) جوج ولا تلات كلمات ملصقين
        for (size in 2..3) {
            if (tokens.size < size) break
            for (i in 0..(tokens.size - size)) {
                val joined = StringBuilder()
                for (k in i until i + size) joined.append(normalize(tokens[k]))
                val candidate = joined.toString()
                if (candidate.length >= 4 && list.contains(candidate)) {
                    return tokens.subList(i, i + size).joinToString(" ")
                }
            }
        }

        // 3) كلمة مدسوسة وسط رموز ولا فراغات (ك ل ب / ك.ل.ب)
        val flat = normalize(text)
        if (flat.length >= 4) {
            for (w in list) {
                if (w.length >= 4 && flat.contains(w)) return w
            }
        }
        return null
    }
}
