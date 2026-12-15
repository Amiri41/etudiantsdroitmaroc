package com.etudiantsdroitmaroc.app.ui.friends;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\t\u001a\u00020\nH\u0002J\u0010\u0010\u000b\u001a\u00020\n2\u0006\u0010\f\u001a\u00020\rH\u0002J\u0012\u0010\u000e\u001a\u00020\n2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010H\u0014J\u0010\u0010\u0011\u001a\u00020\n2\u0006\u0010\f\u001a\u00020\rH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0012"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/friends/FriendRequestsActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "adapter", "Lcom/etudiantsdroitmaroc/app/ui/friends/FriendRequestAdapter;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivityFriendRequestsBinding;", "repository", "Lcom/etudiantsdroitmaroc/app/data/remote/ChatRepository;", "loadRequests", "", "onAccept", "request", "Lcom/etudiantsdroitmaroc/app/data/model/FriendRequest;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onDecline", "app_release"})
public final class FriendRequestsActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivityFriendRequestsBinding binding;
    @org.jetbrains.annotations.NotNull()
    private final com.etudiantsdroitmaroc.app.data.remote.ChatRepository repository = null;
    private com.etudiantsdroitmaroc.app.ui.friends.FriendRequestAdapter adapter;
    
    public FriendRequestsActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void loadRequests() {
    }
    
    private final void onAccept(com.etudiantsdroitmaroc.app.data.model.FriendRequest request) {
    }
    
    private final void onDecline(com.etudiantsdroitmaroc.app.data.model.FriendRequest request) {
    }
}