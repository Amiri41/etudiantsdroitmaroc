package com.etudiantsdroitmaroc.app.ui.forum;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\f\u0012\b\u0012\u00060\u0002R\u00020\u00000\u0001:\u0001\u0018BO\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\b0\u0007\u0012\u0012\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\n0\u0007\u0012\u0012\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\n0\u0007\u00a2\u0006\u0002\u0010\fJ\b\u0010\r\u001a\u00020\u000eH\u0016J\u001c\u0010\u000f\u001a\u00020\n2\n\u0010\u0010\u001a\u00060\u0002R\u00020\u00002\u0006\u0010\u0011\u001a\u00020\u000eH\u0016J\u001c\u0010\u0012\u001a\u00060\u0002R\u00020\u00002\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u000eH\u0016J\u0014\u0010\u0016\u001a\u00020\n2\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\n0\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\n0\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0019"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/forum/GroupAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Lcom/etudiantsdroitmaroc/app/ui/forum/GroupAdapter$VH;", "groups", "", "Lcom/etudiantsdroitmaroc/app/data/model/ForumGroup;", "isMember", "Lkotlin/Function1;", "", "onOpen", "", "onJoin", "(Ljava/util/List;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;)V", "getItemCount", "", "onBindViewHolder", "holder", "position", "onCreateViewHolder", "parent", "Landroid/view/ViewGroup;", "viewType", "updateData", "newGroups", "VH", "app_release"})
public final class GroupAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<com.etudiantsdroitmaroc.app.ui.forum.GroupAdapter.VH> {
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.etudiantsdroitmaroc.app.data.model.ForumGroup> groups;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.ForumGroup, java.lang.Boolean> isMember = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.ForumGroup, kotlin.Unit> onOpen = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.ForumGroup, kotlin.Unit> onJoin = null;
    
    public GroupAdapter(@org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.model.ForumGroup> groups, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.ForumGroup, java.lang.Boolean> isMember, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.ForumGroup, kotlin.Unit> onOpen, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.ForumGroup, kotlin.Unit> onJoin) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public com.etudiantsdroitmaroc.app.ui.forum.GroupAdapter.VH onCreateViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent, int viewType) {
        return null;
    }
    
    @java.lang.Override()
    public void onBindViewHolder(@org.jetbrains.annotations.NotNull()
    com.etudiantsdroitmaroc.app.ui.forum.GroupAdapter.VH holder, int position) {
    }
    
    @java.lang.Override()
    public int getItemCount() {
        return 0;
    }
    
    public final void updateData(@org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.model.ForumGroup> newGroups) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/forum/GroupAdapter$VH;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ItemGroupCardBinding;", "(Lcom/etudiantsdroitmaroc/app/ui/forum/GroupAdapter;Lcom/etudiantsdroitmaroc/app/databinding/ItemGroupCardBinding;)V", "getBinding", "()Lcom/etudiantsdroitmaroc/app/databinding/ItemGroupCardBinding;", "app_release"})
    public final class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        @org.jetbrains.annotations.NotNull()
        private final com.etudiantsdroitmaroc.app.databinding.ItemGroupCardBinding binding = null;
        
        public VH(@org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.databinding.ItemGroupCardBinding binding) {
            super(null);
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.databinding.ItemGroupCardBinding getBinding() {
            return null;
        }
    }
}