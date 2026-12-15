package com.etudiantsdroitmaroc.app.ui.common;

/**
 * أزرار عمودية عريضة (بحال صفحة "حسابي")، والعنوان الطويل كيتحرك marquee
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 \u00102\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\u0010\u0011B\u0019\u0012\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00060\u0005\u00a2\u0006\u0002\u0010\u0007J\u0018\u0010\b\u001a\u00020\u00062\u0006\u0010\t\u001a\u00020\u00032\u0006\u0010\n\u001a\u00020\u000bH\u0016J\u0018\u0010\f\u001a\u00020\u00032\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000bH\u0016R\u001a\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0012"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/common/NavButtonAdapter;", "Landroidx/recyclerview/widget/ListAdapter;", "Lcom/etudiantsdroitmaroc/app/ui/common/NavItem;", "Lcom/etudiantsdroitmaroc/app/ui/common/NavButtonAdapter$VH;", "onClick", "Lkotlin/Function1;", "", "(Lkotlin/jvm/functions/Function1;)V", "onBindViewHolder", "holder", "position", "", "onCreateViewHolder", "parent", "Landroid/view/ViewGroup;", "viewType", "Diff", "VH", "app_release"})
public final class NavButtonAdapter extends androidx.recyclerview.widget.ListAdapter<com.etudiantsdroitmaroc.app.ui.common.NavItem, com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter.VH> {
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.ui.common.NavItem, kotlin.Unit> onClick = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter.Diff Diff = null;
    
    public NavButtonAdapter(@org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.ui.common.NavItem, kotlin.Unit> onClick) {
        super(null);
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter.VH onCreateViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent, int viewType) {
        return null;
    }
    
    @java.lang.Override()
    public void onBindViewHolder(@org.jetbrains.annotations.NotNull()
    com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter.VH holder, int position) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0003J\u0018\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00022\u0006\u0010\u0007\u001a\u00020\u0002H\u0016J\u0018\u0010\b\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00022\u0006\u0010\u0007\u001a\u00020\u0002H\u0016\u00a8\u0006\t"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/common/NavButtonAdapter$Diff;", "Landroidx/recyclerview/widget/DiffUtil$ItemCallback;", "Lcom/etudiantsdroitmaroc/app/ui/common/NavItem;", "()V", "areContentsTheSame", "", "a", "b", "areItemsTheSame", "app_release"})
    public static final class Diff extends androidx.recyclerview.widget.DiffUtil.ItemCallback<com.etudiantsdroitmaroc.app.ui.common.NavItem> {
        
        private Diff() {
            super();
        }
        
        @java.lang.Override()
        public boolean areItemsTheSame(@org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.ui.common.NavItem a, @org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.ui.common.NavItem b) {
            return false;
        }
        
        @java.lang.Override()
        public boolean areContentsTheSame(@org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.ui.common.NavItem a, @org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.ui.common.NavItem b) {
            return false;
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/common/NavButtonAdapter$VH;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "b", "Lcom/etudiantsdroitmaroc/app/databinding/ItemNavButtonBinding;", "(Lcom/etudiantsdroitmaroc/app/databinding/ItemNavButtonBinding;)V", "getB", "()Lcom/etudiantsdroitmaroc/app/databinding/ItemNavButtonBinding;", "app_release"})
    public static final class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        @org.jetbrains.annotations.NotNull()
        private final com.etudiantsdroitmaroc.app.databinding.ItemNavButtonBinding b = null;
        
        public VH(@org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.databinding.ItemNavButtonBinding b) {
            super(null);
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.databinding.ItemNavButtonBinding getB() {
            return null;
        }
    }
}