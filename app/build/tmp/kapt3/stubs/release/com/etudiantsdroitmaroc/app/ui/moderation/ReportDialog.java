package com.etudiantsdroitmaroc.app.ui.moderation;

/**
 * كنعرض dialog بسيط للإبلاغ عن محتوى (منشور/تعليق/رسالة/مستخدم)
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J8\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\n2\u0010\b\u0002\u0010\f\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\rJ@\u0010\u000e\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\u000f\u001a\u00020\n2\u0006\u0010\u0010\u001a\u00020\n2\u0006\u0010\u0011\u001a\u00020\n2\u0006\u0010\u0012\u001a\u00020\n2\b\b\u0002\u0010\u0013\u001a\u00020\n\u00a8\u0006\u0014"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/moderation/ReportDialog;", "", "()V", "confirmBlock", "", "context", "Landroid/content/Context;", "scope", "Landroidx/lifecycle/LifecycleCoroutineScope;", "targetUid", "", "targetName", "onBlocked", "Lkotlin/Function0;", "show", "targetType", "targetId", "targetOwnerUid", "targetOwnerName", "targetPath", "app_release"})
public final class ReportDialog {
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.ui.moderation.ReportDialog INSTANCE = null;
    
    private ReportDialog() {
        super();
    }
    
    public final void show(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    androidx.lifecycle.LifecycleCoroutineScope scope, @org.jetbrains.annotations.NotNull()
    java.lang.String targetType, @org.jetbrains.annotations.NotNull()
    java.lang.String targetId, @org.jetbrains.annotations.NotNull()
    java.lang.String targetOwnerUid, @org.jetbrains.annotations.NotNull()
    java.lang.String targetOwnerName, @org.jetbrains.annotations.NotNull()
    java.lang.String targetPath) {
    }
    
    /**
     * كنعرض تأكيد قبل حظر مستخدم
     */
    public final void confirmBlock(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    androidx.lifecycle.LifecycleCoroutineScope scope, @org.jetbrains.annotations.NotNull()
    java.lang.String targetUid, @org.jetbrains.annotations.NotNull()
    java.lang.String targetName, @org.jetbrains.annotations.Nullable()
    kotlin.jvm.functions.Function0<kotlin.Unit> onBlocked) {
    }
}