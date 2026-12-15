package com.etudiantsdroitmaroc.app.utils;

/**
 * كنطلبو من المستخدم يقيّم التطبيق عبر النافذة الرسمية ديال Google Play
 * (بلا ما نخرجوه من التطبيق). كنطلبوها غير بعد استعمال حقيقي، وماشي كل مرة.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fJ\u0010\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0010"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/ReviewHelper;", "", "()V", "KEY_ACTION_COUNT", "", "KEY_REVIEW_ASKED", "PREFS_NAME", "THRESHOLD", "", "recordPositiveAction", "", "context", "Landroid/content/Context;", "requestReview", "activity", "Landroid/app/Activity;", "app_release"})
public final class ReviewHelper {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS_NAME = "app_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_ACTION_COUNT = "positive_action_count";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_REVIEW_ASKED = "review_already_asked";
    private static final int THRESHOLD = 5;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.ReviewHelper INSTANCE = null;
    
    private ReviewHelper() {
        super();
    }
    
    /**
     * كنزيدو نقطة كل مرة المستخدم كيدير فعل إيجابي (تحميل، مشاهدة فيديو...)
     */
    public final void recordPositiveAction(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    private final void requestReview(android.app.Activity activity) {
    }
}