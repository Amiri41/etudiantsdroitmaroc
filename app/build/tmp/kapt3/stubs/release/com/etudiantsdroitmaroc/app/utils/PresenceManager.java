package com.etudiantsdroitmaroc.app.utils;

/**
 * حالة "متصل الآن" و"آخر ظهور":
 * - كتتخزن فـ presence/{uid} (ماشي فوثيقة المستعمل العامة). القواعد كتخلي غير صاحبها وأصدقاءو يقراوها.
 * - المستعمل يقدر يخبيها من "حسابي": كتولي isOnline=false وlastSeen=0 وما كتتحدثش.
 * - ProcessLifecycleOwner: الحالة كتوصف التطبيق كامل، مع نبضة كل 30 ثانية.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0010$\n\u0002\u0010\u0000\n\u0000\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u000f\u001a\u00020\u0010H\u0002J\u000e\u0010\u0011\u001a\u00020\u00102\u0006\u0010\u0012\u001a\u00020\nJ\u000e\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0012\u001a\u00020\nJ\b\u0010\u0015\u001a\u00020\u0010H\u0002J\u0010\u0010\u0016\u001a\u00020\u00102\u0006\u0010\u0017\u001a\u00020\u0018H\u0016J\u0010\u0010\u0019\u001a\u00020\u00102\u0006\u0010\u0017\u001a\u00020\u0018H\u0016J\u0010\u0010\u001a\u001a\u00020\u00102\u0006\u0010\u001b\u001a\u00020\u0014H\u0002J\u0016\u0010\u001c\u001a\u00020\u00102\u0006\u0010\u0012\u001a\u00020\n2\u0006\u0010\u001d\u001a\u00020\u0014J\b\u0010\u001e\u001a\u00020\u0010H\u0002J\b\u0010\u001f\u001a\u00020\u0010H\u0002J\b\u0010 \u001a\u00020\u0014H\u0002J\u001c\u0010!\u001a\u00020\u00102\u0012\u0010\"\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020$0#H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006%"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/PresenceManager;", "Landroidx/lifecycle/DefaultLifecycleObserver;", "()V", "HEARTBEAT_MS", "", "KEY_MIGRATED", "", "KEY_VISIBLE", "PREFS", "appContext", "Landroid/content/Context;", "handler", "Landroid/os/Handler;", "heartbeatRunnable", "Ljava/lang/Runnable;", "hideNow", "", "init", "context", "isVisible", "", "migrateOldFieldsOnce", "onStart", "owner", "Landroidx/lifecycle/LifecycleOwner;", "onStop", "setOnline", "online", "setVisible", "visible", "startHeartbeat", "stopHeartbeat", "visibleNow", "writePresence", "data", "", "", "app_release"})
public final class PresenceManager implements androidx.lifecycle.DefaultLifecycleObserver {
    private static final long HEARTBEAT_MS = 30000L;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS = "app_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_VISIBLE = "show_presence";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_MIGRATED = "presence_migrated_v1";
    @org.jetbrains.annotations.NotNull()
    private static final android.os.Handler handler = null;
    @org.jetbrains.annotations.Nullable()
    private static java.lang.Runnable heartbeatRunnable;
    @org.jetbrains.annotations.Nullable()
    private static android.content.Context appContext;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.PresenceManager INSTANCE = null;
    
    private PresenceManager() {
        super();
    }
    
    public final void init(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    public final boolean isVisible(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return false;
    }
    
    /**
     * كيتنادى من "حسابي"
     */
    public final void setVisible(@org.jetbrains.annotations.NotNull()
    android.content.Context context, boolean visible) {
    }
    
    private final boolean visibleNow() {
        return false;
    }
    
    @java.lang.Override()
    public void onStart(@org.jetbrains.annotations.NotNull()
    androidx.lifecycle.LifecycleOwner owner) {
    }
    
    @java.lang.Override()
    public void onStop(@org.jetbrains.annotations.NotNull()
    androidx.lifecycle.LifecycleOwner owner) {
    }
    
    private final void startHeartbeat() {
    }
    
    private final void stopHeartbeat() {
    }
    
    private final void setOnline(boolean online) {
    }
    
    private final void hideNow() {
    }
    
    private final void writePresence(java.util.Map<java.lang.String, ? extends java.lang.Object> data) {
    }
    
    /**
     * مرة وحدة: نمسحو القيم القديمة اللي كانت مكشوفة فوثيقة المستعمل العامة
     */
    private final void migrateOldFieldsOnce() {
    }
}