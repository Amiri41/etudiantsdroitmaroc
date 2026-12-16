package com.etudiantsdroitmaroc.app.data.remote

import com.etudiantsdroitmaroc.app.data.model.Parcours
import com.etudiantsdroitmaroc.app.data.model.Subject
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

/**
 * المسالك (S5/S6) ومواد كل مسلك.
 * كنقراو من Firestore: parcours/{id} و subjects/{id}.parcoursIds.
 * الفلترة (active / section / parcoursIds) كتدار هنا محليا باش ما نحتاجوش فهارس مركبة.
 */
class ParcoursRepository {

    private val firestore = Firebase.firestore

    /** المسالك النشيطة ديال فصل معين، مرتبة */
    suspend fun getParcoursForChapter(chapterId: String, source: Source = Source.DEFAULT): List<Parcours> {
        if (chapterId.isBlank()) return emptyList()
        val snapshot = firestore.collection("parcours")
            .whereEqualTo("chapterId", chapterId)
            .get(source)
            .await()
        return snapshot.toObjects<Parcours>()
            .filter { it.active }
            .sortedBy { it.orderIndex }
    }

    /** المواد النشيطة ديال فصل معين (خاص ولا عام) */
    suspend fun getSubjectsForChapter(
        chapterId: String,
        section: String,
        source: Source = Source.DEFAULT
    ): List<Subject> {
        if (chapterId.isBlank()) return emptyList()
        val snapshot = firestore.collection("subjects")
            .whereEqualTo("chapterId", chapterId)
            .get(source)
            .await()
        return snapshot.toObjects<Subject>()
            .filter { it.active && it.section == section }
            .sortedBy { it.orderIndex }
    }
}
