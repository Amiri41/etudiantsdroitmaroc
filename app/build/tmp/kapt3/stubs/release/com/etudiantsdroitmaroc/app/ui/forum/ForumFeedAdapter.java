package com.etudiantsdroitmaroc.app.ui.forum;

/**
 * كيدمج المنشورات مع إعلان Native Advanced كل 5 منشورات، بحال فيسبوك/إنستغرام.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000x\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010#\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001:\u0002;<B\u009b\u0001\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006\u0012\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\n0\t\u0012\u0012\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\n0\t\u0012\u0012\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\n0\t\u0012\u0012\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\n0\t\u0012\u0012\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\n0\t\u0012\u001a\b\u0002\u0010\u000f\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\n0\u0010\u00a2\u0006\u0002\u0010\u0012J\u0018\u0010\u001d\u001a\u00020\n2\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020!H\u0002J\u001c\u0010\"\u001a\u00020\n2\n\u0010#\u001a\u00060$R\u00020\u00002\u0006\u0010%\u001a\u00020\u0014H\u0002J\u0018\u0010&\u001a\u00020\n2\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010\'\u001a\u00020\u0011H\u0002J\u0018\u0010(\u001a\u00020\n2\u0006\u0010)\u001a\u00020\u00072\u0006\u0010\u001e\u001a\u00020\u001fH\u0002J\b\u0010*\u001a\u00020\u0014H\u0016J\u0010\u0010+\u001a\u00020\u00142\u0006\u0010%\u001a\u00020\u0014H\u0016J\u0018\u0010,\u001a\u00020\n2\u0006\u0010#\u001a\u00020\u00022\u0006\u0010%\u001a\u00020\u0014H\u0016J\u0018\u0010-\u001a\u00020\u00022\u0006\u0010.\u001a\u00020/2\u0006\u00100\u001a\u00020\u0014H\u0016J\u001c\u00101\u001a\u00020\n2\u0006\u00102\u001a\u00020\u001b2\n\u0010#\u001a\u00060$R\u00020\u0000H\u0002J\u0010\u00103\u001a\u00020\u00142\u0006\u0010%\u001a\u00020\u0014H\u0002J\u0010\u00104\u001a\u00020\n2\u0006\u0010)\u001a\u00020\u0007H\u0002J$\u00105\u001a\u00020\n2\u0006\u00106\u001a\u0002072\u0012\u00108\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\n0\tH\u0002J\u0014\u00109\u001a\u00020\n2\f\u0010:\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0014X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0019\u001a\u000e\u0012\u0004\u0012\u00020\u0014\u0012\u0004\u0012\u00020\u001b0\u001aX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R \u0010\u000f\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\n0\u0010X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00110\u001aX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006="}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/forum/ForumFeedAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "context", "Landroid/content/Context;", "posts", "", "Lcom/etudiantsdroitmaroc/app/data/model/Post;", "onLikeClick", "Lkotlin/Function1;", "", "onEditClick", "onDeleteClick", "onReportClick", "onBlockClick", "onReact", "Lkotlin/Function2;", "", "(Landroid/content/Context;Ljava/util/List;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function2;)V", "blue", "", "grey", "likeChecked", "", "likedIds", "loadedAds", "", "Lcom/google/android/gms/ads/nativead/NativeAd;", "reactions", "applyLikeState", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ItemPostBinding;", "liked", "", "bindAd", "holder", "Lcom/etudiantsdroitmaroc/app/ui/forum/ForumFeedAdapter$AdVH;", "position", "bindContentAndTags", "content", "checkLiked", "post", "getItemCount", "getItemViewType", "onBindViewHolder", "onCreateViewHolder", "parent", "Landroid/view/ViewGroup;", "viewType", "populateNativeAdView", "nativeAd", "postIndexFor", "sharePost", "showReactionPicker", "anchor", "Landroid/view/View;", "onPick", "updateData", "newPosts", "AdVH", "PostVH", "app_release"})
public final class ForumFeedAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<androidx.recyclerview.widget.RecyclerView.ViewHolder> {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.etudiantsdroitmaroc.app.data.model.Post> posts;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.Post, kotlin.Unit> onLikeClick = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.Post, kotlin.Unit> onEditClick = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.Post, kotlin.Unit> onDeleteClick = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.Post, kotlin.Unit> onReportClick = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.Post, kotlin.Unit> onBlockClick = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function2<com.etudiantsdroitmaroc.app.data.model.Post, java.lang.String, kotlin.Unit> onReact = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.Map<java.lang.Integer, com.google.android.gms.ads.nativead.NativeAd> loadedAds = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.Set<java.lang.String> likedIds = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.Map<java.lang.String, java.lang.String> reactions = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.Set<java.lang.String> likeChecked = null;
    private final int blue = 0;
    private final int grey = 0;
    
    public ForumFeedAdapter(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.model.Post> posts, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.Post, kotlin.Unit> onLikeClick, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.Post, kotlin.Unit> onEditClick, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.Post, kotlin.Unit> onDeleteClick, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.Post, kotlin.Unit> onReportClick, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.Post, kotlin.Unit> onBlockClick, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function2<? super com.etudiantsdroitmaroc.app.data.model.Post, ? super java.lang.String, kotlin.Unit> onReact) {
        super();
    }
    
    private final void applyLikeState(com.etudiantsdroitmaroc.app.databinding.ItemPostBinding binding, boolean liked) {
    }
    
    /**
     * كنعرفو واش المستخدم دار إعجاب (قراءة وحدة لكل منشور) باش يتلون الزر بحال فيسبوك
     */
    private final void checkLiked(com.etudiantsdroitmaroc.app.data.model.Post post, com.etudiantsdroitmaroc.app.databinding.ItemPostBinding binding) {
    }
    
    @java.lang.Override()
    public int getItemViewType(int position) {
        return 0;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public androidx.recyclerview.widget.RecyclerView.ViewHolder onCreateViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent, int viewType) {
        return null;
    }
    
    @java.lang.Override()
    public void onBindViewHolder(@org.jetbrains.annotations.NotNull()
    androidx.recyclerview.widget.RecyclerView.ViewHolder holder, int position) {
    }
    
    private final void showReactionPicker(android.view.View anchor, kotlin.jvm.functions.Function1<? super java.lang.String, kotlin.Unit> onPick) {
    }
    
    /**
     * مشاركة خارج التطبيق: مقتطف قصير من النص + رابط التطبيق على Play (بلا اسم الكاتب)
     */
    private final void sharePost(com.etudiantsdroitmaroc.app.data.model.Post post) {
    }
    
    /**
     * النص بلا الهاشتاغات + شريحة (chip) لكل هاشتاغ (حتى 2)
     */
    private final void bindContentAndTags(com.etudiantsdroitmaroc.app.databinding.ItemPostBinding binding, java.lang.String content) {
    }
    
    /**
     * كيرجع الـ index الحقيقي فـ لائحة المنشورات، محسوب بلا الأسطر ديال الإعلانات
     */
    private final int postIndexFor(int position) {
        return 0;
    }
    
    private final void bindAd(com.etudiantsdroitmaroc.app.ui.forum.ForumFeedAdapter.AdVH holder, int position) {
    }
    
    private final void populateNativeAdView(com.google.android.gms.ads.nativead.NativeAd nativeAd, com.etudiantsdroitmaroc.app.ui.forum.ForumFeedAdapter.AdVH holder) {
    }
    
    @java.lang.Override()
    public int getItemCount() {
        return 0;
    }
    
    public final void updateData(@org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.model.Post> newPosts) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/forum/ForumFeedAdapter$AdVH;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ItemNativeAdBinding;", "(Lcom/etudiantsdroitmaroc/app/ui/forum/ForumFeedAdapter;Lcom/etudiantsdroitmaroc/app/databinding/ItemNativeAdBinding;)V", "getBinding", "()Lcom/etudiantsdroitmaroc/app/databinding/ItemNativeAdBinding;", "app_release"})
    public final class AdVH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        @org.jetbrains.annotations.NotNull()
        private final com.etudiantsdroitmaroc.app.databinding.ItemNativeAdBinding binding = null;
        
        public AdVH(@org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.databinding.ItemNativeAdBinding binding) {
            super(null);
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.databinding.ItemNativeAdBinding getBinding() {
            return null;
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/forum/ForumFeedAdapter$PostVH;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ItemPostBinding;", "(Lcom/etudiantsdroitmaroc/app/ui/forum/ForumFeedAdapter;Lcom/etudiantsdroitmaroc/app/databinding/ItemPostBinding;)V", "getBinding", "()Lcom/etudiantsdroitmaroc/app/databinding/ItemPostBinding;", "app_release"})
    public final class PostVH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        @org.jetbrains.annotations.NotNull()
        private final com.etudiantsdroitmaroc.app.databinding.ItemPostBinding binding = null;
        
        public PostVH(@org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.databinding.ItemPostBinding binding) {
            super(null);
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.databinding.ItemPostBinding getBinding() {
            return null;
        }
    }
}