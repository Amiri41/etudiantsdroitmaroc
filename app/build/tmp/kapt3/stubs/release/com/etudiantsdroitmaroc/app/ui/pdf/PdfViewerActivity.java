package com.etudiantsdroitmaroc.app.ui.pdf;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0018\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J\u0018\u0010\u0014\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J\u0010\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0016\u001a\u00020\u0017H\u0002J\u0012\u0010\u0018\u001a\u00020\u000f2\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0014J\b\u0010\u001b\u001a\u00020\u000fH\u0014J\u0010\u0010\u001c\u001a\u00020\u000f2\u0006\u0010\u001d\u001a\u00020\u001eH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\n \t*\u0004\u0018\u00010\b0\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001f"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/pdf/PdfViewerActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivityPdfViewerBinding;", "descriptor", "Landroid/os/ParcelFileDescriptor;", "executor", "Ljava/util/concurrent/ExecutorService;", "kotlin.jvm.PlatformType", "renderDispatcher", "Lkotlinx/coroutines/ExecutorCoroutineDispatcher;", "renderer", "Landroid/graphics/pdf/PdfRenderer;", "confirmDownload", "", "pdf", "Lcom/etudiantsdroitmaroc/app/data/model/PdfDocument;", "item", "Landroid/view/MenuItem;", "doDownload", "loadRemotePdf", "url", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onDestroy", "openFile", "file", "Ljava/io/File;", "app_release"})
public final class PdfViewerActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivityPdfViewerBinding binding;
    @org.jetbrains.annotations.Nullable()
    private android.graphics.pdf.PdfRenderer renderer;
    @org.jetbrains.annotations.Nullable()
    private android.os.ParcelFileDescriptor descriptor;
    private final java.util.concurrent.ExecutorService executor = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.ExecutorCoroutineDispatcher renderDispatcher = null;
    
    public PdfViewerActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void confirmDownload(com.etudiantsdroitmaroc.app.data.model.PdfDocument pdf, android.view.MenuItem item) {
    }
    
    private final void doDownload(com.etudiantsdroitmaroc.app.data.model.PdfDocument pdf, android.view.MenuItem item) {
    }
    
    private final void openFile(java.io.File file) {
    }
    
    private final void loadRemotePdf(java.lang.String url) {
    }
    
    @java.lang.Override()
    protected void onDestroy() {
    }
}