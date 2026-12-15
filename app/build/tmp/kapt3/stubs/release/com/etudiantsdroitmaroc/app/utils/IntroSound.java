package com.etudiantsdroitmaroc.app.utils;

/**
 * جينغل بداية التطبيق: ما كيتشغلش فوضع الصمت/الاهتزاز، وكيتوقف من "حسابي"
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010\f\u001a\u00020\r2\u0006\u0010\n\u001a\u00020\u000bJ\u0016\u0010\u000e\u001a\u00020\r2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\tJ\u0006\u0010\u0010\u001a\u00020\rR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0011"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/IntroSound;", "", "()V", "KEY_ENABLED", "", "PREFS_NAME", "player", "Landroid/media/MediaPlayer;", "isEnabled", "", "context", "Landroid/content/Context;", "play", "", "setEnabled", "enabled", "stop", "app_release"})
public final class IntroSound {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS_NAME = "app_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_ENABLED = "intro_sound_enabled";
    @org.jetbrains.annotations.Nullable()
    private static android.media.MediaPlayer player;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.IntroSound INSTANCE = null;
    
    private IntroSound() {
        super();
    }
    
    public final boolean isEnabled(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return false;
    }
    
    public final void setEnabled(@org.jetbrains.annotations.NotNull()
    android.content.Context context, boolean enabled) {
    }
    
    public final void play(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    public final void stop() {
    }
}