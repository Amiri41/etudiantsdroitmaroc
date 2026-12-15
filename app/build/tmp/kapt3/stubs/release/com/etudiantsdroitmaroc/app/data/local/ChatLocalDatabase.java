package com.etudiantsdroitmaroc.app.data.local;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\'\u0018\u0000 \u00052\u00020\u0001:\u0001\u0005B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&\u00a8\u0006\u0006"}, d2 = {"Lcom/etudiantsdroitmaroc/app/data/local/ChatLocalDatabase;", "Landroidx/room/RoomDatabase;", "()V", "messageDao", "Lcom/etudiantsdroitmaroc/app/data/local/LocalMessageDao;", "Companion", "app_release"})
@androidx.room.Database(entities = {com.etudiantsdroitmaroc.app.data.local.LocalMessage.class}, version = 2, exportSchema = false)
public abstract class ChatLocalDatabase extends androidx.room.RoomDatabase {
    @kotlin.jvm.Volatile()
    @org.jetbrains.annotations.Nullable()
    private static volatile com.etudiantsdroitmaroc.app.data.local.ChatLocalDatabase INSTANCE;
    @org.jetbrains.annotations.NotNull()
    public static final com.etudiantsdroitmaroc.app.data.local.ChatLocalDatabase.Companion Companion = null;
    
    public ChatLocalDatabase() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.etudiantsdroitmaroc.app.data.local.LocalMessageDao messageDao();
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u0007J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\u0006\u001a\u00020\u0007R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\n"}, d2 = {"Lcom/etudiantsdroitmaroc/app/data/local/ChatLocalDatabase$Companion;", "", "()V", "INSTANCE", "Lcom/etudiantsdroitmaroc/app/data/local/ChatLocalDatabase;", "getInstance", "context", "Landroid/content/Context;", "wipeAsync", "", "app_release"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.etudiantsdroitmaroc.app.data.local.ChatLocalDatabase getInstance(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
        
        /**
         * عند تسجيل الخروج/حذف الحساب: كنمسحو الرسائل المحلية باش ما تبقاش لمستخدم آخر فنفس الهاتف
         */
        public final void wipeAsync(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
        }
    }
}