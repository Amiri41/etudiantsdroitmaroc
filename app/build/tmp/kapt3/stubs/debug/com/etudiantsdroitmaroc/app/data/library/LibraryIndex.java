package com.etudiantsdroitmaroc.app.data.library;

/**
 * فهرس المكتبة كامل (الفصول + المواد + ملفات PDF) كيتحمل مرة وحدة من السيرفر
 * وكيتقرا محليا. هكذا التنقل فالتطبيق ما كيديرش حتى قراية فـ Firestore.
 *
 * الملفات المخبية والمواد/الفصول المطفية كيتحيدو من الفهرس وقت البناء.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u001a\u0018\u0000 )2\u00020\u0001:\u0001)Bc\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006\u0012\f\u0010\b\u001a\b\u0012\u0004\u0012\u00020\t0\u0006\u0012\u0018\u0010\n\u001a\u0014\u0012\u0004\u0012\u00020\f\u0012\n\u0012\b\u0012\u0004\u0012\u00020\r0\u00060\u000b\u0012\u0006\u0010\u000e\u001a\u00020\f\u0012\u000e\b\u0002\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00100\u0006\u00a2\u0006\u0002\u0010\u0011J\u0014\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u00070\u00062\u0006\u0010\u001e\u001a\u00020\fJ\u0014\u0010\u001f\u001a\b\u0012\u0004\u0012\u00020\u00100\u00062\u0006\u0010 \u001a\u00020\fJ\u001a\u0010!\u001a\b\u0012\u0004\u0012\u00020\r0\u00062\f\u0010\"\u001a\b\u0012\u0004\u0012\u00020\f0\u0006J\u0014\u0010#\u001a\b\u0012\u0004\u0012\u00020\r0\u00062\u0006\u0010$\u001a\u00020\fJ\u001c\u0010%\u001a\b\u0012\u0004\u0012\u00020\t0\u00062\u0006\u0010 \u001a\u00020\f2\u0006\u0010\u001e\u001a\u00020\fJ\u0014\u0010&\u001a\b\u0012\u0004\u0012\u00020\t0\u00062\u0006\u0010\'\u001a\u00020\fJ\u001c\u0010(\u001a\b\u0012\u0004\u0012\u00020\t0\u00062\u0006\u0010 \u001a\u00020\f2\u0006\u0010\u001e\u001a\u00020\fR\u0011\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0017\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0017\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00100\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0015R#\u0010\n\u001a\u0014\u0012\u0004\u0012\u00020\f\u0012\n\u0012\b\u0012\u0004\u0012\u00020\r0\u00060\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u000e\u001a\u00020\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0017\u0010\b\u001a\b\u0012\u0004\u0012\u00020\t0\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0015R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0013\u00a8\u0006*"}, d2 = {"Lcom/etudiantsdroitmaroc/app/data/library/LibraryIndex;", "", "version", "", "builtAt", "chapters", "", "Lcom/etudiantsdroitmaroc/app/data/library/IndexChapter;", "subjects", "Lcom/etudiantsdroitmaroc/app/data/library/IndexSubject;", "pdfs", "", "", "Lcom/etudiantsdroitmaroc/app/data/model/PdfDocument;", "raw", "parcours", "Lcom/etudiantsdroitmaroc/app/data/library/IndexParcours;", "(JJLjava/util/List;Ljava/util/List;Ljava/util/Map;Ljava/lang/String;Ljava/util/List;)V", "getBuiltAt", "()J", "getChapters", "()Ljava/util/List;", "getParcours", "getPdfs", "()Ljava/util/Map;", "getRaw", "()Ljava/lang/String;", "getSubjects", "getVersion", "chaptersForSection", "section", "parcoursForChapter", "chapterId", "pdfsForSections", "sections", "pdfsForSubject", "subjectId", "subjectsForChapter", "subjectsForParcours", "parcoursId", "subjectsWithoutParcours", "Companion", "app_debug"})
public final class LibraryIndex {
    private final long version = 0L;
    private final long builtAt = 0L;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexChapter> chapters = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexSubject> subjects = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.Map<java.lang.String, java.util.List<com.etudiantsdroitmaroc.app.data.model.PdfDocument>> pdfs = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String raw = null;
    
    /**
     * الوحدات (parcours) - فارغة إلا كان الفهرس قديم ما فيهاش
     */
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexParcours> parcours = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.data.library.LibraryIndex.Companion Companion = null;
    
    public LibraryIndex(long version, long builtAt, @org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexChapter> chapters, @org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexSubject> subjects, @org.jetbrains.annotations.NotNull()
    java.util.Map<java.lang.String, ? extends java.util.List<com.etudiantsdroitmaroc.app.data.model.PdfDocument>> pdfs, @org.jetbrains.annotations.NotNull()
    java.lang.String raw, @org.jetbrains.annotations.NotNull()
    java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexParcours> parcours) {
        super();
    }
    
    public final long getVersion() {
        return 0L;
    }
    
    public final long getBuiltAt() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexChapter> getChapters() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexSubject> getSubjects() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.Map<java.lang.String, java.util.List<com.etudiantsdroitmaroc.app.data.model.PdfDocument>> getPdfs() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getRaw() {
        return null;
    }
    
    /**
     * الوحدات (parcours) - فارغة إلا كان الفهرس قديم ما فيهاش
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexParcours> getParcours() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexChapter> chaptersForSection(@org.jetbrains.annotations.NotNull()
    java.lang.String section) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexSubject> subjectsForChapter(@org.jetbrains.annotations.NotNull()
    java.lang.String chapterId, @org.jetbrains.annotations.NotNull()
    java.lang.String section) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.etudiantsdroitmaroc.app.data.model.PdfDocument> pdfsForSubject(@org.jetbrains.annotations.NotNull()
    java.lang.String subjectId) {
        return null;
    }
    
    /**
     * الوحدات النشيطة ديال فصل معين، مرتبة بـ orderIndex
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexParcours> parcoursForChapter(@org.jetbrains.annotations.NotNull()
    java.lang.String chapterId) {
        return null;
    }
    
    /**
     * المواد اللي كتنتامي لوحدة معينة
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexSubject> subjectsForParcours(@org.jetbrains.annotations.NotNull()
    java.lang.String parcoursId) {
        return null;
    }
    
    /**
     * المواد اللي ما مرتبطة بحتى وحدة نشيطة فهاد الفصل (تظهر تحت «وحدات أخرى»)
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.etudiantsdroitmaroc.app.data.library.IndexSubject> subjectsWithoutParcours(@org.jetbrains.annotations.NotNull()
    java.lang.String chapterId, @org.jetbrains.annotations.NotNull()
    java.lang.String section) {
        return null;
    }
    
    /**
     * الماستر + الدكتوراه + المواضيع العامة فقائمة وحدة (زر «بحوث ومقالات»)
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.etudiantsdroitmaroc.app.data.model.PdfDocument> pdfsForSections(@org.jetbrains.annotations.NotNull()
    java.util.List<java.lang.String> sections) {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0005\u001a\u00020\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/etudiantsdroitmaroc/app/data/library/LibraryIndex$Companion;", "", "()V", "parse", "Lcom/etudiantsdroitmaroc/app/data/library/LibraryIndex;", "text", "", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        /**
         * كيقرا الفهرس من JSON. كيرجع null إلا كان الملف مقطوع ولا ماشي صالح،
         * باش التطبيق يرجع للطريق القديم (Firestore) بلا ما يطيح.
         */
        @org.jetbrains.annotations.Nullable()
        public final com.etudiantsdroitmaroc.app.data.library.LibraryIndex parse(@org.jetbrains.annotations.NotNull()
        java.lang.String text) {
            return null;
        }
    }
}