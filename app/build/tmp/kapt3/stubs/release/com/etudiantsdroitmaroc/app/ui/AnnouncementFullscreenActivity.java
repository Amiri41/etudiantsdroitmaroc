package com.etudiantsdroitmaroc.app.ui;

/**
 * إعلان بشاشة كاملة. أشكال:
 * 1) تصميم جاهز: صورة مدورة + عنوان + نص + زر (من حقول لوحة الأدمن)
 * 2) فيديو: يوتيوب (كيفتح مشغل التطبيق) أو mp4 مباشر (كيشتغل داخل الإعلان)
 * 3) HTML+CSS من لوحة الأدمن (JavaScript معطل): إلا كان htmlContent موجود
 * دايما كاينة علامة "إعلان" وزر إغلاق واضح.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u0000 \u001d2\u00020\u0001:\u0001\u001dB\u0005\u00a2\u0006\u0002\u0010\u0002J8\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\b2\u0006\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\b2\u0006\u0010\r\u001a\u00020\bH\u0002J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\bH\u0002J\u0012\u0010\u0011\u001a\u00020\u00062\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0014J\u0010\u0010\u0014\u001a\u00020\u00062\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u0010\u0010\u0017\u001a\u00020\u00062\u0006\u0010\u0010\u001a\u00020\bH\u0002J\u0010\u0010\u0018\u001a\u00020\u00062\u0006\u0010\u0019\u001a\u00020\bH\u0002J\u0018\u0010\u001a\u001a\u00020\u00062\u0006\u0010\u0010\u001a\u00020\b2\u0006\u0010\u001b\u001a\u00020\u000fH\u0002J\u0012\u0010\u001c\u001a\u0004\u0018\u00010\b2\u0006\u0010\u0010\u001a\u00020\bH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001e"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/AnnouncementFullscreenActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivityAnnouncementFullscreenBinding;", "bindNative", "", "title", "", "message", "imageUrl", "linkUrl", "buttonText", "videoUrl", "isDirectVideo", "", "url", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "openExternal", "uri", "Landroid/net/Uri;", "playInline", "showHtml", "html", "showMedia", "video", "youtubeId", "Companion", "app_release"})
public final class AnnouncementFullscreenActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivityAnnouncementFullscreenBinding binding;
    @org.jetbrains.annotations.NotNull()
    private static final kotlin.text.Regex YT_REGEX = null;
    @org.jetbrains.annotations.NotNull()
    private static final com.etudiantsdroitmaroc.app.ui.AnnouncementFullscreenActivity.Companion Companion = null;
    
    public AnnouncementFullscreenActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void bindNative(java.lang.String title, java.lang.String message, java.lang.String imageUrl, java.lang.String linkUrl, java.lang.String buttonText, java.lang.String videoUrl) {
    }
    
    private final void showMedia(java.lang.String url, boolean video) {
    }
    
    private final void playInline(java.lang.String url) {
    }
    
    private final java.lang.String youtubeId(java.lang.String url) {
        return null;
    }
    
    private final boolean isDirectVideo(java.lang.String url) {
        return false;
    }
    
    private final void showHtml(java.lang.String html) {
    }
    
    /**
     * كنفتحو غير http/https/mailto/tel، وبلا crash إلا ما كاين حتى تطبيق
     */
    private final void openExternal(android.net.Uri uri) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0082\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u0011\u0010\u0003\u001a\u00020\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/AnnouncementFullscreenActivity$Companion;", "", "()V", "YT_REGEX", "Lkotlin/text/Regex;", "getYT_REGEX", "()Lkotlin/text/Regex;", "app_release"})
    static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final kotlin.text.Regex getYT_REGEX() {
            return null;
        }
    }
}