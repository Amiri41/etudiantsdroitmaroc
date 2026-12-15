package com.etudiantsdroitmaroc.app.ui.videos;

/**
 * مشغّل يوتيوب داخل التطبيق (IFrame Player API):
 * - كيقبل معرّف أو أي رابط (watch / youtu.be / live / embed / shorts)، يعني حتى روابط البث المباشر.
 * - إلا فشل التضمين (صاحب الفيديو منع التشغيل خارج يوتيوب...) كنعاودو مرة وحدة بنطاق youtube-nocookie،
 *  وإلا بقا الخطأ كتبان رسالة وزر "افتح فـ YouTube".
 * - تكبير الشاشة (fullscreen) مدعوم.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u0000 *2\u00020\u0001:\u0002*+B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0018\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00062\u0006\u0010\u0017\u001a\u00020\bH\u0002J\b\u0010\u0018\u001a\u00020\u0015H\u0002J\u0010\u0010\u0019\u001a\u00020\u00152\u0006\u0010\u001a\u001a\u00020\fH\u0002J\u0010\u0010\u001b\u001a\u00020\u00152\u0006\u0010\u001c\u001a\u00020\u000eH\u0002J\u0012\u0010\u001d\u001a\u00020\u00152\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fH\u0015J\b\u0010 \u001a\u00020\u0015H\u0014J\b\u0010!\u001a\u00020\u0015H\u0014J\b\u0010\"\u001a\u00020\u0015H\u0014J\b\u0010#\u001a\u00020\u0015H\u0002J\u0010\u0010$\u001a\u00020\u00152\u0006\u0010%\u001a\u00020&H\u0002J\b\u0010\'\u001a\u00020\u0015H\u0002J\u0010\u0010(\u001a\u00020\u00152\u0006\u0010)\u001a\u00020\fH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u000eX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006,"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/videos/VideoPlayerActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivityVideoPlayerBinding;", "customView", "Landroid/view/View;", "customViewCallback", "Landroid/webkit/WebChromeClient$CustomViewCallback;", "handler", "Landroid/os/Handler;", "originalOrientation", "", "retriedNoCookie", "", "started", "videoId", "", "watchdog", "Ljava/lang/Runnable;", "enterFullscreen", "", "view", "callback", "exitFullscreen", "handlePlayerError", "code", "loadPlayer", "noCookie", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onDestroy", "onPause", "onResume", "onWatchdogFired", "openExternal", "uri", "Landroid/net/Uri;", "openInYoutube", "showErrorOverlay", "messageRes", "Companion", "PlayerBridge", "app_release"})
public final class VideoPlayerActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivityVideoPlayerBinding binding;
    @org.jetbrains.annotations.NotNull()
    private java.lang.String videoId = "";
    private boolean retriedNoCookie = false;
    private boolean started = false;
    @org.jetbrains.annotations.NotNull()
    private final android.os.Handler handler = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.Runnable watchdog = null;
    @org.jetbrains.annotations.Nullable()
    private android.view.View customView;
    @org.jetbrains.annotations.Nullable()
    private android.webkit.WebChromeClient.CustomViewCallback customViewCallback;
    private int originalOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String ORIGIN = "https://amiri41.github.io";
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.ui.videos.VideoPlayerActivity.Companion Companion = null;
    
    public VideoPlayerActivity() {
        super();
    }
    
    @java.lang.Override()
    @android.annotation.SuppressLint(value = {"SetJavaScriptEnabled"})
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void loadPlayer(boolean noCookie) {
    }
    
    private final void onWatchdogFired() {
    }
    
    private final void showErrorOverlay(int messageRes) {
    }
    
    private final void handlePlayerError(int code) {
    }
    
    private final void openInYoutube() {
    }
    
    private final void openExternal(android.net.Uri uri) {
    }
    
    private final void enterFullscreen(android.view.View view, android.webkit.WebChromeClient.CustomViewCallback callback) {
    }
    
    private final void exitFullscreen() {
    }
    
    @java.lang.Override()
    protected void onPause() {
    }
    
    @java.lang.Override()
    protected void onResume() {
    }
    
    @java.lang.Override()
    protected void onDestroy() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0005"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/videos/VideoPlayerActivity$Companion;", "", "()V", "ORIGIN", "", "app_release"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
    
    /**
     * كيتنادى من JavaScript
     */
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J\b\u0010\u0007\u001a\u00020\u0004H\u0007\u00a8\u0006\b"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/videos/VideoPlayerActivity$PlayerBridge;", "", "(Lcom/etudiantsdroitmaroc/app/ui/videos/VideoPlayerActivity;)V", "onPlayerError", "", "code", "", "onPlayerReady", "app_release"})
    final class PlayerBridge {
        
        public PlayerBridge() {
            super();
        }
        
        @android.webkit.JavascriptInterface()
        public final void onPlayerReady() {
        }
        
        @android.webkit.JavascriptInterface()
        public final void onPlayerError(int code) {
        }
    }
}