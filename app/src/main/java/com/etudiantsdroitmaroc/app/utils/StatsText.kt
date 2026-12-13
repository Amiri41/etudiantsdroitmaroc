package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.remote.ForumRepository

/**
 * نص العدادات فـ«حسابي» والبروفيل.
 * - رقم من السيرفر = مؤكد (حتى إلا كان 0).
 * - «آخر تحديث» كيتكتب غير إلا كان عندنا رقم من عدّ سيرفر ناجح قبل، محتفظ بيه فهاد الجلسة.
 *   الكاش ما كيتستعملش: يقدر يكون ناقص ولا قديم.
 * - بلا رقم سابق = «غير متاح».
 */
object StatsText {

    const val LOADING = "…"

    /** آخر رقم مؤكد لكل عداد، المفتاح "posts:<uid>" / "friends:<uid>" */
    private val lastKnown = HashMap<String, Long>()

    fun key(kind: String, uid: String) = "$kind:$uid"

    fun format(
        context: Context,
        statKey: String,
        result: ForumRepository.CountResult,
        one: String,
        two: String,
        few: String,
        many: String
    ): String = when (result) {
        is ForumRepository.CountResult.Server -> {
            // المصدر الوحيد لـ«آخر تحديث»
            lastKnown[statKey] = result.value
            Plural.stats(result.value.toInt(), one, two, few, many)
        }
        ForumRepository.CountResult.Failed -> {
            val known = lastKnown[statKey]
            if (known != null) {
                context.getString(
                    R.string.stat_cached_suffix,
                    Plural.stats(known.toInt(), one, two, few, many)
                )
            } else {
                context.getString(R.string.stat_unavailable)
            }
        }
    }
}
