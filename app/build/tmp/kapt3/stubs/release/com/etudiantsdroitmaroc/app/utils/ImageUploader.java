package com.etudiantsdroitmaroc.app.utils;

/**
 * رفع الصور عبر الـ Worker (كيرفعها لـ imgbb): مفتاح imgbb كيبقى فالـ Worker فقط،
 * والتطبيق كيصيفط الصورة مع الـ Firebase ID token ديال المستعمل.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J,\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00060\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u000f\u0010\u0010R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u0082\u0002\u000b\n\u0002\b!\n\u0005\b\u00a1\u001e0\u0001\u00a8\u0006\u0011"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/ImageUploader;", "", "()V", "MAX_BYTES", "", "UPLOAD_URL", "", "client", "Lokhttp3/OkHttpClient;", "uploadImage", "Lkotlin/Result;", "context", "Landroid/content/Context;", "uri", "Landroid/net/Uri;", "uploadImage-0E7RQCE", "(Landroid/content/Context;Landroid/net/Uri;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_release"})
public final class ImageUploader {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String UPLOAD_URL = "https://etudiants-notify.wamiri459.workers.dev/upload";
    private static final int MAX_BYTES = 8388608;
    @org.jetbrains.annotations.NotNull()
    private static final okhttp3.OkHttpClient client = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.ImageUploader INSTANCE = null;
    
    private ImageUploader() {
        super();
    }
}