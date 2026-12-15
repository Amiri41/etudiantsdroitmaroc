package com.etudiantsdroitmaroc.app.utils;

/**
 * الكاش المؤقت ديال الملفات: الملف اللي كيتحمل وحدو ملي كيتحل كيبقى فالهاتف **24 ساعة**،
 * من بعد كيتحيد وكيتنزل من جديد فالمرة الجاية.
 *
 * الملفات اللي كيحملهم المستخدم بيدو (زر التحميل) ما كيدخلوش هنا: دوك كيبقاو فـ
 * filesDir/offline_pdfs وكيتسجلو فقاعدة البيانات، وكيبقاو للأبد.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u0016\u0010\n\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\fJ\u000e\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0007J\u000e\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0007J\u000e\u0010\u0011\u001a\u00020\u00122\u0006\u0010\b\u001a\u00020\tJ\u000e\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0016"}, d2 = {"Lcom/etudiantsdroitmaroc/app/utils/PdfTempCache;", "", "()V", "MAX_BYTES", "", "TTL_MS", "dir", "Ljava/io/File;", "context", "Landroid/content/Context;", "fileFor", "url", "", "isExpired", "", "file", "isFresh", "purgeExpired", "", "trim", "", "keep", "app_release"})
public final class PdfTempCache {
    
    /**
     * مدة صلاحية الملف المؤقت: 24 ساعة
     */
    public static final long TTL_MS = 86400000L;
    
    /**
     * أقصى حجم للكاش المؤقت كامل
     */
    private static final long MAX_BYTES = 314572800L;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.utils.PdfTempCache INSTANCE = null;
    
    private PdfTempCache() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.io.File dir(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return null;
    }
    
    /**
     * ملف مؤقت لكل رابط: نفس الكتاب كيتحل مرة وحدة ف24 ساعة
     */
    @org.jetbrains.annotations.NotNull()
    public final java.io.File fileFor(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    java.lang.String url) {
        return null;
    }
    
    /**
     * واجد ومازال ما دازتش عليه 24 ساعة؟
     */
    public final boolean isFresh(@org.jetbrains.annotations.NotNull()
    java.io.File file) {
        return false;
    }
    
    public final boolean isExpired(@org.jetbrains.annotations.NotNull()
    java.io.File file) {
        return false;
    }
    
    /**
     * كنخلي غير آخر ~300 ميغا، ونمسحو الأقدم
     */
    public final void trim(@org.jetbrains.annotations.NotNull()
    java.io.File keep) {
    }
    
    /**
     * كيمسح الملفات المؤقتة اللي دازت عليهم 24 ساعة (كيتعيط ليه ملي يكون النت واجد)
     */
    public final int purgeExpired(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return 0;
    }
}