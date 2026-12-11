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
