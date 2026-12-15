package com.etudiantsdroitmaroc.app.utils;

/**
 * إعلانات الأدمن، بحال إعلانات AdMob الكبيرة وفنفس اللحظات الطبيعية (سياسة Google Play):
 * - إعلان promo: شاشة كاملة، كتبان غير ملي المستخدم يسد ملف PDF ولا فيديو ويرجع للائحة.
 *  ما كيبانش ملي يحل التطبيق، ولا قبل ما يتحل المحتوى، ولا بتوقيت أوتوماتيكي وسط القراءة.
 * - مرة وحدة لكل إعلان جديد، وإلا حدد الأدمن "تكرار": بين كل ظهور 15 دقيقة على الأقل (أو التكرار لكبر)،
 *  وأقصى 3 مرات فاليوم.
 * - إعلان update (تحديث): إشعار صغير (Snackbar) فالشاشة الرئيسية بزر "عرض"، ماشي إعلان بشاشة كاملة.
 * - الشاشة الكاملة فيها علامة "إعلان" وزر إغلاق واضح من الأول.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\\\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\"\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u00c6\u0002\u0018\u00002\u00020\u00012\u00020\u0002B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0003J\u000e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0018J\u001e\u0010\u0019\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u00132\u0006\u0010\u001b\u001a\u00020\bH\u0082@\u00a2\u0006\u0002\u0010\u001cJ\u001a\u0010\u001d\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u00132\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fH\u0016J\u0010\u0010 \u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u0013H\u0016J\u0010\u0010!\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u0013H\u0016J\u0010\u0010\"\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u0013H\u0016J\u0018\u0010#\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u00132\u0006\u0010$\u001a\u00020\u001fH\u0016J\u0010\u0010%\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u0013H\u0016J\u0010\u0010&\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u0013H\u0016J\u0010\u0010\'\u001a\u00020\u00162\u0006\u0010(\u001a\u00020)H\u0016J\u0018\u0010*\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u00132\u0006\u0010+\u001a\u00020,H\u0002J\u0018\u0010-\u001a\u00020.2\u0006\u0010\u001a\u001a\u00020\u00132\u0006\u0010+\u001a\u00020,H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0005X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\bX\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\bX\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\bX\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\bX\u0082T\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\b0\u0010X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\bX\u0082T\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006/"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/AnnouncementManager;", "Landroidx/lifecycle/DefaultLifecycleObserver;", "Landroid/app/Application$ActivityLifecycleCallbacks;", "()V", "CEIL_PER_DAY", "", "CONTENT", "", "", "FLOOR_GAP_MIN", "K_AD_COUNT", "K_AD_DAY", "K_AD_LAST_AT", "K_AD_SEEN", "K_NOTICE_SEEN", "NO_AD_ON", "", "PREFS", "currentActivity", "Landroid/app/Activity;", "pendingKind", "init", "", "application", "Landroid/app/Application;", "maybeShowAd", "activity", "kind", "(Landroid/app/Activity;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "onActivityCreated", "savedInstanceState", "Landroid/os/Bundle;", "onActivityDestroyed", "onActivityPaused", "onActivityResumed", "onActivitySaveInstanceState", "outState", "onActivityStarted", "onActivityStopped", "onStart", "owner", "Landroidx/lifecycle/LifecycleOwner;", "openFullscreen", "ann", "Lcom/etudiantsdroitmaroc/app/data/model/AppAnnouncement;", "showNotice", "", "app_release"})
public final class AnnouncementManager implements androidx.lifecycle.DefaultLifecycleObserver, android.app.Application.ActivityLifecycleCallbacks {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS = "app_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String K_NOTICE_SEEN = "last_announcement_seen";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String K_AD_SEEN = "ad_seen_updated_at";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String K_AD_LAST_AT = "ad_last_shown_at";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String K_AD_DAY = "ad_day";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String K_AD_COUNT = "ad_count_today";
    private static final int FLOOR_GAP_MIN = 5;
    private static final int CEIL_PER_DAY = 10;
    @org.jetbrains.annotations.NotNull()
    private static final java.util.Map<java.lang.String, java.lang.String> CONTENT = null;
    @org.jetbrains.annotations.NotNull()
    private static final java.util.Set<java.lang.String> NO_AD_ON = null;
    @org.jetbrains.annotations.Nullable()
    private static android.app.Activity currentActivity;
    @org.jetbrains.annotations.Nullable()
    private static java.lang.String pendingKind;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.AnnouncementManager INSTANCE = null;
    
    private AnnouncementManager() {
        super();
    }
    
    public final void init(@org.jetbrains.annotations.NotNull()
    android.app.Application application) {
    }
    
    /**
     * إشعار التحديث فقط (ماشي إعلان)
     */
    @java.lang.Override()
    public void onStart(@org.jetbrains.annotations.NotNull()
    androidx.lifecycle.LifecycleOwner owner) {
    }
    
    private final boolean showNotice(android.app.Activity activity, com.etudiantsdroitmaroc.app.data.model.AppAnnouncement ann) {
        return false;
    }
    
    /**
     * لحظة طبيعية: رجع المستخدم من ملف/فيديو للشاشة اللي قبلها
     */
    private final java.lang.Object maybeShowAd(android.app.Activity activity, java.lang.String kind, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final void openFullscreen(android.app.Activity activity, com.etudiantsdroitmaroc.app.data.model.AppAnnouncement ann) {
    }
    
    @java.lang.Override()
    public void onActivityResumed(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity) {
    }
    
    @java.lang.Override()
    public void onActivityPaused(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity) {
    }
    
    @java.lang.Override()
    public void onActivityCreated(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity, @org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    @java.lang.Override()
    public void onActivityStarted(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity) {
    }
    
    @java.lang.Override()
    public void onActivityStopped(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity) {
    }
    
    @java.lang.Override()
    public void onActivitySaveInstanceState(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity, @org.jetbrains.annotations.NotNull()
    android.os.Bundle outState) {
    }
    
    @java.lang.Override()
    public void onActivityDestroyed(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity) {
    }
}