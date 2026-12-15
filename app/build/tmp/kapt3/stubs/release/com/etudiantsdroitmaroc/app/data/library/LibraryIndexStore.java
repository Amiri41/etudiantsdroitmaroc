package com.etudiantsdroitmaroc.app.data.library;

/**
 * مخزن فهرس المكتبة:
 * - كيتقرا من ملف محلي (filesDir/library/index.json)، وإلا من داخل التطبيق (assets).
 * - كيتحدث فـ الخلفية غير إلا تبدلت النسخة عند السيرفر ولا دازت 24 ساعة.
 * - التنقل فالدروس والملفات كيتقرا من هنا: صفر قراية فـ Firestore.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0018H\u0086@\u00a2\u0006\u0002\u0010\u0019J\u0012\u0010\u001a\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u001b\u001a\u00020\u0004H\u0002J\b\u0010\u001c\u001a\u00020\fH\u0002J\u0018\u0010\u001d\u001a\u0004\u0018\u00010\u00102\u0006\u0010\u0017\u001a\u00020\u0018H\u0086@\u00a2\u0006\u0002\u0010\u0019J\u0018\u0010\u001e\u001a\u0004\u0018\u00010\u00102\u0006\u0010\u0017\u001a\u00020\u0018H\u0086@\u00a2\u0006\u0002\u0010\u0019J\u0010\u0010\u001f\u001a\u00020 2\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J\u000e\u0010!\u001a\u00020\f2\u0006\u0010\u0017\u001a\u00020\u0018J\u0010\u0010\"\u001a\u00020#2\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J\u0012\u0010$\u001a\u0004\u0018\u00010\u00102\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J\u0012\u0010%\u001a\u0004\u0018\u00010\u00102\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J \u0010&\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\b\b\u0002\u0010\'\u001a\u00020(H\u0086@\u00a2\u0006\u0002\u0010)J\u000e\u0010*\u001a\u00020\f2\u0006\u0010\u0017\u001a\u00020\u0018J\u0018\u0010+\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010,\u001a\u00020\u0004H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\fX\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006-"}, d2 = {"Lcom/etudiantsdroitmaroc/app/data/library/LibraryIndexStore;", "", "()V", "ASSET_NAME", "", "BASE_URL", "DIR_NAME", "INDEX_URL", "KEY_LAST_CHECK", "KEY_VERSION", "PREFS", "RETRY_MS", "", "TTL_MS", "VERSION_URL", "cached", "Lcom/etudiantsdroitmaroc/app/data/library/LibraryIndex;", "http", "Lokhttp3/OkHttpClient;", "mutex", "Lkotlinx/coroutines/sync/Mutex;", "clear", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "fetchText", "url", "fetchVersion", "get", "getOrFetch", "indexFile", "Ljava/io/File;", "lastCheck", "prefs", "Landroid/content/SharedPreferences;", "readAsset", "readLocal", "refresh", "force", "", "(Landroid/content/Context;ZLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "savedVersion", "writeLocal", "text", "app_release"})
public final class LibraryIndexStore {
    
    /**
     * الفهرس كيتنشر مع الموقع (GitHub Pages) - ملف ثابت، بلا Firestore
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String BASE_URL = "https://amiri41.github.io/etudiantsdroitmaroc/library";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String INDEX_URL = "https://amiri41.github.io/etudiantsdroitmaroc/library/index.json";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String VERSION_URL = "https://amiri41.github.io/etudiantsdroitmaroc/library/version.json";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS = "library_index";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_VERSION = "version";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_LAST_CHECK = "last_check";
    
    /**
     * مدة صلاحية النسخة المحلية: 24 ساعة
     */
    private static final long TTL_MS = 86400000L;
    
    /**
     * إلا فشل الاتصال: كنعاودو نحاولو من بعد ساعة
     */
    private static final long RETRY_MS = 3600000L;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String ASSET_NAME = "library_index.json";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String DIR_NAME = "library";
    @kotlin.jvm.Volatile()
    @org.jetbrains.annotations.Nullable()
    private static volatile com.etudiantsdroitmaroc.app.data.library.LibraryIndex cached;
    @org.jetbrains.annotations.NotNull()
    private static final kotlinx.coroutines.sync.Mutex mutex = null;
    @org.jetbrains.annotations.NotNull()
    private static final okhttp3.OkHttpClient http = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.data.library.LibraryIndexStore INSTANCE = null;
    
    private LibraryIndexStore() {
        super();
    }
    
    /**
     * كيرجع الفهرس المحلي، وإلا كيحاول ينزلو دابا (أول مرة)
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getOrFetch(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.etudiantsdroitmaroc.app.data.library.LibraryIndex> $completion) {
        return null;
    }
    
    /**
     * الفهرس من الذاكرة، وإلا من الملف، وإلا من داخل التطبيق
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object get(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.etudiantsdroitmaroc.app.data.library.LibraryIndex> $completion) {
        return null;
    }
    
    /**
     * تحديث النسخة المحلية فـ الخلفية. ما كيتسناش المستخدم:
     * كيتصل بملف النسخة الصغير، وإلا تبدلت النسخة كينزل الفهرس كامل.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object refresh(@org.jetbrains.annotations.NotNull()
    android.content.Context context, boolean force, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * مسح النسخة المحلية (استعملو الأدمين ولا التشخيص)
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object clear(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.io.File indexFile(android.content.Context context) {
        return null;
    }
    
    private final com.etudiantsdroitmaroc.app.data.library.LibraryIndex readLocal(android.content.Context context) {
        return null;
    }
    
    private final com.etudiantsdroitmaroc.app.data.library.LibraryIndex readAsset(android.content.Context context) {
        return null;
    }
    
    private final void writeLocal(android.content.Context context, java.lang.String text) {
    }
    
    private final long fetchVersion() {
        return 0L;
    }
    
    private final java.lang.String fetchText(java.lang.String url) {
        return null;
    }
    
    /**
     * آخر مرة تأكدنا من النسخة (للتشخيص)
     */
    public final long lastCheck(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return 0L;
    }
    
    public final long savedVersion(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return 0L;
    }
    
    @kotlin.Suppress(names = {"unused"})
    private final android.content.SharedPreferences prefs(android.content.Context context) {
        return null;
    }
}