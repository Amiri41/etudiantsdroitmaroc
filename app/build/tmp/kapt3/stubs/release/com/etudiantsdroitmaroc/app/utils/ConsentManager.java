package com.etudiantsdroitmaroc.app.utils;

/**
 * كيدبر موافقة المستعمل على الإعلانات (Google UMP).
 * الإعلانات ما كتبداش (initialize + load) حتى كتولي canRequestAds() = true.
 * خارج المناطق اللي كتطلب الموافقة (بحال المغرب) كتبدا مباشرة بلا نافذة.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bJ\u001c\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\n0\u000eJ\u000e\u0010\u000f\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bJ\u001e\u0010\u0010\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u000e\b\u0002\u0010\r\u001a\b\u0012\u0004\u0012\u00020\n0\u000eJ\u0010\u0010\u0011\u001a\u00020\n2\u0006\u0010\u0012\u001a\u00020\bH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0013"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/ConsentManager;", "", "()V", "adsStarted", "Ljava/util/concurrent/atomic/AtomicBoolean;", "canRequestAds", "", "context", "Landroid/content/Context;", "gather", "", "activity", "Landroid/app/Activity;", "onDone", "Lkotlin/Function0;", "privacyOptionsRequired", "showPrivacyOptions", "startAds", "app", "app_release"})
public final class ConsentManager {
    @org.jetbrains.annotations.NotNull()
    private static final java.util.concurrent.atomic.AtomicBoolean adsStarted = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.ConsentManager INSTANCE = null;
    
    private ConsentManager() {
        super();
    }
    
    public final boolean canRequestAds(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return false;
    }
    
    /**
     * كيتنادى من SplashActivity فكل فتح. onDone كيتنادى مرة وحدة مهما كانت النتيجة.
     */
    public final void gather(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onDone) {
    }
    
    /**
     * زر "خيارات الخصوصية" (مطلوب فأوروبا): واش خاصو يبان
     */
    public final boolean privacyOptionsRequired(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return false;
    }
    
    public final void showPrivacyOptions(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onDone) {
    }
    
    private final void startAds(android.content.Context app) {
    }
}