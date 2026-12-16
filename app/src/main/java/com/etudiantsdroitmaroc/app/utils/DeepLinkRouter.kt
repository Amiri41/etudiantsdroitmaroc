package com.etudiantsdroitmaroc.app.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.etudiantsdroitmaroc.app.ui.pdf.PdfViewerActivity
import com.etudiantsdroitmaroc.app.ui.subject.SubjectDetailActivity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * روابط عميقة: https://HOST/s/{subjectId} و https://HOST/p/{subjectId}/{pdfId}
 * - كنتحققو من الدومين والمسار والـ IDs بـ regex.
 * - كنقراو غير مسارات Firestore ثابتة (subjects/{id} و subjects/{id}/pdfs/{id}).
 * - ما كنفتحو حتى رابط خارجي من الرابط نفسو. المحتوى المخبي (المادة active=false أو الملف hidden=true)
 *   كيعطي رسالة "ما بقاش متاح".
 */
object DeepLinkRouter {
    const val HOST = "edm-links.netlify.app"
    private const val PREFS = "deeplink_prefs"
    private const val TTL_MS = 30 * 60 * 1000L
    private val ID = Regex("^[A-Za-z0-9_-]{8,64}$")

    sealed class Target {
        data class Subject(val subjectId: String) : Target()
        data class Pdf(val subjectId: String, val pdfId: String) : Target()
    }

    fun parse(uri: Uri?): Target? {
        if (uri == null || uri.scheme != "https" || !uri.host.equals(HOST, ignoreCase = true)) return null
        val s = uri.pathSegments
        return when {
            s.size == 2 && s[0] == "s" && ID.matches(s[1]) -> Target.Subject(s[1])
            s.size == 3 && s[0] == "p" && ID.matches(s[1]) && ID.matches(s[2]) -> Target.Pdf(s[1], s[2])
            else -> null
        }
    }

    fun setPending(context: Context, t: Target) {
        val e = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear()
        when (t) {
            is Target.Subject -> e.putString("type", "s").putString("a", t.subjectId)
            is Target.Pdf -> e.putString("type", "p").putString("a", t.subjectId).putString("b", t.pdfId)
        }
        e.putLong("ts", System.currentTimeMillis()).apply()
    }

    /** كيرجع الهدف المخزن (إلا ما فاتش 30 دقيقة) وكيمسحو */
    fun consumePending(context: Context): Target? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val type = p.getString("type", null) ?: return null
        val a = p.getString("a", "") ?: ""
        val b = p.getString("b", "") ?: ""
        val ts = p.getLong("ts", 0L)
        p.edit().clear().apply()
        if (System.currentTimeMillis() - ts > TTL_MS) return null
        return when {
            type == "s" && ID.matches(a) -> Target.Subject(a)
            type == "p" && ID.matches(a) && ID.matches(b) -> Target.Pdf(a, b)
            else -> null
        }
    }

    /** رابط ديال التطبيق (مثلا من إعلان): كيتحل داخلو وكيرجع true؛ ماشي ديالو => false */
    fun handleInApp(activity: Activity, uri: Uri, onOpened: () -> Unit = {}): Boolean {
        val target = parse(uri) ?: return false
        CoroutineScope(Dispatchers.Main).launch { open(activity, target, onOpened) }
        return true
    }

    suspend fun open(activity: Activity, target: Target, onOpened: () -> Unit = {}) {
        val db = FirebaseFirestore.getInstance()
        try {
            val sid = when (target) {
                is Target.Subject -> target.subjectId
                is Target.Pdf -> target.subjectId
            }
            val subject = db.collection("subjects").document(sid).get().await()
            if (!subject.exists() || subject.getBoolean("active") == false) {
                unavailable(activity)
                return
            }
            when (target) {
                is Target.Subject -> activity.startActivity(
                    Intent(activity, SubjectDetailActivity::class.java)
                        .putExtra("subjectId", subject.id)
                        .putExtra("subjectName", subject.getString("name") ?: "")
                )
                is Target.Pdf -> {
                    val pdf = subject.reference.collection("pdfs").document(target.pdfId).get().await()
                    val url = pdf.getString("storageUrl").orEmpty()
                    if (!pdf.exists() || pdf.getBoolean("hidden") == true || !url.startsWith("https://")) {
                        unavailable(activity)
                        return
                    }
                    if (pdf.getBoolean("linkOnly") == true) {
                        // رابط خارجي (صفحة ويب): كيتحل فالمتصفح كيف كيدير التطبيق
                        try {
                            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (_: Exception) {
                            unavailable(activity)
                            return
                        }
                    } else {
                        activity.startActivity(
                            Intent(activity, PdfViewerActivity::class.java)
                                .putExtra("title", pdf.getString("title") ?: "")
                                .putExtra("remoteUrl", url)
                                .putExtra("pdfId", pdf.id)
                                .putExtra("subjectId", sid)
                        )
                    }
                }
            }
            onOpened()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Toast.makeText(activity, "ما قدرناش نحلو الرابط، تأكد من الانترنت", Toast.LENGTH_SHORT).show()
        }
    }

    private fun unavailable(activity: Activity) {
        Toast.makeText(activity, "هاد المحتوى ما بقاش متاح", Toast.LENGTH_SHORT).show()
    }
}
