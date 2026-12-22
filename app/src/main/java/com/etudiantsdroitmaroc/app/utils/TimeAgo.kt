package com.etudiantsdroitmaroc.app.utils

/**
 * "قبل 3 ساعات"، "أمس"... بالعربية، بنفس قاعدة الجمع: 3 حتى 10 جمع، والباقي مفرد.
 */
object TimeAgo {

    fun label(ts: Long): String {
        if (ts <= 0L) return ""
        val minutes = (System.currentTimeMillis() - ts) / 60000L
        return when {
            minutes < 1L -> "الآن"
            minutes < 60L -> "قبل " + minutes + " " + Plural.label(minutes.toInt(), "دقيقة", "دقائق")
            minutes < 1440L -> {
                val h = (minutes / 60L).toInt()
                "قبل " + h + " " + Plural.label(h, "ساعة", "ساعات")
            }
            minutes < 2880L -> "أمس"
            minutes < 43200L -> {
                val d = (minutes / 1440L).toInt()
                "قبل " + d + " " + Plural.label(d, "يوم", "أيام")
            }
            else -> {
                val m = (minutes / 43200L).toInt()
                "قبل " + m + " " + Plural.label(m, "شهر", "أشهر")
            }
        }
    }

    /** صيغة عدد الأصدقاء المشتركين: واحد / جوج / رقم + جمع */
    fun mutual(count: Int): String = when (count) {
        0 -> ""
        1 -> "صديق واحد مشترك"
        2 -> "صديقان مشتركان"
        else -> count.toString() + " " + Plural.label(count, "صديق مشترك", "أصدقاء مشتركين")
    }
}
