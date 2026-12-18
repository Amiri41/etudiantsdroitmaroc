package com.etudiantsdroitmaroc.app.utils

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback

/**
 * كيدير تحميل وعرض كل أنواع الإعلانات (Interstitial, Rewarded, Rewarded Interstitial, App Open)
 * فمكان واحد باش ما نعاودوش نكتبو نفس الكود فكل صفحة.
 *
 * الاستعمال:
 *   AdManager.loadInterstitial(context)
 *   AdManager.showInterstitialIfReady(activity) { /* كمل العملية */ }
 */
object AdManager {

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var appOpenAd: AppOpenAd? = null

    // الانتظار ديال عرض الإعلان اللي تحمّل من بعد ما طلبنا (باش ما نضيعوش الفرصة)
    private var pendingShowActivity: java.lang.ref.WeakReference<Activity>? = null
    private var pendingShowCallback: (() -> Unit)? = null

    // ---------- Interstitial ----------

    private val handler = Handler(Looper.getMainLooper())
    private var interstitialLoading = false
    private var interstitialRetries = 0
    private var rewardedLoading = false
    private var rewardedRetries = 0
    private var lastInterstitialShownAt = 0L

    /** أقل مدة بين إعلانين Interstitial (دقيقتين) مهما كان السبب */
    /** مقفول بسبب سياسة Google Play: ما كيبانش إعلان بشاشة كاملة مباشرة ملي يتفتح التطبيق */
    private const val APP_OPEN_ENABLED = false

    private var minGapMs = 4 * 60 * 1000L
    private const val KEY_LAST_SHOWN_MS = "interstitial_last_shown_ms"
    // إعادة محاولة وحدة بركة: 3 محاولات كانت كتضاعف الطلبات اللي ما كيبانوش
    private const val MAX_RETRIES = 1
    private const val PENDING_SHOW_TIMEOUT_MS = 2_500L
    // تأخير قصير قبل عرض إعلان المكافأة (باش نقرة ثانية بالغلط ما تطيحش على الإعلان)
    private const val REWARDED_TAP_GUARD_MS = 400L

    private fun clearPendingShow() {
        pendingShowActivity = null
        pendingShowCallback = null
    }

    /**
     * الفاصل بين إعلانين: كنقارنو بتوقيت حقيقي مخزّن فـ SharedPreferences، حيت
     * lastInterstitialShownAt كان فـ الذاكرة وكيتبدل كل مرة يتفتح التطبيق،
     * يعني الفاصل ديال 4 دقايق كان كيبدا من الصفر فكل تشغيل.
     */
    private fun cooldownPassed(context: Context? = null): Boolean {
        val ctx = context ?: pendingShowActivity?.get() ?: return lastInterstitialShownAt == 0L
        val last = ctx.getSharedPreferences("ad_prefs", Context.MODE_PRIVATE)
            .getLong(KEY_LAST_SHOWN_MS, 0L)
        return last == 0L || System.currentTimeMillis() - last >= minGapMs
    }

    private fun markShown(context: Context) {
        context.getSharedPreferences("ad_prefs", Context.MODE_PRIVATE).edit()
            .putLong(KEY_LAST_SHOWN_MS, System.currentTimeMillis()).apply()
        lastInterstitialShownAt = SystemClock.elapsedRealtime()
    }

