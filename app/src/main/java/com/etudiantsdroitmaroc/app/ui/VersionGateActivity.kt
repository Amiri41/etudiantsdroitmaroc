package com.etudiantsdroitmaroc.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.etudiantsdroitmaroc.app.databinding.ActivityVersionGateBinding
import com.etudiantsdroitmaroc.app.utils.VersionGate

/**
 * شاشة إجبارية: النسخة قديمة على الحد الأدنى اللي حددو الأدمين.
 * ما كتتسدش لا بالرجوع لا باللمس برا الشاشة، والزر الوحيد كيفتح صفحة التطبيق فـGoogle Play.
 */
class VersionGateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVersionGateBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVersionGateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // الرجوع ما كيسدش الشاشة
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // ما نديرو والو
            }
        })

        val custom = intent.getStringExtra(EXTRA_MESSAGE).orEmpty().trim()
        if (custom.isNotEmpty()) binding.tvGateBody.text = custom

        // الزر كيحل صفحة التطبيق فـGoogle Play: market:// أولاً، وإلا المتصفح (https)
        binding.btnGateUpdate.setOnClickListener {
            com.etudiantsdroitmaroc.app.utils.LinkOpener.open(
                this, com.etudiantsdroitmaroc.app.utils.LinkOpener.PLAY_WEB
            )
        }
    }

    companion object {
        const val EXTRA_MESSAGE = "message"
    }
}
