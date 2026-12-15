package com.etudiantsdroitmaroc.app.ui.userprofile;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0010\u001a\u00020\u0011H\u0002J\u0010\u0010\u0012\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\b\u0010\u0015\u001a\u00020\u0011H\u0002J\b\u0010\u0016\u001a\u00020\u0011H\u0002J\u0012\u0010\u0017\u001a\u00020\u00112\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0014J\b\u0010\u001a\u001a\u00020\u0011H\u0002J\u0010\u0010\u001b\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\u0010\u0010\u001c\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\b\u0010\u001d\u001a\u00020\u0011H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u000eX\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001e"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/userprofile/UserProfileActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivityUserProfileBinding;", "forumRepository", "Lcom/etudiantsdroitmaroc/app/data/remote/ForumRepository;", "postsAdapter", "Lcom/etudiantsdroitmaroc/app/ui/forum/ForumFeedAdapter;", "repository", "Lcom/etudiantsdroitmaroc/app/data/remote/ChatRepository;", "requestPending", "", "targetName", "", "targetUid", "addFriend", "", "confirmDeletePost", "post", "Lcom/etudiantsdroitmaroc/app/data/model/Post;", "loadProfile", "loadUserPosts", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "openChat", "showEditPostDialog", "toggleLike", "updateFriendButtonState", "app_release"})
public final class UserProfileActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivityUserProfileBinding binding;
    @org.jetbrains.annotations.NotNull()
    private final com.etudiantsdroitmaroc.app.data.remote.ChatRepository repository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.etudiantsdroitmaroc.app.data.remote.ForumRepository forumRepository = null;
    private java.lang.String targetUid;
    @org.jetbrains.annotations.NotNull()
    private java.lang.String targetName = "";
    private com.etudiantsdroitmaroc.app.ui.forum.ForumFeedAdapter postsAdapter;
    private boolean requestPending = false;
    
    public UserProfileActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void loadUserPosts() {
    }
    
    private final void toggleLike(com.etudiantsdroitmaroc.app.data.model.Post post) {
    }
    
    private final void showEditPostDialog(com.etudiantsdroitmaroc.app.data.model.Post post) {
    }
    
    private final void confirmDeletePost(com.etudiantsdroitmaroc.app.data.model.Post post) {
    }
    
    private final void loadProfile() {
    }
    
    private final void updateFriendButtonState() {
    }
    
    private final void addFriend() {
    }
    
    private final void openChat() {
    }
}