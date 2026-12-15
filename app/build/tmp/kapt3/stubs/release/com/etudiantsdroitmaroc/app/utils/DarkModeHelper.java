package com.etudiantsdroitmaroc.app.utils;

/**
 * كنتحكمو فالوضع الليلي: نهار / ليل / حسب النظام (default)
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u000e\u0010\n\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\tJ\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u0004H\u0002J\u0016\u0010\u000e\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000f"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/DarkModeHelper;", "", "()V", "KEY_MODE", "", "PREFS_NAME", "applySavedMode", "", "context", "Landroid/content/Context;", "getSavedMode", "modeToConstant", "", "mode", "setMode", "app_release"})
public final class DarkModeHelper {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS_NAME = "app_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_MODE = "dark_mode_setting";
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.DarkModeHelper INSTANCE = null;
    
    private DarkModeHelper() {
        super();
    }
    
    public final void applySavedMode(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getSavedMode(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return null;
    }
    
    public final void setMode(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    java.lang.String mode) {
    }
    
    private final int modeToConstant(java.lang.String mode) {
        return 0;
    }
}