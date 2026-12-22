package com.etudiantsdroitmaroc.app.data.remote

import com.etudiantsdroitmaroc.app.data.model.Chapter
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

/** فصول خاصة بشجرة الفيديوهات فقط - مستقلة تماما عن فصول مواد الـ PDF */
class VideoChaptersRepository {

    private val firestore = Firebase.firestore

    suspend fun getChaptersForSection(section: String, source: Source = Source.DEFAULT): List<Chapter> {
        val snapshot = firestore.collection("videoChapters")
            .whereEqualTo("section", section)
            .get(source)
            .await()
        return snapshot.toObjects<Chapter>()
            .filter { it.active }
            .sortedBy { it.orderIndex }
    }

    /** فصل فيديو واحد بالمعرّف (باش نعرفو ترتيبو ونطابقوه مع فصل الـ PDF) */
    suspend fun getChapter(chapterId: String, source: Source = Source.DEFAULT): Chapter? {
        if (chapterId.isBlank()) return null
        val doc = firestore.collection("videoChapters").document(chapterId).get(source).await()
        return if (doc.exists()) doc.toObject(Chapter::class.java) else null
    }
}
