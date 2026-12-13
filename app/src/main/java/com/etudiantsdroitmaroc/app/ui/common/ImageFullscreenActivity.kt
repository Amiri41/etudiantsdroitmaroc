package com.etudiantsdroitmaroc.app.ui.common

import android.os.Bundle
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.databinding.ActivityImageFullscreenBinding

/**
 * عارض الصورة بالشاشة كاملة: خلفية غامقة، زر إغلاق، الصورة قابلة للتكبير (pinch / ضغط مزدوج)،
 * والسحب للأسفل كيسد الشاشة ملي الصورة ماشي مكبّرة.
 * الضغط على الصورة ما كيديرش والو (باش ما يتسدش بالغلط)، الإغلاق غير بالزر ولا بالرجوع.
 */
class ImageFullscreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImageFullscreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImageFullscreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val url = intent.getStringExtra("url").orEmpty()
        if (url.isNotEmpty()) {
            Glide.with(this).load(url).into(binding.ivFullImage)
        }

        binding.btnClose.setOnClickListener { finish() }

        // السحب للأسفل = إغلاق، ولكن غير ملي الصورة ماشي مكبّرة (وإلا السحب كيحرك الصورة)
        var downY = 0f
        var dragging = false
        binding.ivFullImage.setOnTouchListener { v, event ->
            if (binding.ivFullImage.scaleFactor > 1.01f) {
                return@setOnTouchListener false
            }
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downY = event.y
                    dragging = true
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    if (dragging) {
                        val dy = (event.y - downY).coerceAtLeast(0f)
                        v.translationY = dy
                        v.alpha = 1f - (dy / (v.height.coerceAtLeast(1) * 0.9f)).coerceIn(0f, 0.6f)
                    }
                    false
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (dragging && v.translationY > 140f) {
                        finish()
                    } else {
                        v.animate().translationY(0f).alpha(1f).setDuration(120).start()
                    }
                    dragging = false
                    false
                }
                else -> false
            }
        }
    }
}
