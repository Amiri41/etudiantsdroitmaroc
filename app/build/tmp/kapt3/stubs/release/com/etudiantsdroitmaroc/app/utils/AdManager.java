package com.etudiantsdroitmaroc.app.utils;

/**
 * كيدير تحميل وعرض كل أنواع الإعلانات (Interstitial, Rewarded, Rewarded Interstitial, App Open)
 * فمكان واحد باش ما نعاودوش نكتبو نفس الكود فكل صفحة.
 *
 * الاستعمال:
 *  AdManager.loadInterstitial(context)
 *  AdManager.showInterstitialIfReady(activity) { / * كمل العملية * / }
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000^\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0019\u001a\u00020\u0004H\u0002J\u000e\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dJ\u000e\u0010\u001e\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dJ\u000e\u0010\u001f\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dJ\u000e\u0010 \u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dJ\u001e\u0010!\u001a\u00020\u001b2\u0006\u0010\"\u001a\u00020#2\f\u0010$\u001a\b\u0012\u0004\u0012\u00020\u001b0%H\u0002J\u001e\u0010&\u001a\u00020\u001b2\u0006\u0010\"\u001a\u00020#2\u000e\b\u0002\u0010$\u001a\b\u0012\u0004\u0012\u00020\u001b0%J\u001e\u0010\'\u001a\u00020\u001b2\u0006\u0010\"\u001a\u00020#2\u000e\b\u0002\u0010$\u001a\b\u0012\u0004\u0012\u00020\u001b0%J\u001e\u0010(\u001a\u00020\u001b2\u0006\u0010\"\u001a\u00020#2\u000e\b\u0002\u0010$\u001a\b\u0012\u0004\u0012\u00020\u001b0%J,\u0010)\u001a\u00020\u001b2\u0006\u0010\"\u001a\u00020#2\f\u0010*\u001a\b\u0012\u0004\u0012\u00020\u001b0%2\u000e\b\u0002\u0010+\u001a\b\u0012\u0004\u0012\u00020\u001b0%R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0011X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u0016X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006,"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/AdManager;", "", "()V", "APP_OPEN_ENABLED", "", "MAX_RETRIES", "", "appOpenAd", "Lcom/google/android/gms/ads/appopen/AppOpenAd;", "handler", "Landroid/os/Handler;", "interstitialAd", "Lcom/google/android/gms/ads/interstitial/InterstitialAd;", "interstitialLoading", "interstitialRetries", "interstitialShownCount", "lastInterstitialShownAt", "", "minGapMs", "rewardedAd", "Lcom/google/android/gms/ads/rewarded/RewardedAd;", "rewardedInterstitialAd", "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;", "rewardedLoading", "rewardedRetries", "cooldownPassed", "loadAppOpenAd", "", "context", "Landroid/content/Context;", "loadInterstitial", "loadRewarded", "loadRewardedInterstitial", "presentInterstitial", "activity", "Landroid/app/Activity;", "onDismissed", "Lkotlin/Function0;", "showAppOpenAdIfReady", "showInterstitialForced", "showInterstitialIfReady", "showRewarded", "onReward", "onUnavailable", "app_release"})
public final class AdManager {
    @org.jetbrains.annotations.Nullable()
    private static com.google.android.gms.ads.interstitial.InterstitialAd interstitialAd;
    @org.jetbrains.annotations.Nullable()
    private static com.google.android.gms.ads.rewarded.RewardedAd rewardedAd;
    @org.jetbrains.annotations.Nullable()
    private static com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd rewardedInterstitialAd;
    @org.jetbrains.annotations.Nullable()
    private static com.google.android.gms.ads.appopen.AppOpenAd appOpenAd;
    private static int interstitialShownCount = 0;
    @org.jetbrains.annotations.NotNull()
    private static final android.os.Handler handler = null;
    private static boolean interstitialLoading = false;
    private static int interstitialRetries = 0;
    private static boolean rewardedLoading = false;
    private static int rewardedRetries = 0;
    private static long lastInterstitialShownAt = 0L;
    
    /**
     * مقفول بسبب سياسة Google Play: ما كيبانش إعلان بشاشة كاملة مباشرة ملي يتفتح التطبيق
     */
    private static final boolean APP_OPEN_ENABLED = false;
    private static long minGapMs = 240000L;
    private static final int MAX_RETRIES = 3;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.AdManager INSTANCE = null;
    
    private AdManager() {
        super();
    }
    
    private final boolean cooldownPassed() {
        return false;
    }
    
    public final void loadInterstitial(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    private final void presentInterstitial(android.app.Activity activity, kotlin.jvm.functions.Function0<kotlin.Unit> onDismissed) {
    }
    
    /**
     * كتبان غير كل 3 خرجات من محتوى، وبشرط 4 دقايق على الأقل من آخر إعلان
     */
    public final void showInterstitialIfReady(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onDismissed) {
    }
    
    /**
     * كتستعمل من PeriodicAdManager: بلا شرط العدد، ولكن بنفس شرط الدقيقتين
     */
    public final void showInterstitialForced(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onDismissed) {
    }
    
    public final void loadRewarded(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    public final void showRewarded(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onReward, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onUnavailable) {
    }
    
    public final void loadRewardedInterstitial(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    public final void loadAppOpenAd(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    public final void showAppOpenAdIfReady(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onDismissed) {
    }
}