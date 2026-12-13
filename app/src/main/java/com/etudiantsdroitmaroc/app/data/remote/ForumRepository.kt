package com.etudiantsdroitmaroc.app.data.remote

import com.etudiantsdroitmaroc.app.data.model.Comment
import com.etudiantsdroitmaroc.app.data.model.Post
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import com.etudiantsdroitmaroc.app.utils.getFast
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class ForumRepository {

    private val firestore = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()

    companion object {
        /** حجم صفحة المنشورات: 10 (باش قراءات الخطة المجانية تكفي) */
        const val PAGE_SIZE = 10L

        /** حجم صفحة التعليقات: 20 */
        const val COMMENTS_PAGE_SIZE = 20L
    }

    /** صفحة من المنشورات + مؤشر (آخر مستند) + واش كاين المزيد */
    data class PostPage(val posts: List<Post>, val cursor: DocumentSnapshot?, val hasMore: Boolean)

    /**
     * صفحة من 10 منشورات من بعد [cursor].
     * [source]: CACHE = كتقرا غير من الكاش (بلا ما تتحسب قراءات)، SERVER = من السيرفر، null = getFast.
     * منشورات المجموعات كتنحى، والمنشور المثبت كيبقى فوق الجميع.
     */
    suspend fun getPostsPage(
        cursor: DocumentSnapshot? = null,
        source: Source? = null
    ): PostPage {
        val base = firestore.collection("posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
        val want = PAGE_SIZE.toInt()
        val out = mutableListOf<Post>()
        var last: DocumentSnapshot? = cursor
        var hasMore = false
        var rounds = 0
        // الدورات: إلا كانو منشورات ديال مجموعات كنعاودو باش نكملو الصفحة
        while (rounds++ < 5) {
            val take = (want - out.size) + 1
            var q = base.limit(take.toLong())
            last?.let { q = q.startAfter(it) }
            val docs = (if (source != null) q.get(source).await() else q.getFast()).documents
            if (docs.isEmpty()) { hasMore = false; break }
            var full = false
            for (d in docs) {
                last = d
                val post = d.toObject(Post::class.java) ?: continue
                if (post.groupId.isNotEmpty()) continue
                if (out.size == want) { hasMore = true; full = true; break }
                out.add(post)
            }
            if (full) break
            if (docs.size < take) { hasMore = false; break }
            // كملنا الصفحة وكاين مستند زايد → كاين المزيد (بلا قراءة زايدة)
            if (out.size >= want) { hasMore = true; break }
        }
        val sorted = out.sortedByDescending { it.announcement }
        return PostPage(withLikeCounts(sorted), last, hasMore)
    }

    /**
     * الصفحة الأولى: الكاش أولا (بلا قراءات)، وإلا السيرفر.
     * [forceServer] كيتستعمل غير فالـ pull-to-refresh.
     */
    suspend fun getFirstPostsPage(forceServer: Boolean = false): PostPage {
        if (!forceServer) {
            try {
                val cached = getPostsPage(null, Source.CACHE)
                if (cached.posts.isNotEmpty()) return cached
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
            }
        }
        return getPostsPage(null, Source.SERVER)
    }

    /** منشور واحد (لصفحة التفاصيل): كاش أولا، وإلا السيرفر */
    suspend fun getPost(postId: String, forceServer: Boolean = false): Post? {
        val ref = firestore.collection("posts").document(postId)
        val doc = if (forceServer) ref.get(Source.SERVER).await() else ref.getFast()
        if (!doc.exists()) return null
        return doc.toObject(Post::class.java)?.also { it.id = doc.id }
    }

    /** منشورات مجموعة معينة (مرتبة من الجديد للقديم) */
    suspend fun getGroupPosts(groupId: String): List<Post> {
        val snapshot = firestore.collection("posts")
            .whereEqualTo("groupId", groupId)
            .getFast()
        return withLikeCounts(snapshot.toObjects<Post>().sortedByDescending { it.createdAt })
    }

    suspend fun createPost(
        content: String,
        imageUrl: String = "",
        category: String = "سؤال",
        groupId: String = "",
        linkUrl: String = "",
        linkLabel: String = "",
        announcement: Boolean = false,
        visibility: String = "public"
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(Exception("خاصك تسجل الدخول"))
        return try {
            val post = Post(
                authorUid = user.uid,
                authorName = user.displayName ?: "",
                authorPhotoUrl = user.photoUrl?.toString() ?: "",
                content = content,
                imageUrl = imageUrl,
                category = category,
                groupId = groupId,
                linkUrl = linkUrl,
                linkLabel = linkLabel,
                announcement = announcement,
                visibility = visibility
            )
            val docRef = firestore.collection("posts").document()
            post.id = docRef.id
            docRef.set(post).await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Result.failure(e)
        }
    }

    /** معرّفات أصدقاء المستخدم الحالي (لتبويب "منشورات الأصدقاء") */
    suspend fun getFriendUids(): Set<String> {
        val uid = auth.currentUser?.uid ?: return emptySet()
        val snapshot = firestore.collection("users").document(uid)
            .collection("friends").getFast()
        return snapshot.documents.map { it.id }.toSet()
    }

    /**
     * العدد الإجمالي للمنشورات بلا ما نقراوهم.
     * count aggregation: قراءة وحدة لكل 1000 مستند. ترجع null إلا فشلت (بلا نت ولا صلاحيات).
     */
    suspend fun countPosts(): Long? {
        return try {
            firestore.collection("posts")
                .count()
                .get(com.google.firebase.firestore.AggregateSource.SERVER)
                .await()
                .count
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            null
        }
    }

    /**
     * آخر منشور ديال شي حد (سطر واحد للكارت ديال الصديق).
     * كيحتاج index مركب: posts (authorUid تصاعدي + createdAt تنازلي).
     * إلا ما كانش الـ index، كنرجعو null والخط كيتخبى (بلا ما يطيح شي حاجة).
     */
    suspend fun getLatestPostTitle(uid: String): String? {
        return try {
            val snapshot = firestore.collection("posts")
                .whereEqualTo("authorUid", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(1)
                .getFast()
            val text = snapshot.documents.firstOrNull()?.getString("content").orEmpty().trim()
            if (text.isEmpty()) null else text.lineSequence().first().take(90)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            android.util.Log.e("EDM", "latest post query failed (index?): ${e.message}", e)
            null
        }
    }

    /** عدد منشورات لائحة أصدقاء (whereIn كيقبل 30 فالمكسيموم، كنقسمو لفرق) */
    /** منشورات عضو واحد، من الجديد للقديم (نفس الـ index المركب: authorUid + createdAt) */
    suspend fun getPostsByAuthor(uid: String, limit: Long = 20L): List<Post> {
        return try {
            firestore.collection("posts")
                .whereEqualTo("authorUid", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limit)
                .getFast()
                .toObjects<Post>()
                .let { withLikeCounts(it) }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            android.util.Log.e("EDM", "posts by author failed: ${e.message}", e)
            emptyList()
        }
    }

    /**
     * نتيجة عدّ: يا من السيرفر (رقم مؤكد)، يا ما توصلناش.
     * ما كنقراوش من الكاش: الكاش كيقدر يكون ناقص ولا قديم، و«آخر تحديث» خاصو يجي
     * من عدّ سيرفر ناجح محتفظ بيه فـStatsText، ماشي من الكاش.
     */
    sealed class CountResult {
        data class Server(val value: Long) : CountResult()
        object Failed : CountResult()
    }

    private fun countErrorLabel(e: Throwable): String =
        (e as? com.google.firebase.firestore.FirebaseFirestoreException)?.code?.name
            ?: e.javaClass.simpleName

    /** عدد منشورات عضو واحد (عداد فقط، بلا ما نقراو المنشورات) */
    suspend fun countPostsByAuthor(uid: String): CountResult {
        val query = firestore.collection("posts").whereEqualTo("authorUid", uid).count()
        return aggregateServerOnly(query, "post count")
    }

    /** عدد أصدقاء عضو واحد */
    suspend fun countFriends(uid: String): CountResult {
        val query = firestore.collection("users").document(uid).collection("friends").count()
        return aggregateServerOnly(query, "friend count")
    }

    private suspend fun aggregateServerOnly(
        query: com.google.firebase.firestore.AggregateQuery,
        label: String
    ): CountResult = try {
        CountResult.Server(
            query.get(com.google.firebase.firestore.AggregateSource.SERVER).await().count
        )
    } catch (e: Exception) {
        if (e is kotlinx.coroutines.CancellationException) throw e
        // غير نوع الخطأ: بلا رسالة وبلا معرف، باش ما يتسجلش معطى خاص
        android.util.Log.w("EDM", "$label failed (${countErrorLabel(e)})")
        CountResult.Failed
    }

    suspend fun countPostsByAuthors(uids: Set<String>): Long? {
        if (uids.isEmpty()) return 0L
        var total = 0L
        for (chunk in uids.chunked(30)) {
            val part = try {
                firestore.collection("posts")
                    .whereIn("authorUid", chunk.toList())
                    .count()
                    .get(com.google.firebase.firestore.AggregateSource.SERVER)
                    .await()
                    .count
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                return null
            }
            total += part
        }
        return total
    }

    suspend fun getPostsByUser(uid: String): List<Post> {
        val snapshot = firestore.collection("posts")
            .whereEqualTo("authorUid", uid)
            .getFast()
        return withLikeCounts(snapshot.toObjects<Post>().sortedByDescending { it.createdAt })
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        return try {
            firestore.collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Result.failure(e)
        }
    }

    suspend fun updatePost(postId: String, newContent: String): Result<Unit> {
        return try {
            firestore.collection("posts").document(postId).update("content", newContent).await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Result.failure(e)
        }
    }

    suspend fun toggleLike(postId: String): Boolean {
        val user = auth.currentUser ?: return false
        val likeRef = firestore.collection("posts").document(postId)
            .collection("likes").document(user.uid)
        val postRef = firestore.collection("posts").document(postId)

        val existing = likeRef.get().await()
        return if (existing.exists()) {
            // العدد ما كيتكتبش من الكليان: كيتحسب بـcount فوق وثائق الإعجاب
            likeRef.delete().await()
            false
        } else {
            addLike(postId, "👍")
            true
        }
    }

    /** اختيار تفاعل (👍 ❤️ 😂 😮 😢 😡): كيزيد الإعجاب إلا ما كانش، وإلا كيبدل غير الإيموجي */
    suspend fun setReaction(postId: String, reaction: String) {
        val user = auth.currentUser ?: return
        val likeRef = firestore.collection("posts").document(postId)
            .collection("likes").document(user.uid)
        val existing = likeRef.get().await()
        if (existing.exists()) likeRef.update("reaction", reaction).await()
        else addLike(postId, reaction)
    }

    private suspend fun addLike(postId: String, reaction: String) {
        val user = auth.currentUser ?: return
        val likeRef = firestore.collection("posts").document(postId)
            .collection("likes").document(user.uid)
        likeRef.set(mapOf("likedAt" to System.currentTimeMillis(), "reaction" to reaction)).await()
        try {
            val name = user.displayName?.takeIf { it.isNotBlank() } ?: "شي واحد"
            com.etudiantsdroitmaroc.app.utils.PushNotifier.sendPostActivity(
                postId, "like", "تفاعل جديد على منشورك", "$name تفاعل $reaction مع منشورك"
            )
        } catch (_: Exception) { }
    }

    /** عدد الإعجابات الحقيقي: count فوق posts/{postId}/likes (وثيقة لكل مستخدم) */
    suspend fun countLikes(postId: String): Long {
        return try {
            firestore.collection("posts").document(postId)
                .collection("likes")
                .count()
                .get(com.google.firebase.firestore.AggregateSource.SERVER)
                .await()
                .count
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            -1L
        }
    }

    /** عدد التعليقات الحقيقي: count فوق posts/{postId}/comments */
    suspend fun countComments(postId: String): Long {
        return try {
            firestore.collection("posts").document(postId)
                .collection("comments")
                .count()
                .get(com.google.firebase.firestore.AggregateSource.SERVER)
                .await()
                .count
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            -1L
        }
    }

    /** كيملّي likesCount وcommentsCount من العد الحقيقي.
     *  إلا فشل شي عد، كيبقى الرقم اللي كان (بلا ما يتكسر شي حاجة). */
    private suspend fun withLikeCounts(posts: List<Post>): List<Post> {
        if (posts.isEmpty()) return posts
        return coroutineScope {
            posts.map { post ->
                async {
                    val likes = countLikes(post.id)
                    if (likes >= 0L) post.likesCount = likes.toInt()
                    val comments = countComments(post.id)
                    if (comments >= 0L) post.commentsCount = comments.toInt()
                    post
                }
            }.awaitAll()
        }
    }

    suspend fun isLikedByMe(postId: String): Boolean {
        val user = auth.currentUser ?: return false
        val doc = firestore.collection("posts").document(postId)
            .collection("likes").document(user.uid).getFast()
        return doc.exists()
    }
    /** صفحة من التعليقات (من الأقدم للأقدم) + مؤشر للأقدم منها */
    data class CommentPage(val comments: List<Comment>, val cursor: DocumentSnapshot?, val hasMore: Boolean)

    /**
     * آخر 20 تعليق، مرطبين من القديم للجديد للعرض.
     * [cursor] كيمشي للأقدم (زر "شوف المزيد").
     */
    suspend fun getCommentsPage(
        postId: String,
        cursor: DocumentSnapshot? = null,
        source: Source? = null
    ): CommentPage {
        var q = firestore.collection("posts").document(postId)
            .collection("comments")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(COMMENTS_PAGE_SIZE + 1)
        cursor?.let { q = q.startAfter(it) }
        val docs = (if (source != null) q.get(source).await() else q.getFast()).documents
        val page = docs.take(COMMENTS_PAGE_SIZE.toInt())
        val comments = page.mapNotNull { it.toObject(Comment::class.java) }.reversed()
        return CommentPage(comments, page.lastOrNull(), docs.size > COMMENTS_PAGE_SIZE)
    }

    /** أول صفحة تعليقات: الكاش أولا، وإلا السيرفر */
    suspend fun getFirstCommentsPage(postId: String, forceServer: Boolean = false): CommentPage {
        if (!forceServer) {
            try {
                val cached = getCommentsPage(postId, null, Source.CACHE)
                if (cached.comments.isNotEmpty()) return cached
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
            }
        }
        return getCommentsPage(postId, null, Source.SERVER)
    }

    /**
     * إعجاب على تعليق: كنشوفو واش كاين، ومن بعد كنزيدو ولا كنقصو العداد فنفس الدفعة.
     * قراءة وحدة وكتابة وحدة فكل ضغطة، بلا ما نقراو شي حاجة ملي كتحل الصفحة.
     */
    suspend fun toggleCommentLike(postId: String, commentId: String): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        val commentRef = firestore.collection("posts").document(postId)
            .collection("comments").document(commentId)
        val likeRef = commentRef.collection("likes").document(uid)
        val already = likeRef.get().await().exists()
        // العدد ما كيتكتبش من الكليان: كيتحسب بـcount فاش كتحل شاشة التعليقات
        if (already) {
            likeRef.delete().await()
            return false
        }
        likeRef.set(mapOf("at" to System.currentTimeMillis())).await()
        return true
    }

    /** عدد الإعجابات ديال تعليق واحد */
    suspend fun countCommentLikes(postId: String, commentId: String): Long {
        return try {
            firestore.collection("posts").document(postId)
                .collection("comments").document(commentId)
                .collection("likes")
                .count()
                .get(com.google.firebase.firestore.AggregateSource.SERVER)
                .await()
                .count
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            -1L
        }
    }

    /** كيملّي likesCount ديال التعليقات المعروضة. إلا فشل عد، كيبقى الرقم اللي كان. */
    suspend fun fillCommentCounts(postId: String, comments: List<Comment>): List<Comment> {
        if (comments.isEmpty()) return comments
        return coroutineScope {
            comments.map { c ->
                async {
                    val n = countCommentLikes(postId, c.id)
                    if (n >= 0L) c.likesCount = n
                    c
                }
            }.awaitAll()
        }
    }

    suspend fun addComment(
        postId: String,
        content: String,
        imageUrl: String = "",
        parentId: String = ""
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(Exception("خاصك تسجل الدخول"))
        return try {
            val comment = Comment(
                postId = postId,
                authorUid = user.uid,
                authorName = user.displayName ?: "",
                authorPhotoUrl = user.photoUrl?.toString() ?: "",
                content = content,
                imageUrl = imageUrl,
                parentId = parentId
            )
            val docRef = firestore.collection("posts").document(postId)
                .collection("comments").document()
            comment.id = docRef.id
            // العدد ما كيتكتبش من الكليان: كيتحسب بـcount فوق التعليقات
            docRef.set(comment).await()

            try {
                val name = user.displayName?.takeIf { it.isNotBlank() } ?: "شي واحد"
                com.etudiantsdroitmaroc.app.utils.PushNotifier.sendPostActivity(
                    postId, "comment", "تعليق جديد على منشورك", "$name: ${content.take(100)}", comment.id
                )
            } catch (_: Exception) { }
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Result.failure(e)
        }
    }
}
