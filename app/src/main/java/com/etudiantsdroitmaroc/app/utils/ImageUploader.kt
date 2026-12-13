package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * رفع الصور لـ Firebase Storage (بدل الـ Worker/imgbb اللي كان كيرجع 500).
 *
 * المسار: {folder}/{uid}/{timestamp}.jpg
 * كل مستعمل كيكتب غير فمجلد الـ uid ديالو (شوف storage.rules)، والقراءة للجميع.
 * الكود كيرجع download URL، ونفس الحقل imageUrl كيتعمر بيه كيف كان،
 * donc الصور القديمة (i.ibb.co) كتبقى خدامة.
 */
object ImageUploader {

    private const val MAX_BYTES = 8 * 1024 * 1024

    const val FOLDER_POSTS = "posts"
    const val FOLDER_COMMENTS = "comments"
    const val FOLDER_CHAT = "chat"
    const val FOLDER_GROUPS = "groups"
    const val FOLDER_AVATARS = "avatars"

    /**
     * @param folder مجلد التخزين (منشورات، تعليقات، دردشة، مجموعات، بروفايل).
     *               الافتراضي "posts" باش صور المنشورات تمشي لـ posts/{uid}/{timestamp}.jpg
     */
    suspend fun uploadImage(
        context: Context,
        uri: Uri,
        folder: String = FOLDER_POSTS
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val uid = FirebaseAuth.getInstance().currentUser?.uid
                ?: return@withContext Result.failure(Exception("خاصك تسجل الدخول باش ترفع صورة"))

            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(Exception("تعذر قراءة الصورة"))
            if (bytes.size > MAX_BYTES) {
                return@withContext Result.failure(Exception("الصورة كبيرة بزاف (أقل من 8MB)"))
            }
            val mime = (context.contentResolver.getType(uri) ?: "image/jpeg")
                .takeIf { it.startsWith("image/") } ?: "image/jpeg"

            val ref = FirebaseStorage.getInstance()
                .reference
                .child("$folder/$uid/${System.currentTimeMillis()}.jpg")

            val metadata = StorageMetadata.Builder()
                .setContentType(mime)
                .build()

            ref.putBytes(bytes, metadata).await()
            Result.success(ref.downloadUrl.await().toString())
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Result.failure(e)
        }
    }
}
