package com.etudiantsdroitmaroc.app

import android.app.Application
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import com.google.android.gms.ads.MobileAds
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

class EtudiantsApp : Application() {

    // كوروتينات ديال الخلفية: فهرس المكتبة وتنقية الكاش المؤقت (ما كيتسناش المستخدم)
    private val appScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO
    )

    // attachBaseContext كيخدم قبل حتى onCreate() وقبل ما تتبدا أي ContentProvider
    // (بحال ديال Firebase أو WorkManager) - هو أبكر نقطة ممكنة نحطو فيها الـ handler
    override fun attachBaseContext(base: android.content.Context?) {
        super.attachBaseContext(base)
        installCrashHandler()
    }

    private fun installCrashHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val trace = sw.toString()
                val deviceInfo = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} (SDK ${android.os.Build.VERSION.SDK_INT})"
                val fullText = "DEVICE: $deviceInfo\nTIME: ${System.currentTimeMillis()}\n\n$trace"

                // 1) كتابة محلية (filesDir) - دايما كتخدم بلا شروط
                try { File(filesDir, "last_crash.txt").writeText(fullText) } catch (_: Exception) {}

                // 2) كتابة فمجلد خارجي مرتبط بالتطبيق - بلا ما نحتاجو أي إذن (permission)
                // وقابل للقراءة عبر File Manager: Android/data/com.etudiantsdroitmaroc.app/files/
                try {
                    getExternalFilesDir(null)?.let { dir ->
                        File(dir, "last_crash.txt").writeText(fullText)
                    }
                } catch (_: Exception) {}

                // 3) محاولة نبعتو لـ Firestore - إلا Firebase ماشي مهيأ، نهيؤوه أولا
                try {
                    if (com.google.firebase.FirebaseApp.getApps(this).isEmpty()) {
                        FirebaseApp.initializeApp(this)
                    }
                    val uid = try {
                        com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "unknown"
                    } catch (_: Exception) { "unknown" }
                    Firebase.firestore.collection("debug_logs").document().set(
                        mapOf(
                            "uid" to uid,
                            "trace" to trace.take(4000),
                            "timestamp" to System.currentTimeMillis(),
                            "device" to deviceInfo
                        )
                    )
                } catch (_: Exception) {
                }
            } catch (_: Exception) {
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    override fun onCreate() {
        super.onCreate()
        getSharedPreferences("ad_prefs", MODE_PRIVATE).let {
            it.edit().putInt("session_count", it.getInt("session_count", 0) + 1).apply()
        }
        // إعدادات الإعلانات من لوحة الأدمين (قراءة فقط، إلا فشلات كنبقاو بالقيم القديمة)
        try {
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("app_config").document("ads").get()
                .addOnSuccessListener { d ->
                    if (d != null && d.exists()) {
                        val e = getSharedPreferences("ad_prefs", MODE_PRIVATE).edit()
                        d.getLong("gapMinutes")?.let { e.putInt("gap_min", it.toInt()) }
                        d.getLong("everyN")?.let { e.putInt("every_n", it.toInt()) }
                        d.getLong("skipSessions")?.let { e.putInt("skip_sessions", it.toInt()) }
                        d.getBoolean("interstitialEnabled")?.let { e.putBoolean("interstitial_on", it) }
                        // البانر: مفتاح عام + مفتاح لكل شاشة
                        d.getBoolean("bannerEnabled")?.let { e.putBoolean("banner_on", it) }
                        d.getBoolean("bannerHome")?.let { e.putBoolean("banner_home", it) }
                        d.getBoolean("bannerFiles")?.let { e.putBoolean("banner_files", it) }
                        d.getBoolean("bannerForum")?.let { e.putBoolean("banner_forum", it) }
                        d.getBoolean("bannerAccount")?.let { e.putBoolean("banner_account", it) }
                        // الإعلان المكافأة: مفتاح + شحال من تحميل
                        d.getBoolean("rewardedEnabled")?.let { e.putBoolean("rewarded_on", it) }
                        d.getLong("rewardedAfterDownloads")?.let { e.putInt("rewarded_after", it.toInt().coerceIn(0, 50)) }
                        e.apply()
                    }
                }
        } catch (_: Exception) {}
        registerActivityLifecycleCallbacks(com.etudiantsdroitmaroc.app.utils.EdgeToEdgeHelper)
        com.etudiantsdroitmaroc.app.utils.NetworkStatus.init(this)

        // فهرس المكتبة: التنقل فالدروس كيتقرا من الهاتف (صفر قراية فـ Firestore).
        // التحديث كيتم فـ الخلفية: كيتأكد من النسخة غير مرة ف24 ساعة، والمستخدم ما كيتسناش.
        appScope.launch {
            try {
                com.etudiantsdroitmaroc.app.data.library.LibraryIndexStore.get(this@EtudiantsApp)
                com.etudiantsdroitmaroc.app.data.library.LibraryIndexStore.refresh(this@EtudiantsApp)
            } catch (_: Exception) {
            }
            // الملفات المؤقتة اللي دازت عليهم 24 ساعة كتتحيد - غير ملي يكون النت واجد
            try {
                if (com.etudiantsdroitmaroc.app.utils.NetworkStatus.online.value == true) {
                    com.etudiantsdroitmaroc.app.utils.PdfTempCache.purgeExpired(this@EtudiantsApp)
                }
            } catch (_: Exception) {
            }
        }

        // Firebase (محمي بـ try/catch باش إلا كريش هو نفسه، الـ handler لي حطينا
        // فـ attachBaseContext يقدر يمسكو ويسجلو محليا حتى لو Firebase ماخدمش)
        try {
            if (com.google.firebase.FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (_: Exception) {
        }

        // إلا كان عندنا كراش محلي قديم ماتبعتش، نحاولو نبعتوه دابا
        try {
            val crashFile = File(filesDir, "last_crash.txt")
            if (crashFile.exists()) {
                val trace = crashFile.readText()
                val uid = try {
                    com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "unknown"
                } catch (_: Exception) { "unknown" }
                Firebase.firestore.collection("debug_logs").document().set(
                    mapOf(
                        "uid" to uid,
                        "trace" to trace.take(4000),
                        "timestamp" to System.currentTimeMillis(),
                        "device" to "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} (SDK ${android.os.Build.VERSION.SDK_INT})",
                        "recovered" to true
                    )
                )
                crashFile.delete()
            }
        } catch (_: Exception) {
        }

        try {
            com.etudiantsdroitmaroc.app.utils.DarkModeHelper.applySavedMode(this)
        } catch (_: Exception) {
            // ما تكسرش بداية التطبيق إلا فشل تطبيق الوضع الليلي المحفوظ
        }

        // تفعيل offline persistence باش Firestore يخدم بلا انترنت (كاش تلقائي)
        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                .build()
            Firebase.firestore.firestoreSettings = settings
        } catch (_: Exception) {
        }

        // AdMob: ما كيبداش هنا. ConsentManager.gather (فـ SplashActivity) كيبدا الإعلانات بعد الموافقة.

        // تتبع حالة "متصل الآن" بدقة (كيتحدث ملي التطبيق يبان/يخبى، مع نبضة كل 30 ثانية)
        com.etudiantsdroitmaroc.app.utils.PresenceManager.init(this)
        androidx.lifecycle.ProcessLifecycleOwner.get().lifecycle
            .addObserver(com.etudiantsdroitmaroc.app.utils.PresenceManager)

        // إعلان كل 8 دقايق مادام المستخدم نشيط فالتطبيق (بلا ما يبان مباشرة عند الفتح)
        com.etudiantsdroitmaroc.app.utils.PeriodicAdManager.init(this)
        androidx.lifecycle.ProcessLifecycleOwner.get().lifecycle
            .addObserver(com.etudiantsdroitmaroc.app.utils.PeriodicAdManager)

        // بانر الإعلان بشاشة كاملة كيتحكم فيه الأدمين (توقيت التكرار من لوحة التحكم)
        com.etudiantsdroitmaroc.app.utils.AnnouncementManager.init(this)
        androidx.lifecycle.ProcessLifecycleOwner.get().lifecycle
            .addObserver(com.etudiantsdroitmaroc.app.utils.AnnouncementManager)

        // كنشتركو فـ topic عام باش الأدمين يقدر يبعت إشعار لجميع المستخدمين مرة وحدة
        com.google.firebase.messaging.FirebaseMessaging.getInstance()
            .subscribeToTopic("all_users")
    }
}
