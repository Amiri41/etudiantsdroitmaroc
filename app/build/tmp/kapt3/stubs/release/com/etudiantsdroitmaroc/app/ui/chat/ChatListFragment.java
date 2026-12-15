package com.etudiantsdroitmaroc.app.ui.chat;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\fH\u0002J\b\u0010\u0016\u001a\u00020\u0014H\u0002J$\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001eH\u0016J\b\u0010\u001f\u001a\u00020\u0014H\u0016J\b\u0010 \u001a\u00020\u0014H\u0016J\u001a\u0010!\u001a\u00020\u00142\u0006\u0010\"\u001a\u00020\u00182\b\u0010\u001d\u001a\u0004\u0018\u00010\u001eH\u0016J\u0010\u0010#\u001a\u00020\u00142\u0006\u0010$\u001a\u00020\u0007H\u0002J\u0010\u0010%\u001a\u00020\u00142\u0006\u0010&\u001a\u00020\'H\u0002J\u0010\u0010(\u001a\u00020\u00142\u0006\u0010&\u001a\u00020\'H\u0002J\u0010\u0010)\u001a\u00020\u00142\u0006\u0010*\u001a\u00020\fH\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u00020\u00048BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\b\t\u0010\nR\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006+"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/chat/ChatListFragment;", "Landroidx/fragment/app/Fragment;", "()V", "_binding", "Lcom/etudiantsdroitmaroc/app/databinding/FragmentChatListBinding;", "allThreads", "", "Lcom/etudiantsdroitmaroc/app/data/model/ChatThread;", "binding", "getBinding", "()Lcom/etudiantsdroitmaroc/app/databinding/FragmentChatListBinding;", "myUid", "", "onlineAdapter", "Lcom/etudiantsdroitmaroc/app/ui/chat/OnlineUserAdapter;", "repository", "Lcom/etudiantsdroitmaroc/app/data/remote/ChatRepository;", "threadAdapter", "Lcom/etudiantsdroitmaroc/app/ui/chat/ThreadAdapter;", "filterThreads", "", "query", "loadData", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "savedInstanceState", "Landroid/os/Bundle;", "onDestroyView", "onResume", "onViewCreated", "view", "openThread", "thread", "openThreadWith", "user", "Lcom/etudiantsdroitmaroc/app/data/model/UserProfile;", "openUserProfile", "showLoadError", "message", "app_release"})
public final class ChatListFragment extends androidx.fragment.app.Fragment {
    @org.jetbrains.annotations.Nullable()
    private com.etudiantsdroitmaroc.app.databinding.FragmentChatListBinding _binding;
    @org.jetbrains.annotations.NotNull()
    private final com.etudiantsdroitmaroc.app.data.remote.ChatRepository repository = null;
    private com.etudiantsdroitmaroc.app.ui.chat.ThreadAdapter threadAdapter;
    private com.etudiantsdroitmaroc.app.ui.chat.OnlineUserAdapter onlineAdapter;
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.etudiantsdroitmaroc.app.data.model.ChatThread> allThreads;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String myUid = null;
    
    public ChatListFragment() {
        super();
    }
    
    private final com.etudiantsdroitmaroc.app.databinding.FragmentChatListBinding getBinding() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public android.view.View onCreateView(@org.jetbrains.annotations.NotNull()
    android.view.LayoutInflater inflater, @org.jetbrains.annotations.Nullable()
    android.view.ViewGroup container, @org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
        return null;
    }
    
    @java.lang.Override()
    public void onViewCreated(@org.jetbrains.annotations.NotNull()
    android.view.View view, @org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void filterThreads(java.lang.String query) {
    }
    
    private final void loadData() {
    }
    
    private final void showLoadError(java.lang.String message) {
    }
    
    private final void openUserProfile(com.etudiantsdroitmaroc.app.data.model.UserProfile user) {
    }
    
    private final void openThreadWith(com.etudiantsdroitmaroc.app.data.model.UserProfile user) {
    }
    
    private final void openThread(com.etudiantsdroitmaroc.app.data.model.ChatThread thread) {
    }
    
    @java.lang.Override()
    public void onResume() {
    }
    
    @java.lang.Override()
    public void onDestroyView() {
    }
}