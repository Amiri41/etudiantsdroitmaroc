package com.etudiantsdroitmaroc.app.ui.pdf;

/**
 * كيعرض صفحات PDF بـ android.graphics.pdf.PdfRenderer (بلا مكتبات native)
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001:\u0001\u001dB%\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n\u00a2\u0006\u0002\u0010\u000bJ\b\u0010\u0011\u001a\u00020\nH\u0016J\u0018\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00022\u0006\u0010\u0015\u001a\u00020\nH\u0016J\u0018\u0010\u0016\u001a\u00020\u00022\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\nH\u0016J\u0010\u0010\u001a\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0002H\u0016J\u0012\u0010\u001b\u001a\u0004\u0018\u00010\u000e2\u0006\u0010\u001c\u001a\u00020\nH\u0002R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u000e0\rX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001e"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/pdf/PdfPagesAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Lcom/etudiantsdroitmaroc/app/ui/pdf/PdfPagesAdapter$VH;", "renderer", "Landroid/graphics/pdf/PdfRenderer;", "scope", "Lkotlinx/coroutines/CoroutineScope;", "renderDispatcher", "Lkotlinx/coroutines/CoroutineDispatcher;", "pageWidthPx", "", "(Landroid/graphics/pdf/PdfRenderer;Lkotlinx/coroutines/CoroutineScope;Lkotlinx/coroutines/CoroutineDispatcher;I)V", "cache", "Landroid/util/LruCache;", "Landroid/graphics/Bitmap;", "firstRatio", "", "getItemCount", "onBindViewHolder", "", "holder", "position", "onCreateViewHolder", "parent", "Landroid/view/ViewGroup;", "viewType", "onViewRecycled", "renderPage", "index", "VH", "app_release"})
public final class PdfPagesAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<com.etudiantsdroitmaroc.app.ui.pdf.PdfPagesAdapter.VH> {
    @org.jetbrains.annotations.NotNull()
    private final android.graphics.pdf.PdfRenderer renderer = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope scope = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineDispatcher renderDispatcher = null;
    private final int pageWidthPx = 0;
    @org.jetbrains.annotations.NotNull()
    private final android.util.LruCache<java.lang.Integer, android.graphics.Bitmap> cache = null;
    private final float firstRatio = 0.0F;
    
    public PdfPagesAdapter(@org.jetbrains.annotations.NotNull()
    android.graphics.pdf.PdfRenderer renderer, @org.jetbrains.annotations.NotNull()
    kotlinx.coroutines.CoroutineScope scope, @org.jetbrains.annotations.NotNull()
    kotlinx.coroutines.CoroutineDispatcher renderDispatcher, int pageWidthPx) {
        super();
    }
    
    @java.lang.Override()
    public int getItemCount() {
        return 0;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public com.etudiantsdroitmaroc.app.ui.pdf.PdfPagesAdapter.VH onCreateViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent, int viewType) {
        return null;
    }
    
    @java.lang.Override()
    public void onBindViewHolder(@org.jetbrains.annotations.NotNull()
    com.etudiantsdroitmaroc.app.ui.pdf.PdfPagesAdapter.VH holder, int position) {
    }
    
    @java.lang.Override()
    public void onViewRecycled(@org.jetbrains.annotations.NotNull()
    com.etudiantsdroitmaroc.app.ui.pdf.PdfPagesAdapter.VH holder) {
    }
    
    private final android.graphics.Bitmap renderPage(int index) {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006R\u001c\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\t\u0010\n\"\u0004\b\u000b\u0010\f\u00a8\u0006\r"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/pdf/PdfPagesAdapter$VH;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "image", "Landroid/widget/ImageView;", "(Landroid/widget/ImageView;)V", "getImage", "()Landroid/widget/ImageView;", "job", "Lkotlinx/coroutines/Job;", "getJob", "()Lkotlinx/coroutines/Job;", "setJob", "(Lkotlinx/coroutines/Job;)V", "app_release"})
    public static final class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        @org.jetbrains.annotations.NotNull()
        private final android.widget.ImageView image = null;
        @org.jetbrains.annotations.Nullable()
        private kotlinx.coroutines.Job job;
        
        public VH(@org.jetbrains.annotations.NotNull()
        android.widget.ImageView image) {
            super(null);
        }
        
        @org.jetbrains.annotations.NotNull()
        public final android.widget.ImageView getImage() {
            return null;
        }
        
        @org.jetbrains.annotations.Nullable()
        public final kotlinx.coroutines.Job getJob() {
            return null;
        }
        
        public final void setJob(@org.jetbrains.annotations.Nullable()
        kotlinx.coroutines.Job p0) {
        }
    }
}