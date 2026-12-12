package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** عنصر من "آخر ما تصفحتي" */
data class RecentItem(
    val id: String = "",
    val title: String = "",
    val type: String = "pdf", // pdf | video
    val subjectId: String = "",
    val localPath: String = "",
    val remoteUrl: String = "",
    val description: String = "",
    val youtubeId: String = "",
    val time: Long = 0L
)

/**
 * كيحفظ آخر الملفات والفيديوهات اللي حلّ المستخدم فالتلفون (SharedPreferences)،
 * باش الرئيسية تقدر تقول ليه منين يكمل. ما كاين حتى اتصال بالشبكة.
 */
object RecentStore {

    private const val PREF = "home_recent"
    private const val KEY = "items"
    private const val MAX = 6

    fun record(context: Context, item: RecentItem) {
        try {
            val list = list(context).filterNot { it.id == item.id && it.id.isNotEmpty() }.toMutableList()
            list.add(0, item.copy(time = System.currentTimeMillis()))
            val arr = JSONArray()
            list.take(MAX).forEach { i ->
                arr.put(
                    JSONObject()
                        .put("id", i.id)
                        .put("title", i.title)
                        .put("type", i.type)
                        .put("subjectId", i.subjectId)
                        .put("localPath", i.localPath)
                        .put("remoteUrl", i.remoteUrl)
                        .put("description", i.description)
                        .put("youtubeId", i.youtubeId)
                        .put("time", i.time)
                )
            }
            context.applicationContext
                .getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit().putString(KEY, arr.toString()).apply()
        } catch (_: Exception) {
        }
    }

    fun list(context: Context): List<RecentItem> {
        val out = ArrayList<RecentItem>()
        try {
            val raw = context.applicationContext
                .getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .getString(KEY, null) ?: return out
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(
                    RecentItem(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        type = o.optString("type", "pdf"),
                        subjectId = o.optString("subjectId"),
                        localPath = o.optString("localPath"),
                        remoteUrl = o.optString("remoteUrl"),
                        description = o.optString("description"),
                        youtubeId = o.optString("youtubeId"),
                        time = o.optLong("time")
                    )
                )
            }
        } catch (_: Exception) {
        }
        return out
    }
}
