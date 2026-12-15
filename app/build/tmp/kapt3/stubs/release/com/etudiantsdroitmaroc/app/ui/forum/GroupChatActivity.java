package com.etudiantsdroitmaroc.app.ui.forum;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J\b\u0010\u0014\u001a\u00020\u0011H\u0002J\u0012\u0010\u0015\u001a\u00020\u00112\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0014J\u0010\u0010\u0018\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J\u0010\u0010\u0019\u001a\u00020\u00112\u0006\u0010\u001a\u001a\u00020\u001bH\u0002J\b\u0010\u001c\u001a\u00020\u0011H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001c\u0010\u000b\u001a\u0010\u0012\f\u0012\n \r*\u0004\u0018\u00010\b0\b0\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001d"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/forum/GroupChatActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "adapter", "Lcom/etudiantsdroitmaroc/app/ui/forum/GroupMessageAdapter;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivityGroupChatBinding;", "groupId", "", "isAdmin", "", "pickImageLauncher", "Landroidx/activity/result/ActivityResultLauncher;", "kotlin.jvm.PlatformType", "repository", "Lcom/etudiantsdroitmaroc/app/data/remote/GroupRepository;", "confirmDelete", "", "message", "Lcom/etudiantsdroitmaroc/app/data/model/GroupMessage;", "loadMessages", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "openSenderProfile", "sendImage", "uri", "Landroid/net/Uri;", "sendText", "app_release"})
public final class GroupChatActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivityGroupChatBinding binding;
    @org.jetbrains.annotations.NotNull()
    private final com.etudiantsdroitmaroc.app.data.remote.GroupRepository repository = null;
    private com.etudiantsdroitmaroc.app.ui.forum.GroupMessageAdapter adapter;
    private java.lang.String groupId;
    private boolean isAdmin = false;
    @org.jetbrains.annotations.NotNull()
    private final androidx.activity.result.ActivityResultLauncher<java.lang.String> pickImageLauncher = null;
    
    public GroupChatActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void loadMessages() {
    }
    
    private final void sendText() {
    }
    
    private final void sendImage(android.net.Uri uri) {
    }
    
    private final void openSenderProfile(com.etudiantsdroitmaroc.app.data.model.GroupMessage message) {
    }
    
    private final void confirmDelete(com.etudiantsdroitmaroc.app.data.model.GroupMessage message) {
    }
}