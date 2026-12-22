package com.etudiantsdroitmaroc.app.debug

import android.app.Application
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

/**
 * Application ديال بناءات debug فـ CI فقط: كيوجه Firebase للمحاكي المحلي
 * (Auth 9099 / Firestore 8080 على 10.0.2.2) قبل ما يبدا أي شي.
 * هاد الملف فـ src/debug، يعني ما كيدخلش فـ APK اللي كيتنشر.
 */
class ShotApp : Application() {
    override fun onCreate() {
        try {
            Firebase.auth.useEmulator("10.0.2.2", 9099)
            Firebase.firestore.useEmulator("10.0.2.2", 8080)
        } catch (e: Exception) {
            android.util.Log.e("ShotApp", "emulator wiring failed", e)
        }
        super.onCreate()
    }
}
