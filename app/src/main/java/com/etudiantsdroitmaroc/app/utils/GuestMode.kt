package com.etudiantsdroitmaroc.app.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.etudiantsdroitmaroc.app.ui.auth.LoginActivity
import com.etudiantsdroitmaroc.app.ui.common.AppDialog
import com.google.firebase.auth.FirebaseAuth

/**
 * وضع الزائر: التطبيق كيتفتح بلا حساب Google. الزائر كيشوف المحتوى (المواد، الملفات،
 * الفيديوهات والبحوث)، والمنتدى والدردشة والأصدقاء كيتقفلو عليه حتى يسجل الدخول.
 *
 * الحساب الحقيقي هو الحكم: إلا كان ثمة مستخدم مسجل فـ FirebaseAuth، الزائر ما كاينش.
 * العلم محفوظ فالهاتف باش الزائر ما يرجعش لصفحة الدخول فكل فتحة.
 */
object GuestMode {

    private const val PREFS = "app_prefs"
    private const val KEY_GUEST = "guest_mode"

    fun isSignedIn(): Boolean = FirebaseAuth.getInstance().currentUser != null

    /** واش هاد المستعمل كيتصفح بلا حساب دابا */
    fun isGuest(context: Context): Boolean =
        !isSignedIn() && prefs(context).getBoolean(KEY_GUEST, false)

    /** الدخول كزائر من صفحة الدخول */
    fun enter(context: Context) {
        prefs(context).edit().putBoolean(KEY_GUEST, true).apply()
    }

    /** تسجل الدخول بحساب: الزيارة سالات */
    fun leave(context: Context) {
        prefs(context).edit().remove(KEY_GUEST).apply()
    }

    /**
     * صفحة الدخول. بلا أعلام على قصد: الزائر اللي كيدوز للدخول من داخل التطبيق
     * خاصو يقدر يرجع بالزر ديال الرجوع للمحتوى بلا ما يخرج من التطبيق.
     */
    fun signInIntent(context: Context): Intent = Intent(context, LoginActivity::class.java)

    fun signIn(activity: Activity) {
        activity.startActivity(signInIntent(activity))
    }

    /**
     * الباب المسدود: كل نقطة دخول للمنتدى/الدردشة/الأصدقاء كتعيّط هنا.
     * الرسالة كتقول شنو مسدود وشنو مفتوح، والزر كيدّي مباشرة لصفحة الدخول.
     */
    fun promptSignIn(activity: Activity, feature: String) {
        if (activity.isFinishing || activity.isDestroyed) return
        AppDialog.Builder(activity)
            .setTitle("$feature خاصو حساب")
            .setMessage(
                "المواد والملفات والفيديوهات مفتوحة بلا حساب. " +
                    "$feature كيحتاج تسجيل الدخول بحساب Google، باش تعرف شكون كيكتب وتقدر تشارك مع الطلبة."
            )
            .setPositiveButton("تسجيل الدخول") { _, _ -> signIn(activity) }
            .setNegativeButton("متابعة كزائر", null)
            .show()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
