package com.etudiantsdroitmaroc.app.data.remote;

/**
 * كيمسح بيانات المستعمل من Firestore ملي كيحذف حسابو (متطلب Google Play).
 * كل خطوة مستقلة: إلا فشلات وحدة (بحال index ناقص) الباقي كيكمل، وكيرجع false
 * باش التطبيق يعلم المستعمل بلي شي حاجة تبقات (والحساب كيتمسح على كل حال).
 * ما كيمسحش: الإبلاغات (كتبقى لحماية المستعملين)، الإعجابات (علامة بلا محتوى)، صور imgbb.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u000f\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0016\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0082@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\n\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0082@\u00a2\u0006\u0002\u0010\tJ\u001c\u0010\u000b\u001a\u00020\u00062\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000e0\rH\u0082@\u00a2\u0006\u0002\u0010\u000fJ\u0016\u0010\u0010\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0082@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0082@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\u0012\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0082@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\u0013\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0082@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0007\u001a\u00020\bH\u0086@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\u0016\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0082@\u00a2\u0006\u0002\u0010\tR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0017"}, d2 = {"Lcom/etudiantsdroitmaroc/app/data/remote/AccountDataEraser;", "", "db", "Lcom/google/firebase/firestore/FirebaseFirestore;", "(Lcom/google/firebase/firestore/FirebaseFirestore;)V", "clearThreadPreviews", "", "uid", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteFriendLinks", "deleteInBatches", "refs", "", "Lcom/google/firebase/firestore/DocumentReference;", "(Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteMyComments", "deleteMyMessages", "deleteMyPosts", "deleteOwnLists", "eraseAll", "", "leaveGroups", "app_release"})
public final class AccountDataEraser {
    @org.jetbrains.annotations.NotNull()
    private final com.google.firebase.firestore.FirebaseFirestore db = null;
    
    public AccountDataEraser(@org.jetbrains.annotations.NotNull()
    com.google.firebase.firestore.FirebaseFirestore db) {
        super();
    }
    
    /**
     * true = كلشي تمسح. false = شي خطوة فشلات.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object eraseAll(@org.jetbrains.annotations.NotNull()
    java.lang.String uid, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
    
    /**
     * تعليقاتي فجميع المنشورات + تنقيص عداد التعليقات (كل تحديث -1 كيوافق القواعد)
     */
    private final java.lang.Object deleteMyComments(java.lang.String uid, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * الرسائل اللي صيفطت: دردشة خاصة + مجموعات المنتدى (كلاهما فيه senderUid)
     */
    private final java.lang.Object deleteMyMessages(java.lang.String uid, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * معاينة آخر رسالة فالمحادثات الخاصة ممكن تكون ديالي: نفرغوها
     */
    private final java.lang.Object clearThreadPreviews(java.lang.String uid, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.lang.Object leaveGroups(java.lang.String uid, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.lang.Object deleteMyPosts(java.lang.String uid, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * نمسحو راسي من لوائح أصدقاء الآخرين (كان كيبقى ظاهر عندهم)
     */
    private final java.lang.Object deleteFriendLinks(java.lang.String uid, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.lang.Object deleteOwnLists(java.lang.String uid, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.lang.Object deleteInBatches(java.util.List<? extends com.google.firebase.firestore.DocumentReference> refs, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    public AccountDataEraser() {
        super();
    }
}