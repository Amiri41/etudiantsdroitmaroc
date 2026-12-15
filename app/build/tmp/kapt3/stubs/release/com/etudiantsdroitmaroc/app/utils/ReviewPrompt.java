package com.etudiantsdroitmaroc.app.utils;

/**
 * طلب تقييم التطبيق فبلاي ستور بعد 6 أيام من الاستعمال (أيام مختلفة ماشي متتابعة).
 * كيتعرض مرة وحدة بالكثير كل 30 يوم، وبالكثير 3 مرات. ما كاينش إجبار ولا مكافأة (سياسة Google Play).
 * نافذة التقييم كتحكم فيها Google، وهي اللي كتقرر واش تبان ولا لا.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012J\u000e\u0010\u0013\u001a\u00020\u00102\u0006\u0010\u0014\u001a\u00020\u0015J\u0010\u0010\u0016\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012H\u0002J\u000e\u0010\u0017\u001a\u00020\u00102\u0006\u0010\u0014\u001a\u00020\u0015R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000bX\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0018"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/ReviewPrompt;", "", "()V", "GAP_MS", "", "KEY_DAYS", "", "KEY_LAST_DAY", "KEY_LAST_SHOWN", "KEY_SHOWN", "MAX_SHOWN", "", "PACKAGE", "PREFS", "REQUIRED_DAYS", "onAppUsed", "", "activity", "Landroid/app/Activity;", "openStorePage", "context", "Landroid/content/Context;", "requestReview", "shareApp", "app_release"})
public final class ReviewPrompt {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS = "review_prompt";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_DAYS = "use_days";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_LAST_DAY = "last_day";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_SHOWN = "shown_count";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_LAST_SHOWN = "last_shown";
    private static final int REQUIRED_DAYS = 6;
    private static final int MAX_SHOWN = 3;
    private static final long GAP_MS = 2592000000L;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PACKAGE = "com.etudiantsdroitmaroc.app";
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.ReviewPrompt INSTANCE = null;
    
    private ReviewPrompt() {
        super();
    }
    
    /**
     * كتنادى فـ onResume ديال الشاشة الرئيسية
     */
    public final void onAppUsed(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity) {
    }
    
    private final void requestReview(android.app.Activity activity) {
    }
    
    /**
     * زر "قيّم التطبيق" فالإعدادات: كيفتح صفحة التطبيق فبلاي ستور
     */
    public final void openStorePage(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    /**
     * زر "شارك التطبيق"
     */
    public final void shareApp(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
}