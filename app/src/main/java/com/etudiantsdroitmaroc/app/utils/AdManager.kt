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

    // ---------- Interstitial ----------

    private val handler = Handler(Looper.getMainLooper())
    private var interstitialLoading = false
    private var interstitialRetries = 0
    private var rewardedLoading = false
    private var rewardedRetries = 0

    /** أقل مدة بين إعلانين Interstitial (دقيقتين) مهما كان السبب */
    /** مقفول بسبب سياسة Google Play: ما كيبانش إعلان بشاشة كاملة مباشرة ملي يتفتح التطبيق */
    private const val APP_OPEN_ENABLED = false

    private var minGapMs = 4 * 60 * 1000L
    private const val MAX_RETRIES = 3

    private const val PREFS = "ad_prefs"
    private const val KEY_EXITS = "interstitial_exits"
    private const val KEY_LAST_SHOWN_MS = "interstitial_last_shown_ms"

    /**
     * الفاصل بين إعلانين: كنقارنو بالتوقيت الحقيقي (System.currentTimeMillis) مخزّن
     * فـ SharedPreferences، حيت العدّاد القديم كان فـ الذاكرة وكيتبدل كل مرة يتفتح التطبيق.
     */
    private fun cooldownPassed(context: Context): Boolean {
        val last = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_SHOWN_MS, 0L)
        return last == 0L || System.currentTimeMillis() - last >= minGapMs
    }

    private fun markShown(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(KEY_LAST_SHOWN_MS, System.currentTimeMillis()).apply()
    }

    fun loadInterstitial(context: Context) {
        if (!ConsentManager.canRequestAds(context)) return
        if (interstitialAd != null || interstitialLoading) return
        val app = context.applicationContext
        interstitialLoading = true
        InterstitialAd.load(
            app, AdIds.INTERSTITIAL, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    AdDiag.log(app, "ad_ok", "interstitial")
                    interstitialLoading = false
                    interstitialRetries = 0
                    interstitialAd = ad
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
        val ad = interstitialAd
        if (ad == null) {
            loadInterstitial(activity) // ماكانش جاهز: نحملو للمرة الجاية
            onDismissed()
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
        val prefs = activity.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        // كل خروج من ملف/فيديو كيتحسب، والعدّاد مخزّن باش يبقى بين الجلسات
        val exits = prefs.getInt(KEY_EXITS, 0) + 1
        prefs.edit().putInt(KEY_EXITS, exits).apply()
        val sessions = prefs.getInt("session_count", 0)
        // الإعدادات كتجي من لوحة الأدمين (app_config/ads) وكتتخزن هنا، والقيم الافتراضية: 4 دقايق، كل 3 خرجات، أول جلستين بلا إعلان
        val gapMin = prefs.getInt("gap_min", 4).coerceIn(1, 60)
        val everyN = prefs.getInt("every_n", 3).coerceIn(1, 20)
        val skipSessions = prefs.getInt("skip_sessions", 2).coerceIn(0, 20)
        val enabled = prefs.getBoolean("interstitial_on", true)
        minGapMs = gapMin * 60 * 1000L
        if (!enabled || sessions <= skipSessions || exits % everyN != 0 || !cooldownPassed(activity)) {
            if (interstitialAd == null) loadInterstitial(activity)
            onDismissed()
            return
        }
        presentInterstitial(activity, onDismissed)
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
            app, AdIds.REWARDED, AdRequest.Builder().build(),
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

    /**
     * الإعلان بمكافأة كيبان بعد فراغ صغير (500ms) من الطبة اللي طلبتو.
     * بلا هاد الفراغ، الإعلان كيتفتح والصباع مازال فوق الشاشة، فالطبة الجاية كتطيح
     * على الإعلان نفسه = كليك غير مقصود (CTR عالي كيضر بالحساب فـ AdMob).
     */
    fun showRewarded(activity: Activity, onReward: () -> Unit, onUnavailable: () -> Unit = {}) {
        if (rewardedAd == null) {
            loadRewarded(activity)
            onUnavailable()
            return
        }
        handler.postDelayed({
            if (activity.isFinishing || activity.isDestroyed) {
                onUnavailable()
                return@postDelayed
            }
            val ad = rewardedAd
            if (ad == null) {
                loadRewarded(activity)
                onUnavailable()
                return@postDelayed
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
            ad.show(activity) { onReward() }
        }, REWARDED_TAP_GAP_MS)
    }

    /** فراغ بين الطبة والإعلان بمكافأة */
    private const val REWARDED_TAP_GAP_MS = 500L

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
