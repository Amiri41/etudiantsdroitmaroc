package com.etudiantsdroitmaroc.app.data.local;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\b\u0005\bg\u0018\u00002\u00020\u0001J\u0016\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u0006J\u0016\u0010\u0007\u001a\u00020\u00032\u0006\u0010\b\u001a\u00020\tH\u00a7@\u00a2\u0006\u0002\u0010\nJ\u0014\u0010\u000b\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\r0\fH\'J\u0018\u0010\u000e\u001a\u0004\u0018\u00010\u00052\u0006\u0010\b\u001a\u00020\tH\u00a7@\u00a2\u0006\u0002\u0010\nJ\u001c\u0010\u000f\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\r0\f2\u0006\u0010\u0010\u001a\u00020\tH\'J\u0016\u0010\u0011\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u0006\u00a8\u0006\u0012"}, d2 = {"Lcom/etudiantsdroitmaroc/app/data/local/DownloadedPdfDao;", "", "delete", "", "entity", "Lcom/etudiantsdroitmaroc/app/data/local/DownloadedPdfEntity;", "(Lcom/etudiantsdroitmaroc/app/data/local/DownloadedPdfEntity;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteById", "pdfId", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAll", "Lkotlinx/coroutines/flow/Flow;", "", "getById", "getForSubject", "subjectId", "insert", "app_release"})
@androidx.room.Dao()
public abstract interface DownloadedPdfDao {
    
    @androidx.room.Query(value = "SELECT * FROM downloaded_pdfs ORDER BY downloadedAt DESC")
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<java.util.List<com.etudiantsdroitmaroc.app.data.local.DownloadedPdfEntity>> getAll();
    
    @androidx.room.Query(value = "SELECT * FROM downloaded_pdfs WHERE subjectId = :subjectId")
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<java.util.List<com.etudiantsdroitmaroc.app.data.local.DownloadedPdfEntity>> getForSubject(@org.jetbrains.annotations.NotNull()
    java.lang.String subjectId);
    
    @androidx.room.Query(value = "SELECT * FROM downloaded_pdfs WHERE pdfId = :pdfId LIMIT 1")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getById(@org.jetbrains.annotations.NotNull()
    java.lang.String pdfId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.etudiantsdroitmaroc.app.data.local.DownloadedPdfEntity> $completion);
    
    @androidx.room.Insert(onConflict = 1)
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object insert(@org.jetbrains.annotations.NotNull()
    com.etudiantsdroitmaroc.app.data.local.DownloadedPdfEntity entity, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Delete()
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object delete(@org.jetbrains.annotations.NotNull()
    com.etudiantsdroitmaroc.app.data.local.DownloadedPdfEntity entity, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Query(value = "DELETE FROM downloaded_pdfs WHERE pdfId = :pdfId")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object deleteById(@org.jetbrains.annotations.NotNull()
    java.lang.String pdfId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
}