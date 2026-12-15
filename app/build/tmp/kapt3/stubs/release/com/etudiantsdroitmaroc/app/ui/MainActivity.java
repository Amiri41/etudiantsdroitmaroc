package com.etudiantsdroitmaroc.app.ui;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\t\u0018\u0000 \u001f2\u00020\u0001:\u0001\u001fB\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u000b\u001a\u00020\fH\u0002J\b\u0010\r\u001a\u00020\fH\u0002J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0006H\u0002J\b\u0010\u0011\u001a\u00020\fH\u0002J\u0012\u0010\u0012\u001a\u00020\f2\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0014J\u0010\u0010\u0015\u001a\u00020\f2\u0006\u0010\u0016\u001a\u00020\u0017H\u0014J\b\u0010\u0018\u001a\u00020\fH\u0014J\u0010\u0010\u0019\u001a\u00020\f2\u0006\u0010\u001a\u001a\u00020\u0014H\u0014J\b\u0010\u001b\u001a\u00020\fH\u0002J\u0010\u0010\u001c\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\u0006H\u0002J\u0010\u0010\u001d\u001a\u00020\t2\u0006\u0010\u0010\u001a\u00020\u0006H\u0002J\b\u0010\u001e\u001a\u00020\fH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001c\u0010\u0007\u001a\u0010\u0012\f\u0012\n \n*\u0004\u0018\u00010\t0\t0\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006 "}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "bottomNav", "Lcom/google/android/material/bottomnavigation/BottomNavigationView;", "currentTabId", "", "notificationPermissionLauncher", "Landroidx/activity/result/ActivityResultLauncher;", "", "kotlin.jvm.PlatformType", "checkNotBanned", "", "cleanOldEmailField", "createTab", "Landroidx/fragment/app/Fragment;", "id", "ensureFcmTokenSaved", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onNewIntent", "intent", "Landroid/content/Intent;", "onResume", "onSaveInstanceState", "outState", "requestNotificationPermissionIfNeeded", "switchToTab", "tagFor", "updateUnreadBadge", "Companion", "app_release"})
public final class MainActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.google.android.material.bottomnavigation.BottomNavigationView bottomNav;
    private int currentTabId;
    @org.jetbrains.annotations.NotNull()
    private final androidx.activity.result.ActivityResultLauncher<java.lang.String> notificationPermissionLauncher = null;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_TAB = "current_tab";
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.ui.MainActivity.Companion Companion = null;
    
    public MainActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    /**
     * مرة وحدة: نمسحو الإيميل القديم من الوثيقة العامة ديال المستعمل
     */
    private final void cleanOldEmailField() {
    }
    
    /**
     * إلا الأدمين وقف الحساب: كنخرجو المستعمل ونرجعوه لصفحة الدخول
     */
    private final void checkNotBanned() {
    }
    
    @java.lang.Override()
    protected void onNewIntent(@org.jetbrains.annotations.NotNull()
    android.content.Intent intent) {
    }
    
    @java.lang.Override()
    protected void onSaveInstanceState(@org.jetbrains.annotations.NotNull()
    android.os.Bundle outState) {
    }
    
    /**
     * التنقل بين التابات: كنخليو كل صفحة حية (إخفاء/إظهار) بدل ما نهدمها ونعاود نبنيوها،
     * هكا التنقل فوري، والمحتوى كيبقى باين، وما كاين حتى إعادة تحميل غير ضرورية.
     */
    private final void switchToTab(int id) {
    }
    
    private final java.lang.String tagFor(int id) {
        return null;
    }
    
    private final androidx.fragment.app.Fragment createTab(int id) {
        return null;
    }
    
    /**
     * Android 13+ (API 33) كيطلب إذن صريح للإشعارات، وإلا ماغاديش تبان حتى لو وصلات من FCM
     */
    private final void requestNotificationPermissionIfNeeded() {
    }
    
    /**
     * كنتأكدو التوكن ديال الإشعارات محفوظ فبروفايل المستخدم، فكل مرة يحل فيها التطبيق.
     */
    private final void ensureFcmTokenSaved() {
    }
    
    @java.lang.Override()
    protected void onResume() {
    }
    
    private final void updateUnreadBadge() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0005"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/MainActivity$Companion;", "", "()V", "KEY_TAB", "", "app_release"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}