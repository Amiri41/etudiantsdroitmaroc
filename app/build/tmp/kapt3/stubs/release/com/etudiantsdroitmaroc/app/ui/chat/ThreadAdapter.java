package com.etudiantsdroitmaroc.app.ui.chat;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u00002\f\u0012\b\u0012\u00060\u0002R\u00020\u00000\u0001:\u0002\u001f B\'\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\b0\u0007\u00a2\u0006\u0002\u0010\tJ\u001c\u0010\u000f\u001a\u00020\b2\n\u0010\u0010\u001a\u00060\u0002R\u00020\u00002\u0006\u0010\u0011\u001a\u00020\u000eH\u0002J\u0010\u0010\u0012\u001a\u00020\u000b2\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\b\u0010\u0015\u001a\u00020\u0016H\u0016J\u001c\u0010\u0017\u001a\u00020\b2\n\u0010\u0010\u001a\u00060\u0002R\u00020\u00002\u0006\u0010\u0018\u001a\u00020\u0016H\u0016J\u001c\u0010\u0019\u001a\u00060\u0002R\u00020\u00002\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u0016H\u0016J\u0014\u0010\u001d\u001a\u00020\b2\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u000e0\rX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006!"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/chat/ThreadAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Lcom/etudiantsdroitmaroc/app/ui/chat/ThreadAdapter$VH;", "threads", "", "Lcom/etudiantsdroitmaroc/app/data/model/ChatThread;", "onClick", "Lkotlin/Function1;", "", "(Ljava/util/List;Lkotlin/jvm/functions/Function1;)V", "myUid", "", "userCache", "Ljava/util/HashMap;", "Lcom/etudiantsdroitmaroc/app/ui/chat/ThreadAdapter$UserCache;", "applyUserInfo", "holder", "info", "formatRelativeTime", "timestamp", "", "getItemCount", "", "onBindViewHolder", "position", "onCreateViewHolder", "parent", "Landroid/view/ViewGroup;", "viewType", "updateData", "newThreads", "UserCache", "VH", "app_release"})
public final class ThreadAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<com.etudiantsdroitmaroc.app.ui.chat.ThreadAdapter.VH> {
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.etudiantsdroitmaroc.app.data.model.ChatThread> threads;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.ChatThread, kotlin.Unit> onClick = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String myUid = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.HashMap<java.lang.String, com.etudiantsdroitmaroc.app.ui.chat.ThreadAdapter.UserCache> userCache = null;
    
    public ThreadAdapter(@org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.model.ChatThread> threads, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.ChatThread, kotlin.Unit> onClick) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public com.etudiantsdroitmaroc.app.ui.chat.ThreadAdapter.VH onCreateViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent, int viewType) {
        return null;
    }
    
    @java.lang.Override()
    public void onBindViewHolder(@org.jetbrains.annotations.NotNull()
    com.etudiantsdroitmaroc.app.ui.chat.ThreadAdapter.VH holder, int position) {
    }
    
    private final void applyUserInfo(com.etudiantsdroitmaroc.app.ui.chat.ThreadAdapter.VH holder, com.etudiantsdroitmaroc.app.ui.chat.ThreadAdapter.UserCache info) {
    }
    
    private final java.lang.String formatRelativeTime(long timestamp) {
        return null;
    }
    
    @java.lang.Override()
    public int getItemCount() {
        return 0;
    }
    
    public final void updateData(@org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.model.ChatThread> newThreads) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\n\n\u0002\u0010\b\n\u0002\b\u0002\b\u0082\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\t\u0010\n\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u000b\u001a\u00020\u0005H\u00c6\u0003J\u001d\u0010\f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005H\u00c6\u0001J\u0013\u0010\r\u001a\u00020\u00052\b\u0010\u000e\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u000f\u001a\u00020\u0010H\u00d6\u0001J\t\u0010\u0011\u001a\u00020\u0003H\u00d6\u0001R\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0004\u0010\u0007R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\t\u00a8\u0006\u0012"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/chat/ThreadAdapter$UserCache;", "", "photoUrl", "", "isOnline", "", "(Ljava/lang/String;Z)V", "()Z", "getPhotoUrl", "()Ljava/lang/String;", "component1", "component2", "copy", "equals", "other", "hashCode", "", "toString", "app_release"})
    static final class UserCache {
        @org.jetbrains.annotations.NotNull()
        private final java.lang.String photoUrl = null;
        private final boolean isOnline = false;
        
        public UserCache(@org.jetbrains.annotations.NotNull()
        java.lang.String photoUrl, boolean isOnline) {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String getPhotoUrl() {
            return null;
        }
        
        public final boolean isOnline() {
            return false;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String component1() {
            return null;
        }
        
        public final boolean component2() {
            return false;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.ui.chat.ThreadAdapter.UserCache copy(@org.jetbrains.annotations.NotNull()
        java.lang.String photoUrl, boolean isOnline) {
            return null;
        }
        
        @java.lang.Override()
        public boolean equals(@org.jetbrains.annotations.Nullable()
        java.lang.Object other) {
            return false;
        }
        
        @java.lang.Override()
        public int hashCode() {
            return 0;
        }
        
        @java.lang.Override()
        @org.jetbrains.annotations.NotNull()
        public java.lang.String toString() {
            return null;
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/chat/ThreadAdapter$VH;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ItemChatThreadBinding;", "(Lcom/etudiantsdroitmaroc/app/ui/chat/ThreadAdapter;Lcom/etudiantsdroitmaroc/app/databinding/ItemChatThreadBinding;)V", "getBinding", "()Lcom/etudiantsdroitmaroc/app/databinding/ItemChatThreadBinding;", "app_release"})
    public final class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        @org.jetbrains.annotations.NotNull()
        private final com.etudiantsdroitmaroc.app.databinding.ItemChatThreadBinding binding = null;
        
        public VH(@org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.databinding.ItemChatThreadBinding binding) {
            super(null);
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.databinding.ItemChatThreadBinding getBinding() {
            return null;
        }
    }
}