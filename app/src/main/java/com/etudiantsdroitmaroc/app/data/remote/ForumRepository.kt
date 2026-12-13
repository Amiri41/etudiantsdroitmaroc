package com.etudiantsdroitmaroc.app.data.remote

import com.etudiantsdroitmaroc.app.data.model.Comment
import com.etudiantsdroitmaroc.app.data.model.Post
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import com.etudiantsdroitmaroc.app.utils.getFast
import kotlinx.coroutines.tasks.await

class ForumRepository {

    private val firestore = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()

    suspend fun getPosts(limit: Long = 50): List<Post> {
        val snapshot = firestore.collection("posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit)
            .getFast()
        // منشورات المجموعات ما كتبانش فالمنشورات العامة، والمنشور المثبت (إعلان الترحيب) كيبقى فوق الجميع
        return snapshot.toObjects<Post>()
            .filter { it.groupId.isEmpty() }
            .sortedByDescending { it.announcement }
    }

    /** منشورات مجموعة معينة (مرتبة من الجديد للقديم) */
    suspend fun getGroupPosts(groupId: String): List<Post> {
        val snapshot = firestore.collection("posts")
            .whereEqualTo("groupId", groupId)
            .getFast()
        return snapshot.toObjects<Post>().sortedByDescending { it.createdAt }
    }

    suspend fun createPost(
        content: String,
        imageUrl: String = "",
        category: String = "سؤال",
        groupId: String = "",
        linkUrl: String = "",
        linkLabel: String = "",
        announcement: Boolean = false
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
                announcement = announcement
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

    suspend fun getPostsByUser(uid: String): List<Post> {
        val snapshot = firestore.collection("posts")
            .whereEqualTo("authorUid", uid)
            .getFast()
        return snapshot.toObjects<Post>().sortedByDescending { it.createdAt }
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
            likeRef.delete().await()
            postRef.update("likesCount", com.google.firebase.firestore.FieldValue.increment(-1)).await()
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
        firestore.collection("posts").document(postId)
            .update("likesCount", com.google.firebase.firestore.FieldValue.increment(1)).await()
        try {
            val name = user.displayName?.takeIf { it.isNotBlank() } ?: "شي واحد"
            com.etudiantsdroitmaroc.app.utils.PushNotifier.sendPostActivity(
                postId, "like", "تفاعل جديد على منشورك", "$name تفاعل $reaction مع منشورك"
            )
        } catch (_: Exception) { }
    }

    suspend fun isLikedByMe(postId: String): Boolean {
        val user = auth.currentUser ?: return false
        val doc = firestore.collection("posts").document(postId)
            .collection("likes").document(user.uid).getFast()
        return doc.exists()
    }
    suspend fun getComments(postId: String): List<Comment> {
        val snapshot = firestore.collection("posts").document(postId)
            .collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .getFast()
        return snapshot.toObjects()
    }

    suspend fun addComment(postId: String, content: String, imageUrl: String = ""): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(Exception("خاصك تسجل الدخول"))
        return try {
            val comment = Comment(
                postId = postId,
                authorUid = user.uid,
                authorName = user.displayName ?: "",
                authorPhotoUrl = user.photoUrl?.toString() ?: "",
                content = content,
                imageUrl = imageUrl
            )
            val docRef = firestore.collection("posts").document(postId)
                .collection("comments").document()
            comment.id = docRef.id
            docRef.set(comment).await()

            // نزيدو عداد التعليقات فالمنشور الأصلي
            firestore.collection("posts").document(postId)
                .update("commentsCount", com.google.firebase.firestore.FieldValue.increment(1))
                .await()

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
