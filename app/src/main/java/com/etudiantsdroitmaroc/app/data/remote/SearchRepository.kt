package com.etudiantsdroitmaroc.app.data.remote

import com.etudiantsdroitmaroc.app.data.model.ForumGroup
import com.etudiantsdroitmaroc.app.data.model.Post
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.utils.SearchText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

/**
 * البحث محليا: Firestore ما عندوش بحث نصي، فكنجيبو مجموعة محدودة مرة وحدة فالجلسة
 * وكنقلبو فيها على "الكلمة فين ما كانت" (title + content للمنشورات، name للمستخدمين،
 * name + description للمجموعات).
 *
 * الحدود: آخر POSTS_LIMIT منشور، أول USERS_LIMIT مستخدم، أول GROUPS_LIMIT مجموعة.
 * اللي برا هاد الحدود ما كيتلقاش — التفاصيل فالريبور.
 */
class SearchRepository {

    private val firestore = Firebase.firestore
    private val db get() = FirebaseFirestore.getInstance()
    private val myUid get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    private var postsCache: List<Post>? = null
    private var usersCache: List<UserProfile>? = null
    private var groupsCache: List<ForumGroup>? = null

    companion object {
        const val POSTS_LIMIT = 300L
        const val USERS_LIMIT = 500L
        const val GROUPS_LIMIT = 200L
    }

    /** كنحمو الشاشة قبل ما يكتب، باش أول بحث يلقى الداتا واجدة */
    suspend fun warmUp() {
        ensurePosts()
        ensureUsers()
        ensureGroups()
    }

    private suspend fun ensurePosts(): List<Post> {
        postsCache?.let { return it }
        val list = try {
            firestore.collection("posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(POSTS_LIMIT)
                .get().await()
                .toObjects<Post>()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            emptyList()
        }
        postsCache = list
        return list
    }

    private suspend fun ensureUsers(): List<UserProfile> {
        usersCache?.let { return it }
        val list = try {
            firestore.collection("users")
                .orderBy("name")
                .limit(USERS_LIMIT)
                .get().await()
                .toObjects<UserProfile>()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            emptyList()
        }
        usersCache = list
        return list
    }

    private suspend fun ensureGroups(): List<ForumGroup> {
        groupsCache?.let { return it }
        val list = try {
            // نفس التقسيم ديال اللائحة: العامة، واللي أنا عضو فيها.
            // استعلام واحد بلا شرط كيترفض كامل ملي كيرجع مجموعة خاصة ماشي أنا عضو فيها.
            val publicDocs = firestore.collection("forum_groups")
                .whereEqualTo("isPrivate", false)
                .orderBy("name")
                .limit(GROUPS_LIMIT)
                .get().await()
                .toObjects<ForumGroup>()
            val mineDocs = firestore.collection("forum_groups")
                .whereArrayContains("memberUids", myUid)
                .orderBy("name")
                .limit(GROUPS_LIMIT)
                .get().await()
                .toObjects<ForumGroup>()
            (publicDocs + mineDocs).distinctBy { it.id }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            emptyList()
        }
        groupsCache = list
        return list
    }

    suspend fun searchPeople(query: String, limit: Int = 30): List<UserProfile> {
        val needle = SearchText.fold(query)
        if (needle.isEmpty()) return emptyList()
        return ensureUsers()
            .filter { it.uid != myUid && SearchText.matches(it.name, needle) }
            .take(limit)
    }

    suspend fun searchPosts(query: String, limit: Int = 30): List<Post> {
        val needle = SearchText.fold(query)
        if (needle.isEmpty()) return emptyList()
        return ensurePosts()
            // ما كاينش حقل title: السطر الأول من content هو العنوان، فالبحث فـ content كيغطي الجوج
            .filter { visible(it) && SearchText.matches(it.content, needle) }
            .take(limit)
    }

    suspend fun searchGroups(query: String, limit: Int = 30): List<ForumGroup> {
        val needle = SearchText.fold(query)
        if (needle.isEmpty()) return emptyList()
        return ensureGroups()
            .filter { SearchText.matches(it.name, needle) || SearchText.matches(it.description, needle) }
            .take(limit)
    }

    /** تصنيف من تصنيفات المنتدى: سؤال / ملخص / إعلان / نقاش (محلي، فوق نفس الكاش) */
    suspend fun postsByCategory(category: String, limit: Int = 30): List<Post> {
        return ensurePosts()
            .filter { visible(it) && it.category == category }
            .take(limit)
    }

    /** نفس قاعدة الفيد: منشورات "الأصدقاء فقط" كتبان غير لصاحبها */
    private fun visible(post: Post): Boolean =
        post.visibility != "friends" || post.authorUid == myUid

    /** العلاقة الحقيقية بيني وبين هاد المستخدم */
    suspend fun relationship(uid: String): Rel {
        val me = myUid
        if (me.isEmpty() || me == uid) return Rel.SELF
        return try {
            val friend = db.collection("users").document(me)
                .collection("friends").document(uid).get().await().exists()
            if (friend) return Rel.FRIEND
            val pending = db.collection("users").document(uid)
                .collection("incoming_requests").document(me).get().await().exists()
            if (pending) Rel.PENDING else Rel.NONE
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Rel.NONE
        }
    }

    /** أشخاص مقترحون: أول المستخدمين من الكاش، بلا راسي */
    suspend fun suggestedPeople(limit: Int = 3): List<UserProfile> {
        return ensureUsers().filter { it.uid != myUid }.take(limit)
    }

    enum class Rel { NONE, PENDING, FRIEND, SELF }
}
