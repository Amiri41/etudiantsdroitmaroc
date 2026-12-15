package com.etudiantsdroitmaroc.app.ui.chat;

/**
 * رسائل بستيل واتساب: فقاعة بذيل صغير، الوقت وعلامات ✓ داخل الفقاعة، وفواصل تواريخ.
 * - ✓ رمادية = تبعتات، ✓✓ رمادية = وصلات لتطبيق المستقبل، ✓✓ زرقاء = تقراات.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000h\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\n\u0018\u00002\f\u0012\b\u0012\u00060\u0002R\u00020\u00000\u0001:\u0001/Bc\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004\u0012\u0014\b\u0002\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\b0\u0007\u0012\u0014\b\u0002\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\b0\u0007\u0012\"\b\u0002\u0010\n\u001a\u001c\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\b\u0018\u00010\u000b\u00a2\u0006\u0002\u0010\u000eJ(\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\r2\u0006\u0010\u001a\u001a\u00020\r2\u0006\u0010\u001b\u001a\u00020\u001cH\u0002J\u0010\u0010\u001d\u001a\u00020\u00132\u0006\u0010\u001e\u001a\u00020\u001fH\u0002J\b\u0010 \u001a\u00020\u0018H\u0016J\u001c\u0010!\u001a\u00020\b2\n\u0010\"\u001a\u00060\u0002R\u00020\u00002\u0006\u0010#\u001a\u00020\u0018H\u0016J\u001c\u0010$\u001a\u00060\u0002R\u00020\u00002\u0006\u0010%\u001a\u00020&2\u0006\u0010\'\u001a\u00020\u0018H\u0016J\u0018\u0010(\u001a\u00020\r2\u0006\u0010)\u001a\u00020\u001f2\u0006\u0010*\u001a\u00020\u001fH\u0002J\u000e\u0010+\u001a\u00020\b2\u0006\u0010,\u001a\u00020\rJ\u0014\u0010-\u001a\u00020\b2\f\u0010.\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004R\u000e\u0010\u000f\u001a\u00020\rX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R(\u0010\n\u001a\u001c\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\b\u0018\u00010\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0011X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u00060"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/chat/MessageAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Lcom/etudiantsdroitmaroc/app/ui/chat/MessageAdapter$VH;", "messages", "", "Lcom/etudiantsdroitmaroc/app/data/model/ChatMessage;", "onReportClick", "Lkotlin/Function1;", "", "onInfoClick", "onLongPress", "Lkotlin/Function3;", "Landroid/view/View;", "", "(Ljava/util/List;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function3;)V", "darkBackground", "dateFormat", "Ljava/text/SimpleDateFormat;", "myUid", "", "timeFormat", "bubbleBackground", "Landroid/graphics/drawable/GradientDrawable;", "color", "", "isMine", "rtl", "density", "", "dayLabel", "ts", "", "getItemCount", "onBindViewHolder", "holder", "position", "onCreateViewHolder", "parent", "Landroid/view/ViewGroup;", "viewType", "sameDay", "a", "b", "setDarkBackground", "dark", "updateData", "newMessages", "VH", "app_release"})
public final class MessageAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<com.etudiantsdroitmaroc.app.ui.chat.MessageAdapter.VH> {
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.etudiantsdroitmaroc.app.data.model.ChatMessage> messages;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.ChatMessage, kotlin.Unit> onReportClick = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.etudiantsdroitmaroc.app.data.model.ChatMessage, kotlin.Unit> onInfoClick = null;
    @org.jetbrains.annotations.Nullable()
    private final kotlin.jvm.functions.Function3<android.view.View, com.etudiantsdroitmaroc.app.data.model.ChatMessage, java.lang.Boolean, kotlin.Unit> onLongPress = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String myUid = null;
    private boolean darkBackground = false;
    @org.jetbrains.annotations.NotNull()
    private final java.text.SimpleDateFormat timeFormat = null;
    @org.jetbrains.annotations.NotNull()
    private final java.text.SimpleDateFormat dateFormat = null;
    
    public MessageAdapter(@org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.model.ChatMessage> messages, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.ChatMessage, kotlin.Unit> onReportClick, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.etudiantsdroitmaroc.app.data.model.ChatMessage, kotlin.Unit> onInfoClick, @org.jetbrains.annotations.Nullable()
    kotlin.jvm.functions.Function3<? super android.view.View, ? super com.etudiantsdroitmaroc.app.data.model.ChatMessage, ? super java.lang.Boolean, kotlin.Unit> onLongPress) {
        super();
    }
    
    /**
     * كنبدلو ألوان الفقاعات حسب الخلفية (فاتحة/داكنة) باش النص يبقى واضح
     */
    public final void setDarkBackground(boolean dark) {
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public com.etudiantsdroitmaroc.app.ui.chat.MessageAdapter.VH onCreateViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent, int viewType) {
        return null;
    }
    
    @java.lang.Override()
    public void onBindViewHolder(@org.jetbrains.annotations.NotNull()
    com.etudiantsdroitmaroc.app.ui.chat.MessageAdapter.VH holder, int position) {
    }
    
    private final android.graphics.drawable.GradientDrawable bubbleBackground(int color, boolean isMine, boolean rtl, float density) {
        return null;
    }
    
    private final boolean sameDay(long a, long b) {
        return false;
    }
    
    private final java.lang.String dayLabel(long ts) {
        return null;
    }
    
    @java.lang.Override()
    public int getItemCount() {
        return 0;
    }
    
    /**
     * كنستعملو DiffUtil بدل notifyDataSetChanged() باش ملي توصل رسالة جديدة
     * (بحال فالشات المباشر) ما نعاودوش نبنيو كل اللائحة من الصفر - غير
     * العنصر الجديد كيتزاد، وهادشي كيقلل التهنيق بزاف فالمحادثات الطويلة.
     */
    public final void updateData(@org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.model.ChatMessage> newMessages) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/chat/MessageAdapter$VH;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "binding", "Lcom/etudiantsdroitmaroc/app/databinding/ItemMessageBinding;", "(Lcom/etudiantsdroitmaroc/app/ui/chat/MessageAdapter;Lcom/etudiantsdroitmaroc/app/databinding/ItemMessageBinding;)V", "getBinding", "()Lcom/etudiantsdroitmaroc/app/databinding/ItemMessageBinding;", "app_release"})
    public final class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        @org.jetbrains.annotations.NotNull()
        private final com.etudiantsdroitmaroc.app.databinding.ItemMessageBinding binding = null;
        
        public VH(@org.jetbrains.annotations.NotNull()
        com.etudiantsdroitmaroc.app.databinding.ItemMessageBinding binding) {
            super(null);
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.databinding.ItemMessageBinding getBinding() {
            return null;
        }
    }
}