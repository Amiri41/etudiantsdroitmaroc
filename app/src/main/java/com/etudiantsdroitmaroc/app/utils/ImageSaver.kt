package com.etudiantsdroitmaroc.app.utils

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.bumptech.glide.Glide
import java.io.File

/**
 * كتصور صورة من رابط لمعرض التيليفون (MediaStore)، وكتعطي نتيجة صادقة:
 * نجاح بالمسار ولا فشل بالسبب، ماشي سكوت.
 */
object ImageSaver {

    private val main = Handler(Looper.getMainLooper())

    /** واش خاصنا إذن التخزين قبل ما نصورو (غير فالأندرويد 9 وتحت) */
    fun needsPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            context.checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED

    fun save(context: Context, url: String, onResult: (Boolean, String) -> Unit) {
        if (url.isEmpty()) {
            onResult(false, "ما كايناش صورة باش تتصور")
            return
        }
        val app = context.applicationContext
        Thread {
            try {
                val file = Glide.with(app).asFile().load(url).submit().get()
                val name = "lawapp_" + System.currentTimeMillis() + ".jpg"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, name)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            Environment.DIRECTORY_PICTURES + "/EtudiantsDroit"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = app.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("ما قدرناش نزيدو فالمعرض")
                    resolver.openOutputStream(uri)?.use { out ->
                        file.inputStream().use { it.copyTo(out) }
                    } ?: throw IllegalStateException("ما قدرناش نكتبو الملف")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                } else {
                    @Suppress("DEPRECATION")
                    val dir = File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                        "EtudiantsDroit"
                    )
                    if (!dir.exists() && !dir.mkdirs()) throw IllegalStateException("ما قدرناش نوجدو المجلد")
                    val dest = File(dir, name)
                    file.inputStream().use { input ->
                        dest.outputStream().use { output -> input.copyTo(output) }
                    }
                    android.media.MediaScannerConnection.scanFile(
                        app, arrayOf(dest.absolutePath), arrayOf("image/jpeg"), null
                    )
                }
                main.post { onResult(true, "تصورت الصورة فالمعرض") }
            } catch (e: Exception) {
                main.post { onResult(false, "ما قدرناش نصورو الصورة: " + (e.message ?: "خطأ")) }
            }
        }.start()
    }
}
