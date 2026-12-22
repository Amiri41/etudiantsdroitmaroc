package com.etudiantsdroitmaroc.app.debug

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

/**
 * شاشة مساعدة ديال CI فقط: كتدخل بالحساب اللي كتعطيه ليها (Auth emulator)
 * ومن بعد كتحل الشاشة المطلوبة. ما كاينة فـ APK اللي كيتنشر.
 */
class ShotSetupActivity : Activity() {

    private val tag = "ShotSetup"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val email = intent.getStringExtra("email") ?: "creator@shot.test"
        val pass = intent.getStringExtra("pass") ?: "shot123456"
        val screen = intent.getStringExtra("screen") ?: "groups"
        val groupId = intent.getStringExtra("groupId") ?: "shot-group-1"
        val auth = Firebase.auth

        // المستعمل غالبا موجود من seed ديال CI: نعاودو ننشئوه، وإلا كاين كندخلو بيه
        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { t ->
            if (t.isSuccessful) {
                Log.i(tag, "created ${auth.currentUser?.uid}")
                open(screen, groupId)
            } else {
                auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { t2 ->
                    Log.i(tag, "signIn ok=${t2.isSuccessful} uid=${auth.currentUser?.uid}")
                    if (t2.isSuccessful) {
                        open(screen, groupId)
                    } else {
                        Log.e(tag, "auth failed", t2.exception)
                        finish()
                    }
                }
            }
        }
    }

    private fun open(screen: String, groupId: String) {
        runOnUiThread {
            try {
                if (screen == "settings") {
                    startActivity(
                        Intent().setClassName(
                            packageName,
                            "$packageName.ui.forum.GroupSettingsActivity"
                        ).putExtra("groupId", groupId)
                    )
                } else {
                    startActivity(
                        Intent().setClassName(packageName, "$packageName.ui.MainActivity")
                            .putExtra("tab", "groups")
                    )
                }
            } catch (e: Exception) {
                Log.e(tag, "open failed", e)
            }
            finish()
        }
    }
}
