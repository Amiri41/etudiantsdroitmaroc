package com.etudiantsdroitmaroc.app.utils

import android.content.Context

/**
 * الأبحاث الأخيرة: محلية فـ SharedPreferences، آخر 8، بلا ما نحتاجو سيرفر.
 */
class SearchHistory(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("search_history", Context.MODE_PRIVATE)

    fun all(): List<String> =
        prefs.getString(KEY, "").orEmpty()
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    fun add(query: String) {
        val q = query.trim()
        if (q.length < 2) return
        val list = all().toMutableList()
        list.removeAll { it.equals(q, ignoreCase = true) }
        list.add(0, q)
        save(list.take(MAX))
    }

    fun remove(query: String) {
        val list = all().toMutableList()
        list.removeAll { it == query }
        save(list)
    }

    fun clear() = save(emptyList())

    private fun save(list: List<String>) {
        prefs.edit().putString(KEY, list.joinToString("\n")).apply()
    }

    companion object {
        private const val KEY = "recent"
        private const val MAX = 8
    }
}
