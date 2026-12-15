package com.etudiantsdroitmaroc.app.utils;

/**
 * كيستقبل الإشعارات (رسالة جديدة، منشور جديد...).
 * الإرسال كيتم عبر Cloudflare Worker (بديل مجاني لـ Cloud Functions) - شوف PushNotifier.kt.
 * هاد الملف كيدير الاستقبال والعرض فالهاتف.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u000e\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0002J\u0010\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u0007H\u0016J\u0010\u0010\b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\nH\u0016J0\u0010\u000b\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00020\n2\u0006\u0010\u0010\u001a\u00020\nH\u0002J0\u0010\u0011\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\n2\u0006\u0010\u0012\u001a\u00020\n2\u0006\u0010\u0013\u001a\u00020\n2\u0006\u0010\u0014\u001a\u00020\nH\u0002J\u0018\u0010\u0015\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\nH\u0002J \u0010\u0016\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\n2\u0006\u0010\u0017\u001a\u00020\nH\u0002\u00a8\u0006\u0018"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/NotificationService;", "Lcom/google/firebase/messaging/FirebaseMessagingService;", "()V", "createChannelIfNeeded", "", "onMessageReceived", "message", "Lcom/google/firebase/messaging/RemoteMessage;", "onNewToken", "token", "", "showAnnouncementNotification", "title", "body", "type", "imageUrl", "linkUrl", "showChatNotification", "threadId", "otherUid", "otherName", "showNotification", "showPostActivityNotification", "postId", "app_release"})
public final class NotificationService extends com.google.firebase.messaging.FirebaseMessagingService {
    
    public NotificationService() {
        super();
    }
    
    @java.lang.Override()
    public void onNewToken(@org.jetbrains.annotations.NotNull()
    java.lang.String token) {
    }
    
    @java.lang.Override()
    public void onMessageReceived(@org.jetbrains.annotations.NotNull()
    com.google.firebase.messaging.RemoteMessage message) {
    }
    
    /**
     * إشعار إعلان جماعي - ملي يضغط عليه المستخدم كيدخل مباشرة للصفحة الاحترافية بشاشة كاملة
     */
    private final void showAnnouncementNotification(java.lang.String title, java.lang.String body, java.lang.String type, java.lang.String imageUrl, java.lang.String linkUrl) {
    }
    
    /**
     * إشعار إعجاب/تعليق: كيفتح التعليقات ديال المنشور
     */
    private final void showPostActivityNotification(java.lang.String title, java.lang.String body, java.lang.String postId) {
    }
    
    private final void showNotification(java.lang.String title, java.lang.String body) {
    }
    
    /**
     * إشعار رسالة: قناة بأهمية عالية، كيفتح المحادثة مباشرة، وما كيبانش إلا كنتي فنفس المحادثة
     */
    private final void showChatNotification(java.lang.String title, java.lang.String body, java.lang.String threadId, java.lang.String otherUid, java.lang.String otherName) {
    }
    
    private final void createChannelIfNeeded() {
    }
}