    fun loadInterstitial(context: Context) {
        if (!ConsentManager.canRequestAds(context)) return
        if (interstitialAd != null || interstitialLoading) return
        val app = context.applicationContext
        interstitialLoading = true
        InterstitialAd.load(
            app, AdIds.interstitial(), AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    AdDiag.log(app, "ad_ok", "interstitial")
                    interstitialLoading = false
                    interstitialRetries = 0
                    interstitialAd = ad
                    val waiting = pendingShowActivity?.get()
                    val callback = pendingShowCallback
                    clearPendingShow()
                    if (waiting != null && callback != null &&
                        !waiting.isFinishing && !waiting.isDestroyed
                    ) {
                        presentInterstitial(waiting, callback)
                    }
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    AdDiag.log(app, "ad_fail", "interstitial", error.code, error.message)
                    interstitialLoading = false
                    interstitialAd = null
                    // نعاودو نجربو (ماكسيمم 3 مرات) باش ما نبقاوش بلا إعلان جاهز
                    if (interstitialRetries < MAX_RETRIES) {
                        interstitialRetries++
                        handler.postDelayed({ loadInterstitial(app) }, 30_000L * interstitialRetries)
                    }
                }
            }
        )
    }

    private fun presentInterstitial(activity: Activity, onDismissed: () -> Unit) {
        // ما كنعرضوش إعلان فوق شاشة كتسد: العرض كان كيرجع بلا إعلان والطلب كيضيع
        if (activity.isFinishing || activity.isDestroyed) {
            onDismissed()
            return
        }
        val ad = interstitialAd
        if (ad == null) {
            // انتظار واحد بركة: ما كنبدلوش انتظار شاشة أخرى (باش ما تبقاش شاشة معلقة)
            val waitingFor = pendingShowActivity?.get()
            if (waitingFor != null && waitingFor !== activity) {
                onDismissed()
                return
            }
            pendingShowActivity = java.lang.ref.WeakReference(activity)
            pendingShowCallback = onDismissed
            loadInterstitial(activity)
            handler.postDelayed({
                val callback = pendingShowCallback
                clearPendingShow()
                callback?.invoke()
            }, PENDING_SHOW_TIMEOUT_MS)
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                markShown(activity)
                loadInterstitial(activity)
                onDismissed()
            }
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                loadInterstitial(activity)
                onDismissed()
            }
        }
        ad.show(activity)
    }

    /** كتبان غير كل 3 خرجات من محتوى، وبشرط 4 دقايق على الأقل من آخر إعلان */
    fun showInterstitialIfReady(activity: Activity, onDismissed: () -> Unit = {}) {
        val prefs = activity.applicationContext.getSharedPreferences("ad_prefs", Context.MODE_PRIVATE)
        val exits = prefs.getInt("exit_count", 0) + 1
        prefs.edit().putInt("exit_count", exits).apply()
        val sessions = prefs.getInt("session_count", 0)
        // الإعدادات كتجي من لوحة الأدمين (app_config/ads) وكتتخزن هنا، والقيم الافتراضية: 4 دقايق، كل 3 خرجات، أول جلستين بلا إعلان
        val gapMin = prefs.getInt("gap_min", 4).coerceIn(1, 60)
        val everyN = prefs.getInt("every_n", 3).coerceIn(1, 20)
        val skipSessions = prefs.getInt("skip_sessions", 2).coerceIn(0, 20)
        val enabled = prefs.getBoolean("interstitial_on", true)
        minGapMs = gapMin * 60 * 1000L
        if (!enabled || sessions <= skipSessions || exits % everyN != 0 || !cooldownPassed(activity)) {
            // ما كنطلبوش الإعلان فكل خروج: غير إلا كان الخروج الجاي هو اللي غادي يبان فيه
            if (interstitialAd == null && enabled && cooldownPassed(activity) && (exits + 1) % everyN == 0) {
                loadInterstitial(activity)
            }
            onDismissed()
            return
        }
        if (interstitialAd == null) {
            // ما كنحبسوش المستخدم: إلا ما كانش الإعلان واجد كنساليو ديريكت ونطلبو للخروج الجاي
            loadInterstitial(activity)
            onDismissed()
            return
        }
        presentInterstitial(activity, onDismissed)
    }

    /**
     * كتبين الإعلان البيني إلا كان تحمّل وجاهز، بلا ما تحبس التنقل:
     * إلا ما كانش جاهز ولا مطفي من لوحة التحكم، onDone كتتنادى ديريكت وكنعاودو التحميل فالخلفية.
     * ما كاين حتى خطأ ولا ديالوغ: المستعمل غير كيكمل.
     */
    fun showInterstitialOrContinue(activity: Activity, onDismissed: () -> Unit): Boolean {
        val prefs = activity.applicationContext.getSharedPreferences("ad_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("interstitial_on", true)
        minGapMs = prefs.getInt("gap_min", 4).coerceIn(1, 60) * 60 * 1000L
        val ad = interstitialAd
        if (!enabled || ad == null || !cooldownPassed(activity)) {
            if (ad == null) loadInterstitial(activity)
            return false
        }
        presentInterstitial(activity, onDismissed)
        return true
    }

    /** كتستعمل من PeriodicAdManager: بلا شرط العدد، ولكن بنفس شرط الدقيقتين */
    fun showInterstitialForced(activity: Activity, onDismissed: () -> Unit = {}) {
        if (!cooldownPassed(activity)) {
            onDismissed()
            return
        }
        presentInterstitial(activity, onDismissed)
    }

    // ---------- Rewarded ----------

    fun loadRewarded(context: Context) {
        if (!ConsentManager.canRequestAds(context)) return
        if (rewardedAd != null || rewardedLoading) return
        val app = context.applicationContext
        rewardedLoading = true
        RewardedAd.load(
            app, AdIds.rewarded(), AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    AdDiag.log(app, "ad_ok", "rewarded")
                    rewardedLoading = false
                    rewardedRetries = 0
                    rewardedAd = ad
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    AdDiag.log(app, "ad_fail", "rewarded", error.code, error.message)
                    rewardedLoading = false
                    rewardedAd = null
                    if (rewardedRetries < MAX_RETRIES) {
                        rewardedRetries++
                        handler.postDelayed({ loadRewarded(app) }, 30_000L * rewardedRetries)
                    }
                }
            }
        )
    }

    fun showRewarded(activity: Activity, onReward: () -> Unit, onUnavailable: () -> Unit = {}) {
        val ad = rewardedAd
        if (ad == null) {
            loadRewarded(activity)
            onUnavailable()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadRewarded(activity)
            }
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                loadRewarded(activity)
                onUnavailable()
            }
        }
        // الإعلان كيتفتح من بعد ما تسد النافذة: التأخير كيمنع النقرة الثانية ديال المستعمل
        // من أن تطيح على الإعلان (نقرة بالغلط = CTR عالي كيتحسب ترافيك غير صحيح)
        val target = java.lang.ref.WeakReference(activity)
        handler.postDelayed({
            val host = target.get()
            if (host == null || host.isFinishing || host.isDestroyed) {
                onUnavailable()
                return@postDelayed
            }
            ad.show(host) { onReward() }
        }, REWARDED_TAP_GUARD_MS)
    }

    // ---------- Rewarded Interstitial ----------

    fun loadRewardedInterstitial(context: Context) {
        if (!ConsentManager.canRequestAds(context)) return
        if (rewardedInterstitialAd != null) return
        RewardedInterstitialAd.load(
            context, AdIds.REWARDED_INTERSTITIAL, AdRequest.Builder().build(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    rewardedInterstitialAd = ad
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedInterstitialAd = null
                }
            }
        )
    }

    // ---------- App Open ----------

    fun loadAppOpenAd(context: Context) {
        if (!APP_OPEN_ENABLED) return
        if (!ConsentManager.canRequestAds(context)) return
        if (appOpenAd != null) return
        AppOpenAd.load(
            context, AdIds.APP_OPEN, AdRequest.Builder().build(),
            object : com.google.android.gms.ads.appopen.AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    appOpenAd = null
                }
            }
        )
    }

    fun showAppOpenAdIfReady(activity: Activity, onDismissed: () -> Unit = {}) {
        if (!APP_OPEN_ENABLED) {
            onDismissed()
            return
        }
        val ad = appOpenAd
        if (ad == null) {
            onDismissed()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                onDismissed()
            }
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                appOpenAd = null
                onDismissed()
            }
        }
        ad.show(activity)
    }
}
