package com.etudiantsdroitmaroc.app.utils;

/**
 * تسجيل بسيط (Firebase Analytics) باش نعرفو علاش الإعلانات ما كيبانوش:
 * ad_ok / ad_fail (نوع الإعلان + كود الخطأ) و consent_state. ما كيتسجل حتى معطى شخصي.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J2\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b2\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\b\u00a8\u0006\r"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/AdDiag;", "", "()V", "log", "", "context", "Landroid/content/Context;", "name", "", "kind", "code", "", "extra", "app_release"})
public final class AdDiag {
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.AdDiag INSTANCE = null;
    
    private AdDiag() {
        super();
    }
    
    public final void log(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    java.lang.String name, @org.jetbrains.annotations.NotNull()
    java.lang.String kind, int code, @org.jetbrains.annotations.NotNull()
    java.lang.String extra) {
    }
}