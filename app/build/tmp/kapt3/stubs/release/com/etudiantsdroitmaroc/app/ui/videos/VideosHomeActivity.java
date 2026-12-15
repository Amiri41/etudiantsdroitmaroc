package com.etudiantsdroitmaroc.app.ui.videos;

/**
 * شجرة الفيديوهات (مستقلة عن PDF): بلا extras = زرين (خاص/عام)، section = الفصول،
 * section + chapterId = المواد، والمادة كتفتح VideosListActivity (بطاقات الفيديو).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0082@\u00a2\u0006\u0002\u0010\u0015J\b\u0010\u0016\u001a\u00020\u0017H\u0002J\u0012\u0010\u0018\u001a\u00020\u00172\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0014J\u0010\u0010\u001b\u001a\u00020\u00172\u0006\u0010\u001c\u001a\u00020\rH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u000b\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\fX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001d"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/videos/VideosHomeActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "adapter", "Lcom/etudiantsdroitmaroc/app/ui/common/NavButtonAdapter;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivityVideosHomeBinding;", "chapterId", "", "chaptersRepository", "Lcom/etudiantsdroitmaroc/app/data/remote/VideoChaptersRepository;", "lastItems", "", "Lcom/etudiantsdroitmaroc/app/ui/common/NavItem;", "section", "subjectsRepository", "Lcom/etudiantsdroitmaroc/app/data/remote/VideoSubjectsRepository;", "fetchAndRender", "", "source", "Lcom/google/firebase/firestore/Source;", "(Lcom/google/firebase/firestore/Source;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "load", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onItemClick", "item", "app_release"})
public final class VideosHomeActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivityVideosHomeBinding binding;
    @org.jetbrains.annotations.NotNull()
    private final com.etudiantsdroitmaroc.app.data.remote.VideoChaptersRepository chaptersRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.etudiantsdroitmaroc.app.data.remote.VideoSubjectsRepository subjectsRepository = null;
    private com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter adapter;
    @org.jetbrains.annotations.Nullable()
    private java.lang.String section;
    @org.jetbrains.annotations.Nullable()
    private java.lang.String chapterId;
    @org.jetbrains.annotations.Nullable()
    private java.util.List<com.etudiantsdroitmaroc.app.ui.common.NavItem> lastItems;
    
    public VideosHomeActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void onItemClick(com.etudiantsdroitmaroc.app.ui.common.NavItem item) {
    }
    
    private final void load() {
    }
    
    private final java.lang.Object fetchAndRender(com.google.firebase.firestore.Source source, kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
}