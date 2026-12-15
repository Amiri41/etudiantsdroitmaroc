package com.etudiantsdroitmaroc.app.ui.common;

/**
 * نافذة موحدة بستيل التطبيق الجديد (هيدر متدرج + أيقونة + أزرار دائرية).
 * نفس واجهة AlertDialog.Builder (setTitle/setMessage/setPositiveButton/setNegativeButton)
 * باش نبدلو الستايل فكل التطبيق بلا ما نعاودو نكتبو المنطق.
 * الزر ديال الحذف/المسح/الحظر كيبان بالأحمر أوتوماتيك.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001:\u0001\fB\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bR\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\r"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/common/AppDialog;", "", "()V", "DANGER_WORDS", "", "", "styleWindow", "", "context", "Landroid/content/Context;", "dialog", "Landroidx/appcompat/app/AlertDialog;", "Builder", "app_release"})
public final class AppDialog {
    @org.jetbrains.annotations.NotNull()
    private static final java.util.List<java.lang.String> DANGER_WORDS = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.ui.common.AppDialog INSTANCE = null;
    
    private AppDialog() {
        super();
    }
    
    /**
     * خلفية شفافة (باش تبان الزوايا المدورة) وعرض 92% من الشاشة
     */
    public final void styleWindow(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    androidx.appcompat.app.AlertDialog dialog) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\r\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0011\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u000e\u0010\u0015\u001a\u00020\u00002\u0006\u0010\u0016\u001a\u00020\u0006J\u0010\u0010\u0017\u001a\u00020\u00002\b\b\u0001\u0010\u0018\u001a\u00020\tJ\u000e\u0010\u0019\u001a\u00020\u00002\u0006\u0010\u001a\u001a\u00020\fJ,\u0010\u001b\u001a\u00020\u00002\u0006\u0010\u001c\u001a\u00020\f2\u001c\b\u0002\u0010\u001d\u001a\u0016\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u0010\u0018\u00010\u000eJ,\u0010\u001e\u001a\u00020\u00002\u0006\u0010\u001c\u001a\u00020\f2\u001c\b\u0002\u0010\u001d\u001a\u0016\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u0010\u0018\u00010\u000eJ\u000e\u0010\u001f\u001a\u00020\u00002\u0006\u0010 \u001a\u00020\fJ\u0006\u0010!\u001a\u00020\"R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0004\n\u0002\u0010\u0007R\u0012\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e\u00a2\u0006\u0004\n\u0002\u0010\nR\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\"\u0010\r\u001a\u0016\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u0010\u0018\u00010\u000eX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\fX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\"\u0010\u0012\u001a\u0016\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u0010\u0018\u00010\u000eX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\fX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\fX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006#"}, d2 = {"Lcom/etudiantsdroitmaroc/app/ui/common/AppDialog$Builder;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "danger", "", "Ljava/lang/Boolean;", "iconRes", "", "Ljava/lang/Integer;", "message", "", "negative", "Lkotlin/Function2;", "Landroid/content/DialogInterface;", "", "negativeText", "positive", "positiveText", "title", "setDanger", "value", "setIcon", "res", "setMessage", "m", "setNegativeButton", "text", "listener", "setPositiveButton", "setTitle", "t", "show", "Landroidx/appcompat/app/AlertDialog;", "app_release"})
    public static final class Builder {
        @org.jetbrains.annotations.NotNull()
        private final android.content.Context context = null;
        @org.jetbrains.annotations.NotNull()
        private java.lang.CharSequence title = "";
        @org.jetbrains.annotations.NotNull()
        private java.lang.CharSequence message = "";
        @org.jetbrains.annotations.Nullable()
        private java.lang.Integer iconRes;
        @org.jetbrains.annotations.Nullable()
        private java.lang.Boolean danger;
        @org.jetbrains.annotations.Nullable()
        private java.lang.CharSequence positiveText;
        @org.jetbrains.annotations.Nullable()
        private java.lang.CharSequence negativeText;
        @org.jetbrains.annotations.Nullable()
        private kotlin.jvm.functions.Function2<? super android.content.DialogInterface, ? super java.lang.Integer, kotlin.Unit> positive;
        @org.jetbrains.annotations.Nullable()
        private kotlin.jvm.functions.Function2<? super android.content.DialogInterface, ? super java.lang.Integer, kotlin.Unit> negative;
        
        public Builder(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder setTitle(@org.jetbrains.annotations.NotNull()
        java.lang.CharSequence t) {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder setMessage(@org.jetbrains.annotations.NotNull()
        java.lang.CharSequence m) {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder setIcon(@androidx.annotation.DrawableRes()
        int res) {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder setDanger(boolean value) {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder setPositiveButton(@org.jetbrains.annotations.NotNull()
        java.lang.CharSequence text, @org.jetbrains.annotations.Nullable()
        kotlin.jvm.functions.Function2<? super android.content.DialogInterface, ? super java.lang.Integer, kotlin.Unit> listener) {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder setNegativeButton(@org.jetbrains.annotations.NotNull()
        java.lang.CharSequence text, @org.jetbrains.annotations.Nullable()
        kotlin.jvm.functions.Function2<? super android.content.DialogInterface, ? super java.lang.Integer, kotlin.Unit> listener) {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final androidx.appcompat.app.AlertDialog show() {
            return null;
        }
    }
}