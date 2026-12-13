package com.etudiantsdroitmaroc.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream

/**
 * رفع الصور عبر الـ Worker (كيرفعها لـ imgbb): مفتاح imgbb كيبقى فالـ Worker فقط،
 * والتطبيق كيصيفط الصورة مع الـ Firebase ID token ديال المستعمل.
 *
 * قبل الرفع كنصغرو الصورة: أقصى ضلع 1080px، وكضغطو JPEG حتى توصل تقريبا 100KB،
 * باش تبقى خفيفة على الداتا وتتحمل بسرعة فالفيّد.
 */
object ImageUploader {

    private const val UPLOAD_URL = "https://etudiants-notify.wamiri459.workers.dev/upload"
    private const val MAX_DIM = 1080
    private const val TARGET_BYTES = 100 * 1024
    private const val MIN_QUALITY = 40
    private val client = OkHttpClient()

    suspend fun uploadImage(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val idToken = FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.await()?.token
                ?: return@withContext Result.failure(Exception("خاصك تسجل الدخول باش ترفع صورة"))

            val bytes = compress(context, uri)
                ?: return@withContext Result.failure(Exception("تعذر قراءة الصورة"))

            val request = Request.Builder()
                .url(UPLOAD_URL)
                .addHeader("Authorization", "Bearer $idToken")
                .post(bytes.toRequestBody("image/jpeg".toMediaTypeOrNull()))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("فشل الرفع: ${response.code}"))
                }
                val url = JSONObject(bodyStr).optString("url")
                if (url.isBlank()) return@withContext Result.failure(Exception("فشل الرفع"))
                Result.success(url)
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Result.failure(e)
        }
    }

    /** كتصغر الصورة (أقصى ضلع 1080px)، كتصحح الدوران ديال الكاميرا، وكتضغطها JPEG تقريبا 100KB */
    private fun compress(context: Context, uri: Uri): ByteArray? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / (sample * 2) >= MAX_DIM && bounds.outHeight / (sample * 2) >= MAX_DIM) {
            sample *= 2
        }

        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null

        val orientation = try {
            context.contentResolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val scaled = scaleDown(decoded)
        val ready = rotate(scaled, orientation)

        val out = ByteArrayOutputStream()
        var quality = 85
        ready.compress(Bitmap.CompressFormat.JPEG, quality, out)
        while (out.size() > TARGET_BYTES && quality > MIN_QUALITY) {
            out.reset()
            quality -= 10
            ready.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        ready.recycle()
        return out.toByteArray()
    }

    private fun scaleDown(src: Bitmap): Bitmap {
        val longSide = maxOf(src.width, src.height)
        if (longSide <= MAX_DIM) return src
        val ratio = MAX_DIM.toFloat() / longSide
        val w = (src.width * ratio).toInt().coerceAtLeast(1)
        val h = (src.height * ratio).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(src, w, h, true)
        if (scaled !== src) src.recycle()
        return scaled
    }

    private fun rotate(src: Bitmap, orientation: Int): Bitmap {
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return src
        val m = Matrix().apply { postRotate(degrees) }
        val out = Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
        if (out !== src) src.recycle()
        return out
    }
}
