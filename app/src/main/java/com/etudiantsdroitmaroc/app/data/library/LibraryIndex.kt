package com.etudiantsdroitmaroc.app.data.library

import com.etudiantsdroitmaroc.app.data.model.PdfDocument
import org.json.JSONObject

/** فصل من الفهرس المحلي */
data class IndexChapter(
    val id: String,
    val section: String,
    val name: String,
    val order: Int
)

/** مادة من الفهرس المحلي */
data class IndexSubject(
    val id: String,
    val name: String,
    val section: String,
    val chapterId: String,
    val icon: String,
    val order: Int,
    /** الوحدات (parcours) اللي كتنتامي ليها المادة - فارغة إلا ماكانتش */
    val parcoursIds: List<String> = emptyList()
)

/** وحدة (parcours) من الفهرس المحلي */
data class IndexParcours(
    val id: String,
    val name: String,
    val section: String,
    val chapterId: String,
    val order: Int,
    /** "ar" ولا "fr" */
    val lang: String,
    val active: Boolean
)

/**
 * فهرس المكتبة كامل (الفصول + المواد + ملفات PDF) كيتحمل مرة وحدة من السيرفر
 * وكيتقرا محليا. هكذا التنقل فالتطبيق ما كيديرش حتى قراية فـ Firestore.
 *
 * الملفات المخبية والمواد/الفصول المطفية كيتحيدو من الفهرس وقت البناء.
 */
class LibraryIndex(
    val version: Long,
    val builtAt: Long,
    val chapters: List<IndexChapter>,
    val subjects: List<IndexSubject>,
    val pdfs: Map<String, List<PdfDocument>>,
    val raw: String,
    /** الوحدات (parcours) - فارغة إلا كان الفهرس قديم ما فيهاش */
    val parcours: List<IndexParcours> = emptyList()
) {

    fun chaptersForSection(section: String): List<IndexChapter> =
        chapters.filter { it.section == section }.sortedBy { it.order }

    fun subjectsForChapter(chapterId: String, section: String): List<IndexSubject> =
        subjects.filter { it.chapterId == chapterId && it.section == section }.sortedBy { it.order }

    fun pdfsForSubject(subjectId: String): List<PdfDocument> = pdfs[subjectId] ?: emptyList()

    /** الوحدات النشيطة ديال فصل معين، مرتبة بـ orderIndex */
    fun parcoursForChapter(chapterId: String): List<IndexParcours> =
        parcours.filter { it.chapterId == chapterId && it.active }.sortedBy { it.order }

    /** المواد اللي كتنتامي لوحدة معينة */
    fun subjectsForParcours(parcoursId: String): List<IndexSubject> =
        subjects.filter { parcoursId in it.parcoursIds }.sortedBy { it.order }

    /** المواد اللي ما مرتبطة بحتى وحدة نشيطة فهاد الفصل (تظهر تحت «وحدات أخرى») */
    fun subjectsWithoutParcours(chapterId: String, section: String): List<IndexSubject> {
        val activeIds = parcoursForChapter(chapterId).map { it.id }.toSet()
        return subjectsForChapter(chapterId, section).filter { s -> s.parcoursIds.none { it in activeIds } }
    }

    /** الماستر + الدكتوراه + المواضيع العامة فقائمة وحدة (زر «بحوث ومقالات») */
    fun pdfsForSections(sections: List<String>): List<PdfDocument> {
        val order = sections.withIndex().associate { it.value to it.index }
        return subjects
            .filter { order.containsKey(it.section) }
            .sortedWith(compareBy({ order[it.section] ?: 0 }, { it.order }))
            .flatMap { pdfsForSubject(it.id) }
    }

    companion object {
        /**
         * كيقرا الفهرس من JSON. كيرجع null إلا كان الملف مقطوع ولا ماشي صالح،
         * باش التطبيق يرجع للطريق القديم (Firestore) بلا ما يطيح.
         */
        fun parse(text: String): LibraryIndex? {
            return try {
                val root = JSONObject(text)
                val version = root.optLong("v", 0L)
                if (version <= 0L) return null

                val chapters = ArrayList<IndexChapter>()
                val chaptersArr = root.optJSONArray("chapters")
                if (chaptersArr != null) {
                    for (i in 0 until chaptersArr.length()) {
                        val o = chaptersArr.getJSONObject(i)
                        val id = o.optString("id")
                        if (id.isEmpty()) continue
                        chapters.add(
                            IndexChapter(
                                id = id,
                                section = o.optString("section"),
                                name = o.optString("name"),
                                order = o.optInt("order", 0)
                            )
                        )
                    }
                }

                val subjects = ArrayList<IndexSubject>()
                val subjectsArr = root.optJSONArray("subjects")
                if (subjectsArr != null) {
                    for (i in 0 until subjectsArr.length()) {
                        val o = subjectsArr.getJSONObject(i)
                        val id = o.optString("id")
                        if (id.isEmpty()) continue
                        val parcoursIds = ArrayList<String>()
                        o.optJSONArray("parcoursIds")?.let { arr ->
                            for (j in 0 until arr.length()) {
                                val pid = arr.optString(j)
                                if (pid.isNotEmpty()) parcoursIds.add(pid)
                            }
                        }
                        subjects.add(
                            IndexSubject(
                                id = id,
                                name = o.optString("name"),
                                section = o.optString("section"),
                                chapterId = o.optString("chapterId"),
                                icon = o.optString("icon"),
                                order = o.optInt("order", 0),
                                parcoursIds = parcoursIds
                            )
                        )
                    }
                }

                val pdfs = HashMap<String, List<PdfDocument>>()
                val pdfsObj = root.optJSONObject("pdfs")
                if (pdfsObj != null) {
                    val keys = pdfsObj.keys()
                    while (keys.hasNext()) {
                        val subjectId = keys.next()
                        val arr = pdfsObj.optJSONArray(subjectId) ?: continue
                        val list = ArrayList<PdfDocument>(arr.length())
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            val id = o.optString("id")
                            if (id.isEmpty()) continue
                            list.add(
                                PdfDocument(
                                    id = id,
                                    subjectId = subjectId,
                                    title = o.optString("title"),
                                    storageUrl = o.optString("url"),
                                    coverImageUrl = o.optString("cover"),
                                    description = o.optString("desc"),
                                    fileSizeKb = o.optLong("kb", 0L),
                                    isNew = o.optBoolean("new", false),
                                    uploadedAt = o.optLong("at", 0L),
                                    linkOnly = o.optBoolean("link", false),
                                    hidden = false
                                )
                            )
                        }
                        pdfs[subjectId] = list
                    }
                }

                val parcours = ArrayList<IndexParcours>()
                val parcoursArr = root.optJSONArray("parcours")
                if (parcoursArr != null) {
                    for (i in 0 until parcoursArr.length()) {
                        val o = parcoursArr.getJSONObject(i)
                        val id = o.optString("id")
                        if (id.isEmpty()) continue
                        parcours.add(
                            IndexParcours(
                                id = id,
                                name = o.optString("name"),
                                section = o.optString("section"),
                                chapterId = o.optString("chapterId"),
                                order = o.optInt("orderIndex", 0),
                                lang = o.optString("lang", "ar"),
                                active = o.optBoolean("active", true)
                            )
                        )
                    }
                }

                LibraryIndex(version, root.optLong("builtAt", 0L), chapters, subjects, pdfs, text, parcours)
            } catch (e: Exception) {
                null
            }
        }
    }
}
