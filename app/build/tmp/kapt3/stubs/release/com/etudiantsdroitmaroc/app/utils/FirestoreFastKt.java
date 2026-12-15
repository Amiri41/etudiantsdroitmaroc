package com.etudiantsdroitmaroc.app.utils;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000N\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\u001aD\u0010\u0003\u001a\u00020\u00042\u0016\u0010\u0005\u001a\u0012\u0012\b\u0012\u00060\u0007j\u0002`\b\u0012\u0004\u0012\u00020\u00040\u00062\u001c\u0010\t\u001a\u0018\b\u0001\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00040\n\u0012\u0006\u0012\u0004\u0018\u00010\u000b0\u0006H\u0086@\u00a2\u0006\u0002\u0010\f\u001a\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0002\u001a\u001e\u0010\u0011\u001a\u00020\u0012*\u00020\u00132\n\u0010\u0014\u001a\u00060\u0007j\u0002`\bH\u0082@\u00a2\u0006\u0002\u0010\u0015\u001a\u0012\u0010\u0016\u001a\u00020\u0012*\u00020\u0013H\u0086@\u00a2\u0006\u0002\u0010\u0017\u001a\u0012\u0010\u0016\u001a\u00020\u0018*\u00020\u0019H\u0086@\u00a2\u0006\u0002\u0010\u001a\u001a\u0012\u0010\u001b\u001a\u00020\u0012*\u00020\u0013H\u0086@\u00a2\u0006\u0002\u0010\u0017\u001a\u0012\u0010\u001b\u001a\u00020\u0018*\u00020\u0019H\u0086@\u00a2\u0006\u0002\u0010\u001a\u001a\u001e\u0010\u001c\u001a\u00020\u0018*\u00020\u00192\n\u0010\u0014\u001a\u00060\u0007j\u0002`\bH\u0082@\u00a2\u0006\u0002\u0010\u001d\"\u000e\u0010\u0000\u001a\u00020\u0001X\u0082T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0002\u001a\u00020\u0001X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001e"}, d2 = {"SERVER_TIMEOUT_MS", "", "STRICT_SERVER_TIMEOUT_MS", "cacheThenServer", "", "onError", "Lkotlin/Function1;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "block", "Lkotlin/coroutines/Continuation;", "", "(Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "isTransient", "", "e", "Lcom/google/firebase/firestore/FirebaseFirestoreException;", "docCacheOrThrow", "Lcom/google/firebase/firestore/DocumentSnapshot;", "Lcom/google/firebase/firestore/DocumentReference;", "cause", "(Lcom/google/firebase/firestore/DocumentReference;Ljava/lang/Exception;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getFast", "(Lcom/google/firebase/firestore/DocumentReference;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "Lcom/google/firebase/firestore/QuerySnapshot;", "Lcom/google/firebase/firestore/Query;", "(Lcom/google/firebase/firestore/Query;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getFastStrict", "queryCacheOrThrow", "(Lcom/google/firebase/firestore/Query;Ljava/lang/Exception;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_release"})
public final class FirestoreFastKt {
    private static final long SERVER_TIMEOUT_MS = 3500L;
    private static final long STRICT_SERVER_TIMEOUT_MS = 8000L;
    
    /**
     * قراءة سريعة: السيرفر أولا بمهلة قصيرة، وإلا ضعف النت ولا انقطع كنرجعو للكاش بلا ما نبقاو نتسناو.
     * داخل CacheOnly كنقراو من الكاش مباشرة.
     */
    @org.jetbrains.annotations.Nullable()
    public static final java.lang.Object getFast(@org.jetbrains.annotations.NotNull()
    com.google.firebase.firestore.Query $this$getFast, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.google.firebase.firestore.QuerySnapshot> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public static final java.lang.Object getFast(@org.jetbrains.annotations.NotNull()
    com.google.firebase.firestore.DocumentReference $this$getFast, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.google.firebase.firestore.DocumentSnapshot> $completion) {
        return null;
    }
    
    private static final boolean isTransient(com.google.firebase.firestore.FirebaseFirestoreException e) {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable()
    public static final java.lang.Object getFastStrict(@org.jetbrains.annotations.NotNull()
    com.google.firebase.firestore.Query $this$getFastStrict, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.google.firebase.firestore.QuerySnapshot> $completion) {
        return null;
    }
    
    private static final java.lang.Object queryCacheOrThrow(com.google.firebase.firestore.Query $this$queryCacheOrThrow, java.lang.Exception cause, kotlin.coroutines.Continuation<? super com.google.firebase.firestore.QuerySnapshot> $completion) {
        return null;
    }
    
    /**
     * مستند: النتيجة من السيرفر مضمونة. فالمهلة/انقطاع الشبكة كنرجعو غير مستند موجود فالكاش، وإلا خطأ (ما كنخمنوش).
     */
    @org.jetbrains.annotations.Nullable()
    public static final java.lang.Object getFastStrict(@org.jetbrains.annotations.NotNull()
    com.google.firebase.firestore.DocumentReference $this$getFastStrict, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.google.firebase.firestore.DocumentSnapshot> $completion) {
        return null;
    }
    
    private static final java.lang.Object docCacheOrThrow(com.google.firebase.firestore.DocumentReference $this$docCacheOrThrow, java.lang.Exception cause, kotlin.coroutines.Continuation<? super com.google.firebase.firestore.DocumentSnapshot> $completion) {
        return null;
    }
    
    /**
     * كيشغل [block] جوج مرات: الأولى من الكاش (عرض فوري)، والثانية من السيرفر (تحديث).
     * إلا كان المحتوى بان من الكاش وفشل السيرفر (بلا نت)، ما كنطلعوش خطأ.
     */
    @org.jetbrains.annotations.Nullable()
    public static final java.lang.Object cacheThenServer(@org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super java.lang.Exception, kotlin.Unit> onError, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super kotlin.coroutines.Continuation<? super kotlin.Unit>, ? extends java.lang.Object> block, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
}