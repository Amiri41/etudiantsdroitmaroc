package com.etudiantsdroitmaroc.app.ui.common

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.databinding.ActivityImageFullscreenBinding

/**
 * عارض الصورة بالشاشة كاملة: خلفية غامقة، زر إغلاق فوق، والصورة كاملة.
 * كيتفتح ملي يكليكي المستخدم على صورة فمنشور.
 */
class ImageFullscreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityImageFullscreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val url = intent.getStringExtra("url").orEmpty()
        if (url.isNotEmpty()) Glide.with(this).load(url).into(binding.ivFullImage)

        binding.btnClose.setOnClickListener { finish() }
        binding.ivFullImage.setOnClickListener { finish() }
    }
}
