package com.etudiantsdroitmaroc.app.data.remote;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006H\u0086@\u00a2\u0006\u0002\u0010\bJ&\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00070\u00062\u0006\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\rH\u0086@\u00a2\u0006\u0002\u0010\u000eR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000f"}, d2 = {"Lcom/etudiantsdroitmaroc/app/data/remote/VideosRepository;", "", "()V", "firestore", "Lcom/google/firebase/firestore/FirebaseFirestore;", "getVideos", "", "Lcom/etudiantsdroitmaroc/app/data/model/VideoLesson;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getVideosForVideoSubject", "videoSubjectId", "", "source", "Lcom/google/firebase/firestore/Source;", "(Ljava/lang/String;Lcom/google/firebase/firestore/Source;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_release"})
public final class VideosRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.google.firebase.firestore.FirebaseFirestore firestore = null;
    
    public VideosRepository() {
        super();
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getVideos(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.etudiantsdroitmaroc.app.data.model.VideoLesson>> $completion) {
        return null;
    }
    
    /**
     * الفيديوهات ديال مادة فيديو معينة (videoSubjects) - مستقلة عن مواد PDF
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getVideosForVideoSubject(@org.jetbrains.annotations.NotNull()
    java.lang.String videoSubjectId, @org.jetbrains.annotations.NotNull()
    com.google.firebase.firestore.Source source, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.etudiantsdroitmaroc.app.data.model.VideoLesson>> $completion) {
        return null;
    }
}