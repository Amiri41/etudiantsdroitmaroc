package com.etudiantsdroitmaroc.app.ui.common

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.databinding.ActivityImageFullscreenBinding

/**
 * عارض الصورة بالشاشة كاملة: خلفية غامقة، زر إغلاق، الصورة قابلة للتكبير (pinch / ضغط مزدوج)،
 * والسحب للأسفل كيسد الشاشة ملي الصورة ماشي مكبّرة.
 * الضغط على الصورة ما كيديرش والو (باش ما يتسدش بالغلط)، الإغلاق غير بالزر ولا بالرجوع.
 */
class ImageFullscreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImageFullscreenBinding

    // إذن التخزين كيتطلب غير فالأندرويد القديم (10 وفوق ما محتاجش)
    private val savePermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) doSave()
        else Toast.makeText(this, "بلا إذن التخزين ما نقدرش نصورو الصورة", Toast.LENGTH_LONG).show()
    }

    private fun askSave() {
        val needs = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        if (needs) savePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE) else doSave()
    }

    private fun doSave() {
        val url = intent.getStringExtra("url").orEmpty()
        Toast.makeText(this, "كنصورو الصورة…", Toast.LENGTH_SHORT).show()
        com.etudiantsdroitmaroc.app.utils.ImageSaver.save(this, url) { ok, msg ->
            Toast.makeText(this, msg, if (ok) Toast.LENGTH_SHORT else Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImageFullscreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val url = intent.getStringExtra("url").orEmpty()
        if (url.isNotEmpty()) {
            Glide.with(this).load(url).into(binding.ivFullImage)
        }

        binding.btnClose.setOnClickListener { finish() }
        binding.btnSave.setOnClickListener { askSave() }
        // ملي كتجي من الضغط المطول فالمنشور: كنصوّرو دغيا (ومنطلب الإذن إلا كان خاص)
        if (intent.getBooleanExtra("autoSave", false)) {
            binding.ivFullImage.post { askSave() }
        }
        // الضغط المطول على الصورة كيصوّرها فالمعرض
        binding.ivFullImage.setOnLongClickListener {
            askSave()
            true
        }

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
