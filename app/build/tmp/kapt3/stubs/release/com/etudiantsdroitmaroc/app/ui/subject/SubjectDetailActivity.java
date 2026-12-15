package com.etudiantsdroitmaroc.app.ui.subject;

/**
 * بطاقات PDF. بـ subjectId = ملفات مادة وحدة. بـ section (master/phd) = ملفات القسم كاملة مباشرة.
 *
 * اللائحة كتقرا من فهرس المكتبة المحلي: صفر قراية فـ Firestore، حتى فـ «بحوث ومقالات».
 * Firestore كيتستعمل غير كاحتياط إلا ماكانش الفهرس أبدا.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\fH\u0002J\u0010\u0010\u0015\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\fH\u0002J\u0016\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019H\u0082@\u00a2\u0006\u0002\u0010\u001aJ\b\u0010\u001b\u001a\u00020\u0013H\u0002J$\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\f0\u000b2\u0006\u0010\u001d\u001a\u00020\t2\u0006\u0010\u0018\u001a\u00020\u0019H\u0082@\u00a2\u0006\u0002\u0010\u001eJ\u0012\u0010\u001f\u001a\u00020\u00132\b\u0010 \u001a\u0004\u0018\u00010!H\u0014J\u0010\u0010\"\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\fH\u0002J\b\u0010#\u001a\u00020\u0013H\u0002J\u001c\u0010$\u001a\u00020\u00132\f\u0010%\u001a\b\u0012\u0004\u0012\u00020\f0\u000bH\u0082@\u00a2\u0006\u0002\u0010&J\u0010\u0010\'\u001a\u00020\t2\u0006\u0010(\u001a\u00020\fH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\n\u0012\u0004\u0012\u00020\f\u0018\u00010\u000bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\f0\u000bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\tX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\tX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006)"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/subject/SubjectDetailActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "adapter", "Lcom/etudiantsdroitmaroc/app/ui/common/ContentCardAdapter;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivitySubjectDetailBinding;", "downloadedIds", "", "", "lastPdfs", "", "Lcom/etudiantsdroitmaroc/app/data/model/PdfDocument;", "pdfs", "repository", "Lcom/etudiantsdroitmaroc/app/data/remote/PdfRepository;", "section", "subjectId", "doDownloadPdf", "", "pdf", "downloadPdf", "fetchAndRender", "", "source", "Lcom/google/firebase/firestore/Source;", "(Lcom/google/firebase/firestore/Source;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "load", "loadSection", "sec", "(Ljava/lang/String;Lcom/google/firebase/firestore/Source;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "openPdf", "render", "show", "list", "(Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "withSize", "p", "app_release"})
public final class SubjectDetailActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivitySubjectDetailBinding binding;
    private com.etudiantsdroitmaroc.app.data.remote.PdfRepository repository;
    private com.etudiantsdroitmaroc.app.ui.common.ContentCardAdapter adapter;
    @org.jetbrains.annotations.NotNull()
    private final java.util.Set<java.lang.String> downloadedIds = null;
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.etudiantsdroitmaroc.app.data.model.PdfDocument> pdfs;
    @org.jetbrains.annotations.Nullable()
    private java.util.List<com.etudiantsdroitmaroc.app.data.model.PdfDocument> lastPdfs;
    @org.jetbrains.annotations.Nullable()
    private java.lang.String subjectId;
    @org.jetbrains.annotations.Nullable()
    private java.lang.String section;
    
    public SubjectDetailActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void load() {
    }
    
    private final java.lang.Object show(java.util.List<com.etudiantsdroitmaroc.app.data.model.PdfDocument> list, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.lang.Object fetchAndRender(com.google.firebase.firestore.Source source, kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
    
    private final java.lang.Object loadSection(java.lang.String sec, com.google.firebase.firestore.Source source, kotlin.coroutines.Continuation<? super java.util.List<com.etudiantsdroitmaroc.app.data.model.PdfDocument>> $completion) {
        return null;
    }
    
    /**
     * الحجم كيبان فالبطاقة غير للملفات الكبار (5 ميغا وفوق) باش المستخدم يعرف شحال غيتحمل
     */
    private final java.lang.String withSize(com.etudiantsdroitmaroc.app.data.model.PdfDocument p) {
        return null;
    }
    
    private final void render() {
    }
    
    private final void downloadPdf(com.etudiantsdroitmaroc.app.data.model.PdfDocument pdf) {
    }
    
    private final void doDownloadPdf(com.etudiantsdroitmaroc.app.data.model.PdfDocument pdf) {
    }
    
    private final void openPdf(com.etudiantsdroitmaroc.app.data.model.PdfDocument pdf) {
    }
}