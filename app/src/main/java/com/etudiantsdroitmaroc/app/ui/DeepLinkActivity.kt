package com.etudiantsdroitmaroc.app.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.etudiantsdroitmaroc.app.utils.DeepLinkRouter

/**
 * نقطة دخول الروابط العميقة. ما كتحل حتى شي محتوى بوحدها:
 * كتخزن الهدف (30 دقيقة) وكتدوز عبر SplashActivity (الموافقة + الدخول)،
 * ومن بعد MainActivity هي اللي كتحل المادة أو الملف.
 */
class DeepLinkActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DeepLinkRouter.parse(intent?.data)?.let { DeepLinkRouter.setPending(this, it) }
        startActivity(
            Intent(this, SplashActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}
