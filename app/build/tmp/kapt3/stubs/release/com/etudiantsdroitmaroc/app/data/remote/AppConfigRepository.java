package com.etudiantsdroitmaroc.app.data.remote;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0086@\u00a2\u0006\u0002\u0010\u0007J\u0010\u0010\b\u001a\u0004\u0018\u00010\u0006H\u0086@\u00a2\u0006\u0002\u0010\u0007J\u001e\u0010\t\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\n2\u0006\u0010\f\u001a\u00020\rH\u0086@\u00a2\u0006\u0002\u0010\u000eJ\u000e\u0010\u000f\u001a\u00020\u0006H\u0086@\u00a2\u0006\u0002\u0010\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0010"}, d2 = {"Lcom/etudiantsdroitmaroc/app/data/remote/AppConfigRepository;", "", "()V", "firestore", "Lcom/google/firebase/firestore/FirebaseFirestore;", "getCachedSectionsConfig", "Lcom/etudiantsdroitmaroc/app/data/model/AppSectionsConfig;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getFreshSectionsConfig", "getHomeOrder", "", "", "source", "Lcom/google/firebase/firestore/Source;", "(Lcom/google/firebase/firestore/Source;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getSectionsConfig", "app_release"})
public final class AppConfigRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.google.firebase.firestore.FirebaseFirestore firestore = null;
    
    public AppConfigRepository() {
        super();
    }
    
    /**
     * من الكاش المحلي مباشرة (null إلا ماكانش) - فوري
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getCachedSectionsConfig(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.etudiantsdroitmaroc.app.data.model.AppSectionsConfig> $completion) {
        return null;
    }
    
    /**
     * من السيرفر (null إلا فشل) - كيحدث الكاش أوتوماتيكيا
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getFreshSectionsConfig(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.etudiantsdroitmaroc.app.data.model.AppSectionsConfig> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getSectionsConfig(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.etudiantsdroitmaroc.app.data.model.AppSectionsConfig> $completion) {
        return null;
    }
    
    /**
     * ترتيب الصفحة الرئيسية (الأقسام + أماكن الإعلانات): null إلا ماكاينش ولا فشل
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getHomeOrder(@org.jetbrains.annotations.NotNull()
    com.google.firebase.firestore.Source source, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<java.lang.String>> $completion) {
        return null;
    }
}