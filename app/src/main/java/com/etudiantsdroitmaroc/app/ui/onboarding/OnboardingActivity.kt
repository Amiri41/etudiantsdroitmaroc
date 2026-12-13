package com.etudiantsdroitmaroc.app.ui.onboarding

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.ActivityOnboardingBinding
import com.etudiantsdroitmaroc.app.databinding.ItemOnboardingPageBinding
import com.etudiantsdroitmaroc.app.ui.auth.LoginActivity

/** كنعرضو هاد الصفحة مرة وحدة بركة للمستخدمين الجداد قبل صفحة تسجيل الدخول */
class OnboardingActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_NAME = "app_prefs"
        private const val KEY_ONBOARDING_SHOWN = "onboarding_shown"

        fun hasSeenOnboarding(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_ONBOARDING_SHOWN, false)
        }

        private fun markAsSeen(context: Context) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_ONBOARDING_SHOWN, true).apply()
        }
    }

    private data class Page(val iconRes: Int, val title: String, val description: String)

    private val pages = listOf(
        Page(
            R.drawable.onb_badge_scales,
            "مرحبا بيك فـ ÉTUDIANTS EN DROIT MAROC",
            "منصة اجتماعية وتعليمية كاملة لطلبة القانون بالمغرب، كل شي محتاجو فبلاصة واحدة."
        ),
        Page(
            R.drawable.onb_badge_book,
            "مواد، ملخصات، وفيديوهات",
            "مواد مرتبة حسب الفصول، ملخصات PDF جاهزة، وفيديوهات شرح لكل مادة."
        ),
        Page(
            R.drawable.onb_badge_forum,
            "مجتمع طلبة كامل",
            "دردش مع زملائك، شارك فالمنتدى، وتبادل المعرفة مع طلبة القانون فكل المغرب."
        )
    )

    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var dots: List<View>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.viewPager.adapter = OnboardingPagerAdapter()
        setupDots()

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateDots(position)
                if (position == pages.size - 1) {
                    binding.btnNext.text = "الدخول بحساب Google"
                    styleGoogleButton()
                } else {
                    binding.btnNext.text = "التالي"
                    stylePrimaryButton()
                }
            }
        })

        binding.btnNext.setOnClickListener {
            val next = binding.viewPager.currentItem + 1
            if (next < pages.size) {
                binding.viewPager.currentItem = next
            } else {
                finishOnboarding()
            }
        }

        binding.btnSkip.setOnClickListener { finishOnboarding() }
    }

    private fun setupDots() {
        binding.dotsIndicator.removeAllViews()
        dots = pages.indices.map {
            View(this).apply {
                val size = (8 * resources.displayMetrics.density).toInt()
                val params = android.widget.LinearLayout.LayoutParams(size, size)
                params.marginStart = (4 * resources.displayMetrics.density).toInt()
                params.marginEnd = (4 * resources.displayMetrics.density).toInt()
                layoutParams = params
                setBackgroundResource(R.drawable.bg_dot_white)
            }
        }
        dots.forEach { binding.dotsIndicator.addView(it) }
        updateDots(0)
    }

    private fun updateDots(activeIndex: Int) {
        dots.forEachIndexed { index, dot ->
            val active = index == activeIndex
            dot.setBackgroundResource(if (active) R.drawable.bg_dot_gold else R.drawable.bg_dot_white)
            dot.alpha = if (active) 1f else 0.55f
        }
    }

    /** آخر صفحة: نفس زر Google ديال صفحة الدخول (أبيض، بإطار، وأيقونة Google) */
    private fun styleGoogleButton() {
        binding.btnNext.apply {
            setBackgroundResource(R.drawable.bg_login_button)
            backgroundTintList = null
            setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.login_button_text))
            icon = androidx.core.content.ContextCompat.getDrawable(context, R.drawable.ic_google)
            iconGravity = com.google.android.material.button.MaterialButton.ICON_GRAVITY_TEXT_START
            iconPadding = (10 * resources.displayMetrics.density).toInt()
        }
    }

    /** باقي الصفحات: الزر الأزرق العادي */
    private fun stylePrimaryButton() {
        binding.btnNext.apply {
            setBackgroundResource(R.drawable.bg_btn_blue_solid)
            backgroundTintList = null
            setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.white))
            icon = null
            iconPadding = 0
        }
    }

    private fun finishOnboarding() {
        markAsSeen(this)
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private inner class OnboardingPagerAdapter : RecyclerView.Adapter<OnboardingPagerAdapter.VH>() {
        inner class VH(val binding: ItemOnboardingPageBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val binding = ItemOnboardingPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(binding)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val page = pages[position]
            holder.binding.ivIcon.setImageResource(page.iconRes)
            holder.binding.tvTitle.text = page.title
            holder.binding.tvDescription.text = page.description
        }

        override fun getItemCount() = pages.size
    }
}
