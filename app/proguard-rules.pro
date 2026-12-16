# ---- قواعد R8 لتطبيق طلبة القانون ----
# الهدف: تقليص حجم DEX (متطلب Google Play: تغطية 25% على الأقل) بلا ما يتخرب التطبيق.
# مكتبات Firebase وGoogle Play services كتوفر قواعد consumer خاصة بها، لهذا ما كنفرضوهاش.

-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# 1) نماذج Firestore: كتتقرى بالانعكاس (toObject) عبر الـgetters/setters
-keep class com.etudiantsdroitmaroc.app.data.model.** { *; }
-keepclassmembers class com.etudiantsdroitmaroc.app.data.model.** { *; }

# 2) Room: الكيان والـDAO
-keep class com.etudiantsdroitmaroc.app.data.local.** { *; }

# 3) جسر WebView (JavaScriptInterface)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.etudiantsdroitmaroc.app.ui.videos.VideoPlayerActivity$PlayerBridge { *; }

# 4) Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public class * extends com.bumptech.glide.module.AppGlideModule

# 5) تحذيرات مكتبات اختيارية
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn javax.annotation.**

# 6) Firebase / Firestore / Auth / Messaging: كلشي كيتقرا بالانعكاس (toObject،
#    GenericTypeIndicator، @PropertyName/@Exclude/@DocumentId، FieldValue).
#    مكتبات Firebase كتوفر consumer rules، ولكن هنا كنفرضو الكيبس صراحة حيت التطبيق
#    كيسكت على الخطأ إلا تقشر شي كلاس (الشاشات كتبقى خاوية بلا ما يبان شي كراش).
-keep class com.google.firebase.** { *; }
-keep class com.google.firestore.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.Exclude <fields>;
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
}
-keep class * extends com.google.firebase.firestore.GenericTypeIndicator { *; }
-dontwarn com.google.firebase.**

# 7) Google Play services, AdMob وموافقة الإعلانات (UMP): كيتحملو بالانعكاس من الـSDK
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.common.** { *; }
-keep class com.google.android.gms.auth.** { *; }
-keep class com.google.android.gms.tasks.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.gms.**

# 8) أي كلاس كيوصل ليه الانعكاس (Parcelable، enums، وسميات) - بلا حجب الأسماء
-keepclassmembers class * implements android.os.Parcelable { public static final ** CREATOR; }
-keepclassmembers enum * { *; }
-keepnames class com.etudiantsdroitmaroc.app.data.** { *; }
-keepnames class com.etudiantsdroitmaroc.app.ui.** { *; }
