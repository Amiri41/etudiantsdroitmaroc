package com.etudiantsdroitmaroc.app.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.ActivitySplashBinding
import com.etudiantsdroitmaroc.app.ui.auth.LoginActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private var navigated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // الشاشة كتمتد تحت أشرطة النظام: نزيدو المسافات يدويا بحال صفحة الدخول
        val top = findViewById<View>(R.id.splashTop)
        val footer = findViewById<View>(R.id.splashFooter)
        val topPad = top.paddingTop
        val footerPad = footer.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.splashRoot)) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            // الشريط الطويل ما كيزحلقش الشعار لتحت بزاف: الحد 24dp باش الدايرة
            // تبقى دايمة كتغطي الميزان الطباعي اللي فالصورة (كيبدا فـ6.7% من الطول)
            val capTop = (24 * resources.displayMetrics.density).toInt()
            top.updatePadding(top = topPad + minOf(bars.top, capTop))
            footer.updatePadding(bottom = footerPad + bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        com.etudiantsdroitmaroc.app.utils.IntroSound.play(this)
        playLogoAnimation()

        // تأخير ثابت: الشاشة ما كتسنى لا موافقة الإعلانات لا سالا الأنيميشن.
        // الموافقة ولّات كتدار فـ MainActivity من بعد الدخول، و1.5 ثانية وكنمشيو.
        Handler(Looper.getMainLooper()).postDelayed({ navigateOnce() }, SPLASH_DELAY_MS)
    }

    override fun onDestroy() {
        super.onDestroy()
        // الجينغل 4 ثواني: كيكمل حتى الشاشة الجاية، ما كنوقفوهش هنا
    }

    private fun playLogoAnimation() {
        // ظهور نظيف: تكبير خفيف مع تلاشي، بلا دوران ثلاثي الأبعاد (كان كيخلي الشعار يبان مضبب ومعتم)
        binding.ivLogo.scaleX = 0.85f
        binding.ivLogo.scaleY = 0.85f

        val scaleXIn = ObjectAnimator.ofFloat(binding.ivLogo, "scaleX", 0.85f, 1f)
        val scaleYIn = ObjectAnimator.ofFloat(binding.ivLogo, "scaleY", 0.85f, 1f)
        val fadeIn = ObjectAnimator.ofFloat(binding.ivLogo, "alpha", 0f, 1f)

        val logoSet = AnimatorSet().apply {
            playTogether(scaleXIn, scaleYIn, fadeIn)
            duration = 550
            interpolator = android.view.animation.DecelerateInterpolator(1.6f)
        }

        logoSet.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                showWelcomeMessage()
            }
        })

        logoSet.start()
    }

    private fun showWelcomeMessage() {
        binding.welcomeGroup.scaleX = 0.7f
        binding.welcomeGroup.scaleY = 0.7f

        val fadeIn = ObjectAnimator.ofFloat(binding.welcomeGroup, "alpha", 0f, 1f)
        val scaleXIn = ObjectAnimator.ofFloat(binding.welcomeGroup, "scaleX", 0.7f, 1f)
        val scaleYIn = ObjectAnimator.ofFloat(binding.welcomeGroup, "scaleY", 0.7f, 1f)

        AnimatorSet().apply {
            playTogether(fadeIn, scaleXIn, scaleYIn)
            duration = 500
            interpolator = OvershootInterpolator(2f)
            start()
        }
    }

    /**
     * كنمشيو للخطوة اللي بعد بلا حتى شرط آخر: لا موافقة، لا إعلان.
     * إعلان App Open تحيد من هنا حيت كان كيوقف المستعمل فشاشة البداية،
     * وحيت الإعلانات ما بقاتش كتبدا قبل موافقة المستعمل.
     */
    private fun navigateOnce() {
        if (navigated || isFinishing || isDestroyed) return
        navigated = true
        // بوّابة النسخة: إلا كانت النسخة قديمة كنوقفو هنا. إلا فشلت القراية (كوطا، شبكة،
        // قيمة ناقصة) كنكملو عادي: الطالب ما كيتقفلش عليه التطبيق.
        lifecycleScope.launch {
            val gate = try {
                com.etudiantsdroitmaroc.app.utils.VersionGate.check(this@SplashActivity)
            } catch (_: Throwable) {
                null
            }
            if (isFinishing || isDestroyed) return@launch
            if (gate != null) {
                startActivity(
                    Intent(this@SplashActivity, VersionGateActivity::class.java)
                        .putExtra(VersionGateActivity.EXTRA_MESSAGE, gate.message)
                )
                finish()
                return@launch
            }
            goNext()
        }
    }

    private fun goNext() {
        val isLoggedIn = FirebaseAuth.getInstance().currentUser != null
        // الزائر اللي دخل بلا حساب كيرجع مباشرة للمحتوى، ماشي لصفحة الدخول
        val isGuest = !isLoggedIn && com.etudiantsdroitmaroc.app.utils.GuestMode.isGuest(this)
        val destination = when {
            isLoggedIn || isGuest -> MainActivity::class.java
            !com.etudiantsdroitmaroc.app.ui.onboarding.OnboardingActivity.hasSeenOnboarding(this) ->
                com.etudiantsdroitmaroc.app.ui.onboarding.OnboardingActivity::class.java
            else -> LoginActivity::class.java
        }
        startActivity(Intent(this, destination))
        finish()
    }

    private companion object {
        const val SPLASH_DELAY_MS = 1500L
    }
}
