package com.etudiantsdroitmaroc.app.ui.videos;

/**
 * بطاقات فيديوهات مادة معينة (صورة، عنوان marquee، وصف 4 أسطر)، من الكاش أولا
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u001e\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012H\u0082@\u00a2\u0006\u0002\u0010\u0013J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\tH\u0002J\u0010\u0010\u0017\u001a\u00020\u00152\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u0012\u0010\u0018\u001a\u00020\u00152\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0014J\u0010\u0010\u001b\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\tH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\n\u0012\u0004\u0012\u00020\t\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001c"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/videos/VideosListActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "adapter", "Lcom/etudiantsdroitmaroc/app/ui/common/ContentCardAdapter;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivityVideosListBinding;", "lastVideos", "", "Lcom/etudiantsdroitmaroc/app/data/model/VideoLesson;", "repository", "Lcom/etudiantsdroitmaroc/app/data/remote/VideosRepository;", "videos", "fetchAndRender", "", "videoSubjectId", "", "source", "Lcom/google/firebase/firestore/Source;", "(Ljava/lang/String;Lcom/google/firebase/firestore/Source;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "launchVideoPlayer", "", "video", "load", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "openVideo", "app_release"})
public final class VideosListActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivityVideosListBinding binding;
    @org.jetbrains.annotations.NotNull()
    private final com.etudiantsdroitmaroc.app.data.remote.VideosRepository repository = null;
    private com.etudiantsdroitmaroc.app.ui.common.ContentCardAdapter adapter;
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.etudiantsdroitmaroc.app.data.model.VideoLesson> videos;
    @org.jetbrains.annotations.Nullable()
    private java.util.List<com.etudiantsdroitmaroc.app.data.model.VideoLesson> lastVideos;
    
    public VideosListActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void load(java.lang.String videoSubjectId) {
    }
    
    private final java.lang.Object fetchAndRender(java.lang.String videoSubjectId, com.google.firebase.firestore.Source source, kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
    
    private final void openVideo(com.etudiantsdroitmaroc.app.data.model.VideoLesson video) {
    }
    
    private final void launchVideoPlayer(com.etudiantsdroitmaroc.app.data.model.VideoLesson video) {
    }
}