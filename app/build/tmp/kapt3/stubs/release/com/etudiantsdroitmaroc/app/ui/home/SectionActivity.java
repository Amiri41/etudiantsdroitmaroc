package com.etudiantsdroitmaroc.app.ui.home;

/**
 * قانون خاص / عام: المستوى 1 = الفصول (أزرار عمودية)، المستوى 2 (chapterId) = المواد (أزرار عمودية)،
 * والمادة كتفتح قائمة بطاقات PDF.
 *
 * اللائحة كتقرا من فهرس المكتبة المحلي (بلا حتى قراية فـ Firestore).
 * Firestore كيتستعمل غير كاحتياط إلا ماكانش الفهرس أبدا (أول تشغيل بلا انترنت).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012H\u0082@\u00a2\u0006\u0002\u0010\u0013J\b\u0010\u0014\u001a\u00020\u0015H\u0002J\u0012\u0010\u0016\u001a\u00020\u00152\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0014J\u0010\u0010\u0019\u001a\u00020\u00152\u0006\u0010\u001a\u001a\u00020\rH\u0002J\u0016\u0010\u001b\u001a\u00020\u00152\f\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\r0\fH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u000b\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\fX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001d"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/home/SectionActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "adapter", "Lcom/etudiantsdroitmaroc/app/ui/common/NavButtonAdapter;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivitySectionBinding;", "chapterId", "", "chaptersRepository", "Lcom/etudiantsdroitmaroc/app/data/remote/ChaptersRepository;", "lastItems", "", "Lcom/etudiantsdroitmaroc/app/ui/common/NavItem;", "section", "fetchAndRender", "", "source", "Lcom/google/firebase/firestore/Source;", "(Lcom/google/firebase/firestore/Source;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "load", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onItemClick", "item", "show", "items", "app_release"})
public final class SectionActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivitySectionBinding binding;
    @org.jetbrains.annotations.NotNull()
    private final com.etudiantsdroitmaroc.app.data.remote.ChaptersRepository chaptersRepository = null;
    private com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter adapter;
    @org.jetbrains.annotations.NotNull()
    private java.lang.String section = "private";
    @org.jetbrains.annotations.Nullable()
    private java.lang.String chapterId;
    @org.jetbrains.annotations.Nullable()
    private java.util.List<com.etudiantsdroitmaroc.app.ui.common.NavItem> lastItems;
    
    public SectionActivity() {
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
    
    private final void show(java.util.List<com.etudiantsdroitmaroc.app.ui.common.NavItem> items) {
    }
    
    private final java.lang.Object fetchAndRender(com.google.firebase.firestore.Source source, kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
}