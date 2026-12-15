package com.etudiantsdroitmaroc.app.ui.forum;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\f\u0012\b\u0012\u00060\u0002R\u00020\u00000\u0001:\u0001\u0013B\u0013\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004\u00a2\u0006\u0002\u0010\u0006J\b\u0010\u0007\u001a\u00020\bH\u0016J\u001c\u0010\t\u001a\u00020\n2\n\u0010\u000b\u001a\u00060\u0002R\u00020\u00002\u0006\u0010\f\u001a\u00020\bH\u0016J\u001c\u0010\r\u001a\u00060\u0002R\u00020\u00002\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\bH\u0016J\u0014\u0010\u0011\u001a\u00020\n2\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0014"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/forum/PostAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Lcom/etudiantsdroitmaroc/app/ui/forum/PostAdapter$PostViewHolder;", "posts", "", "Lcom/etudiantsdroitmaroc/app/data/model/Post;", "(Ljava/util/List;)V", "getItemCount", "", "onBindViewHolder", "", "holder", "position", "onCreateViewHolder", "parent", "Landroid/view/ViewGroup;", "viewType", "updateData", "newPosts", "PostViewHolder", "app_release"})
public final class PostAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<com.etudiantsdroitmaroc.app.ui.forum.PostAdapter.PostViewHolder> {
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.etudiantsdroitmaroc.app.data.model.Post> posts;
    
    public PostAdapter(@org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.model.Post> posts) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public com.etudiantsdroitmaroc.app.ui.forum.PostAdapter.PostViewHolder onCreateViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent, int viewType) {
        return null;
    }
    
    @java.lang.Override()
    public void onBindViewHolder(@org.jetbrains.annotations.NotNull()
    com.etudiantsdroitmaroc.app.ui.forum.PostAdapter.PostViewHolder holder, int position) {
    }
    
    @java.lang.Override()
    public int getItemCount() {
        return 0;
    }
    
    public final void updateData(@org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.model.Post> newPosts) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/forum/PostAdapter$PostViewHolder;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ItemPostBinding;", "(Lcom/etudiantsdroitmaroc/app/ui/forum/PostAdapter;Lcom/etudiantsdroitmaroc/app/databinding/ItemPostBinding;)V", "getBinding", "()Lcom/etudiantsdroitmaroc/app/databinding/ItemPostBinding;", "app_release"})
    public final class PostViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        @org.jetbrains.annotations.NotNull()
        private final com.etudiantsdroitmaroc.app.databinding.ItemPostBinding binding = null;
        
        public PostViewHolder(@org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.databinding.ItemPostBinding binding) {
            super(null);
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.databinding.ItemPostBinding getBinding() {
            return null;
        }
    }
}