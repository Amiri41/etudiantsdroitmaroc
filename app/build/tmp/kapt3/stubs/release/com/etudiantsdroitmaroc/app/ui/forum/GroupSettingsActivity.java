package com.etudiantsdroitmaroc.app.ui.forum;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0010\u001a\u00020\u0011H\u0002J\u0010\u0010\u0012\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\b\u0010\u0015\u001a\u00020\u0011H\u0002J\b\u0010\u0016\u001a\u00020\u0011H\u0002J\u0012\u0010\u0017\u001a\u00020\u00112\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0014J\b\u0010\u001a\u001a\u00020\u0011H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082.\u00a2\u0006\u0002\n\u0000R\u001c\u0010\t\u001a\u0010\u0012\f\u0012\n \u000b*\u0004\u0018\u00010\u00060\u00060\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001b"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/forum/GroupSettingsActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ActivityGroupSettingsBinding;", "groupId", "", "memberAdapter", "Lcom/etudiantsdroitmaroc/app/ui/forum/GroupMemberAdapter;", "pickIconLauncher", "Landroidx/activity/result/ActivityResultLauncher;", "kotlin.jvm.PlatformType", "pickedIconUri", "Landroid/net/Uri;", "repository", "Lcom/etudiantsdroitmaroc/app/data/remote/GroupRepository;", "confirmDeleteGroup", "", "confirmRemoveMember", "member", "Lcom/etudiantsdroitmaroc/app/data/model/UserProfile;", "loadGroupInfo", "loadMembers", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "saveGroupInfo", "app_release"})
public final class GroupSettingsActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.etudiantsdroitmaroc.app.databinding.ActivityGroupSettingsBinding binding;
    @org.jetbrains.annotations.NotNull()
    private final com.etudiantsdroitmaroc.app.data.remote.GroupRepository repository = null;
    private java.lang.String groupId;
    private com.etudiantsdroitmaroc.app.ui.forum.GroupMemberAdapter memberAdapter;
    @org.jetbrains.annotations.Nullable()
    private android.net.Uri pickedIconUri;
    @org.jetbrains.annotations.NotNull()
    private final androidx.activity.result.ActivityResultLauncher<java.lang.String> pickIconLauncher = null;
    
    public GroupSettingsActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void loadGroupInfo() {
    }
    
    private final void loadMembers() {
    }
    
    private final void saveGroupInfo() {
    }
    
    private final void confirmRemoveMember(com.etudiantsdroitmaroc.app.data.model.UserProfile member) {
    }
    
    private final void confirmDeleteGroup() {
    }
}