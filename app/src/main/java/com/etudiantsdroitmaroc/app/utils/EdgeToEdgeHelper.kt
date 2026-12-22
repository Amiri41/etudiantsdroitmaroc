package com.etudiantsdroitmaroc.app.utils

import android.app.Activity
import android.app.Application
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.etudiantsdroitmaroc.app.R

/**
 * Android 15+ كيفرض edge-to-edge مع targetSdk 35+. هنا كنخلو المحتوى بعيد على شريط الحالة
 * وشريط التنقل (وعلى الكيبورد)، والمنطقة وراهم كحلية بحال الهيدر.
 */
object EdgeToEdgeHelper : Application.ActivityLifecycleCallbacks {

    // الهيدر ولّا كحلي فالجوج ديال الأوضاع (بحال الوضع الليلي)، فما بقاتش قائمة شاشات فاتحة.

    // السبلاش والتعريفية والدخول غامقين فالجوج ديال الأوضاع، كيف ما تسنى فيهم
    private val darkIntroScreens = setOf("SplashActivity", "OnboardingActivity", "LoginActivity")

    @Suppress("DEPRECATION")
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        if (activity !is AppCompatActivity) return
        WindowCompat.setDecorFitsSystemWindows(activity.window, false)

        val night = (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val name = activity.javaClass.simpleName
        val ctrl = WindowCompat.getInsetsController(activity.window, activity.window.decorView)

        if (name in darkIntroScreens) {
            // شاشات غامقة فالجوج: خلفية غامقة وأيقونات بيضا
            if (name != "SplashActivity") {
                activity.window.setBackgroundDrawable(
                    ColorDrawable(ContextCompat.getColor(activity, R.color.navy_dark))
                )
            }
            activity.window.statusBarColor = ContextCompat.getColor(activity, R.color.navy_dark)
            ctrl.isAppearanceLightStatusBars = false
            ctrl.isAppearanceLightNavigationBars = false
            return
        }

        // الهيدر كحلي فالجوج، فشريط الحالة كحلي وأيقوناتو بيضا ديما؛
        // الشريط السفلي كيبقى فاتح فالنهار، فإيماءاتو غامقة.
        val barColor = ContextCompat.getColor(activity, R.color.status_bar)
        activity.window.setBackgroundDrawable(ColorDrawable(barColor))
        activity.window.statusBarColor = barColor
        ctrl.isAppearanceLightStatusBars = false
        // شريط الإيماءات: فالرئيسية عندو خلفية فاتحة فالنهار (bg_bottom_nav_flat = card_bg)
        // فإيماءاتو غامقة؛ فباقي الشاشات اللي تحتو خلفية النافذة الكحلية، فإيماءاتو بيضة باش تبان.
        ctrl.isAppearanceLightNavigationBars = !night && name == "MainActivity"
    }

    override fun onActivityStarted(activity: Activity) {
        if (activity !is AppCompatActivity) return
        if (activity.javaClass.simpleName == "LoginActivity" || activity.javaClass.simpleName == "SplashActivity") return
        val content = activity.findViewById<View>(android.R.id.content) ?: return
        val isMain = activity.javaClass.simpleName == "MainActivity"
        val nav = if (isMain) activity.findViewById<View>(R.id.nav_container) else null
        ViewCompat.setOnApplyWindowInsetsListener(content) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            if (nav != null) {
                // الحاوية ديال الشريط كتمتد تحت شريط الإيماءات بنفس اللون،
                // والـBottomNavigationView كيبقى 56dp
                // المسافة الأصلية كنحفظوها مرة وحدة فقط فالـ view (tag). قبل، كنا كنقراوها من جديد
                // فكل onStart (الرجوع من شاشة أخرى أو من الخلفية) وكنزيدو عليها شريط النظام، فكانت كتكبر
                // وكيطلع الشريط السفلي لنص الشاشة.
                val basePad = (nav.getTag(R.id.nav_container) as? Int)
                    ?: nav.paddingBottom.also { nav.setTag(R.id.nav_container, it) }
                v.setPadding(bars.left, bars.top, bars.right, 0)
                nav.setPadding(nav.paddingLeft, nav.paddingTop, nav.paddingRight, basePad + bars.bottom)
            } else {
                v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            }
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(content)
    }

    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
