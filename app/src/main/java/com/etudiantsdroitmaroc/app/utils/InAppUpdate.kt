package com.etudiantsdroitmaroc.app.utils

import android.app.Activity
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

/**
 * تحديث مرن من Google Play (In-app updates): كيبان الطالب العادي اللي نزّل التطبيق من Play،
 * وكيقدر يكمل التحميل فالخلفية. هادي زيادة على بوّابة Firestore اللي هي اللي كتفرض التحديث.
 *
 * كل شي مغلّف: إلا كان التطبيق ماشي من Play (APK مثبت يدويا) الـAPI كترمي، وكنسكتو.
 */
object InAppUpdate {

    private const val REQUEST_CODE = 4242
    private var tried = false

    fun check(activity: Activity) {
        if (tried) return
        tried = true
        try {
            val manager = AppUpdateManagerFactory.create(activity)
            val options = AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
            manager.appUpdateInfo.addOnSuccessListener { info ->
                try {
                    val availability = info.updateAvailability()
                    val inProgress = availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                    val available = availability == UpdateAvailability.UPDATE_AVAILABLE
                    if ((available || inProgress) && info.isUpdateTypeAllowed(options)) {
                        @Suppress("DEPRECATION")
                        manager.startUpdateFlowForResult(
                            info, AppUpdateType.FLEXIBLE, activity, REQUEST_CODE
                        )
                    }
                } catch (_: Exception) {
                    // ما نديرو والو: البوابة ديال Firestore كتفرض التحديث من جهة أخرى
                }
            }
        } catch (_: Throwable) {
            // ماشي نسخة Play، ولا Play Store ماشي خدام: ما كاين حتى مشكل
        }
    }
}
