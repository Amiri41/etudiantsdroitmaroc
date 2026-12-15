package com.etudiantsdroitmaroc.app.utils;

/**
 * إرسال الإشعارات عبر Cloudflare Worker.
 * التطبيق كيصيفط الـ Firebase ID token ديال المستعمل (ماشي كلمة سرية ثابتة)،
 * والـ Worker كيتحقق منو، وكيتأكد بلي المرسل فعلا طرف فالمحادثة ولا عندو طلب صداقة،
 * وكيجيب توكن الإشعار بنفسو (التطبيق ما بقاش خاصو يقرا توكنات الآخرين).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0010\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0082@\u00a2\u0006\u0002\u0010\u000eJ0\u0010\u000f\u001a\u00020\u000b2\u0006\u0010\u0010\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0012\u001a\u00020\u00062\b\b\u0002\u0010\u0013\u001a\u00020\u0006H\u0086@\u00a2\u0006\u0002\u0010\u0014J&\u0010\u0015\u001a\u00020\u000b2\u0006\u0010\u0016\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0012\u001a\u00020\u0006H\u0086@\u00a2\u0006\u0002\u0010\u0017J8\u0010\u0018\u001a\u00020\u000b2\u0006\u0010\u0019\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0012\u001a\u00020\u00062\b\b\u0002\u0010\u001b\u001a\u00020\u0006H\u0086@\u00a2\u0006\u0002\u0010\u001cR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001d"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/PushNotifier;", "", "()V", "JSON_TYPE", "Lokhttp3/MediaType;", "TAG", "", "WORKER_URL", "client", "Lokhttp3/OkHttpClient;", "post", "", "json", "Lorg/json/JSONObject;", "(Lorg/json/JSONObject;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "sendChat", "threadId", "title", "message", "messageId", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "sendFriendRequest", "toUid", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "sendPostActivity", "postId", "action", "commentId", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_release"})
public final class PushNotifier {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String TAG = "PushNotifier";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String WORKER_URL = "https://etudiants-notify.wamiri459.workers.dev";
    @org.jetbrains.annotations.NotNull()
    private static final okhttp3.MediaType JSON_TYPE = null;
    @org.jetbrains.annotations.NotNull()
    private static final okhttp3.OkHttpClient client = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.PushNotifier INSTANCE = null;
    
    private PushNotifier() {
        super();
    }
    
    /**
     * إشعار رسالة جديدة للطرف الآخر فالمحادثة
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object sendChat(@org.jetbrains.annotations.NotNull()
    java.lang.String threadId, @org.jetbrains.annotations.NotNull()
    java.lang.String title, @org.jetbrains.annotations.NotNull()
    java.lang.String message, @org.jetbrains.annotations.NotNull()
    java.lang.String messageId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * إشعار لكاتب المنشور: إعجاب ولا تعليق جديد (الـ Worker كيتأكد بلي الإعجاب/التعليق كاين)
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object sendPostActivity(@org.jetbrains.annotations.NotNull()
    java.lang.String postId, @org.jetbrains.annotations.NotNull()
    java.lang.String action, @org.jetbrains.annotations.NotNull()
    java.lang.String title, @org.jetbrains.annotations.NotNull()
    java.lang.String message, @org.jetbrains.annotations.NotNull()
    java.lang.String commentId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * إشعار طلب صداقة (كيتقبل فقط إلا كان الطلب كاين عند الطرف الآخر)
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object sendFriendRequest(@org.jetbrains.annotations.NotNull()
    java.lang.String toUid, @org.jetbrains.annotations.NotNull()
    java.lang.String title, @org.jetbrains.annotations.NotNull()
    java.lang.String message, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.lang.Object post(org.json.JSONObject json, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
}