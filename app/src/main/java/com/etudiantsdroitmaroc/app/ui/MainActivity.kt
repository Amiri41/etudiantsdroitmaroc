package com.etudiantsdroitmaroc.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.remote.ChatRepository
import com.etudiantsdroitmaroc.app.ui.chat.ChatListFragment
import com.etudiantsdroitmaroc.app.ui.forum.ForumFragment
import com.etudiantsdroitmaroc.app.ui.friends.FriendsFragment
import com.etudiantsdroitmaroc.app.ui.home.HomeFragment
import com.etudiantsdroitmaroc.app.ui.profile.GuestProfileFragment
import com.etudiantsdroitmaroc.app.ui.profile.ProfileFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private var currentTabId = R.id.homeFragment
    /** وضع الزائر: المحتوى مفتوح، والمنتدى والدردشة والأصدقاء مسدودين حتى يسجل الدخول */
    private var isGuest = false
    /** التاب المسدود اللي طلبو الزائر: من بعد تسجيل الدخول كنحلوه هو بالضبط */
    private var pendingGatedTabId: Int = 0
    private lateinit var authRepository: com.etudiantsdroitmaroc.app.data.remote.AuthRepository

    /** تسجيل الدخول بحساب Google من داخل ديالوغ الباب المسدود، بلا ما ندوزو لصفحة الدخول */
    private val googleSignInLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = com.google.android.gms.auth.api.signin.GoogleSignIn
            .getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
            lifecycleScope.launch {
                val signInResult = authRepository.firebaseAuthWithGoogle(account)
                if (signInResult.isSuccess) {
                    com.etudiantsdroitmaroc.app.utils.GuestMode.leave(this@MainActivity)
                    isGuest = false
                    val target = pendingGatedTabId
                    pendingGatedTabId = 0
                    if (target != 0) {
                        // كيدوز من نفس المستمع: هاد المرة ماشي زائر، فالتاب كيتحل
                        bottomNav.selectedItemId = target
                    }
                } else {
                    val err = signInResult.exceptionOrNull()
                    val msg = if (err != null) com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(err)
                    else "تعذر تسجيل الدخول، عاود المحاولة"
                    android.widget.Toast.makeText(this@MainActivity, msg, android.widget.Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: com.google.android.gms.common.api.ApiException) {
            // 12501 = المستخدم سد النافذة بنفسو، ما كنبينوش ليه خطأ
            if (e.statusCode != com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes.SIGN_IN_CANCELLED) {
                android.widget.Toast.makeText(
                    this@MainActivity,
                    "تعذر الدخول بحساب Google، عاود المحاولة (${e.statusCode})",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* ماشي مشكل إلا رفض */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // إلا كان ثمة حساب مسجل، الزيارة كزائر سالات (مثلا من بعد الدخول بحساب)
        if (com.etudiantsdroitmaroc.app.utils.GuestMode.isSignedIn()) {
            com.etudiantsdroitmaroc.app.utils.GuestMode.leave(this)
        }
        authRepository = com.etudiantsdroitmaroc.app.data.remote.AuthRepository(this)
        isGuest = com.etudiantsdroitmaroc.app.utils.GuestMode.isGuest(this)

        bottomNav = findViewById(R.id.bottom_nav)
        val offlineBanner = findViewById<android.view.View>(R.id.tvOfflineBanner)
        com.etudiantsdroitmaroc.app.utils.NetworkStatus.online.observe(this) { on ->
            offlineBanner.visibility = if (on) android.view.View.GONE else android.view.View.VISIBLE
        }
        currentTabId = savedInstanceState?.getInt(KEY_TAB, R.id.homeFragment) ?: R.id.homeFragment
        // طلب من برا (سطر «المجموعات» فالرئيسية): كنفتحو المنتدى ديريكت، وForumFragment كيحل تاب المجموعات
        val startTab = intent?.getStringExtra(ForumFragment.EXTRA_TAB)
        if (savedInstanceState == null && startTab == ForumFragment.TAB_GROUPS_EXTRA && !isGuest) {
            currentTabId = R.id.forumFragment
        }

        // أول مرة: نزيدو الصفحة الرئيسية. فالمرات الأخرى النظام كيرجع الصفحات اللي كانت محفوظة.
        if (savedInstanceState == null) switchToTab(currentTabId)

        bottomNav.selectedItemId = currentTabId
        bottomNav.setOnItemSelectedListener { item ->
            if (isGuest && isGatedTab(item.itemId)) {
                // تاب مسدود على الزائر: ما كنتحلوهش، وكنبينو الباب ديال الدخول.
                // الزر كيحل نافذة Google هنا، ومن بعد النجاح كنحلو نفس التاب.
                pendingGatedTabId = item.itemId
                com.etudiantsdroitmaroc.app.utils.GuestMode.promptSignIn(this) {
                    googleSignInLauncher.launch(authRepository.getGoogleSignInIntent())
                }
                false
            } else {
                switchToTab(item.itemId)
                true
            }
        }
        bottomNav.setOnItemReselectedListener { /* ما كنعاودو والو */ }

        requestNotificationPermissionIfNeeded()
        ensureFcmTokenSaved()
        checkNotBanned()
        cleanOldEmailField()

        // موافقة الإعلانات: مرة وحدة فكل فتح، من بعد الدخول، وبلا ما تحبس الواجهة.
        // الإعلانات الداخلية فالصفحات ما كتبدا حتى يرد هاد الـcallback؛ إلا فشل،
        // التطبيق كيكمل بلا إعلانات مخصصة.
        com.etudiantsdroitmaroc.app.utils.ConsentManager.gatherOnce(this)
    }

    /** مرة وحدة: نمسحو الإيميل القديم من الوثيقة العامة ديال المستعمل */
    private fun cleanOldEmailField() {
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser ?: return
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        if (prefs.getBoolean("email_cleaned", false)) return
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("users").document(user.uid)
            .update("email", com.google.firebase.firestore.FieldValue.delete())
            .addOnSuccessListener { prefs.edit().putBoolean("email_cleaned", true).apply() }
    }

    /** إلا الأدمين وقف الحساب: كنخرجو المستعمل ونرجعوه لصفحة الدخول */
    private fun checkNotBanned() {
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser ?: return
        // قراية وحدة كل 10 دقايق بركة: هاد الفحص كان كيقرا وثيقة المستعمل فكل فتحة للتطبيق
        if (!com.etudiantsdroitmaroc.app.utils.ReadThrottle.shouldHitServer("banned:${user.uid}", 10 * 60 * 1000L)) return
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("users").document(user.uid)
            .get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener { doc ->
                if (doc.getBoolean("banned") == true) {
                    com.etudiantsdroitmaroc.app.data.local.ChatLocalDatabase.wipeAsync(this)
                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                    android.widget.Toast.makeText(
                        this, "تم إيقاف حسابك بسبب مخالفة شروط الاستخدام.", android.widget.Toast.LENGTH_LONG
                    ).show()
                    startActivity(
                        android.content.Intent(this, com.etudiantsdroitmaroc.app.ui.auth.LoginActivity::class.java)
                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    )
                    finish()
                }
            }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        when (intent.getStringExtra(ForumFragment.EXTRA_TAB)) {
            // الإشعارات كتحل تاب؛ الزائر ما كيتحل ليه حتى تاب مسدود
            "forum" -> if (!isGuest) bottomNav.selectedItemId = R.id.forumFragment
            "friends" -> if (!isGuest) bottomNav.selectedItemId = R.id.friendsFragment
            // سطر «المجموعات»: المنتدى + تاب المجموعات
            ForumFragment.TAB_GROUPS_EXTRA -> openGroupsTab()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB, currentTabId)
    }

    /** كيحل المنتدى ومن بعد تاب المجموعات. الزائر كيتطلب منو يسجل الدخول (التاب مسدود عليه). */
    private fun openGroupsTab() {
        if (isGuest) {
            pendingGatedTabId = R.id.forumFragment
            com.etudiantsdroitmaroc.app.utils.GuestMode.promptSignIn(this) {
                googleSignInLauncher.launch(authRepository.getGoogleSignInIntent())
            }
            return
        }
        bottomNav.selectedItemId = R.id.forumFragment
        // switchToTab كيدير commit: كنسناوه يتنفذ باش نلقاو الـFragment ونحلو ليه تاب المجموعات
        supportFragmentManager.executePendingTransactions()
        (supportFragmentManager.findFragmentByTag(tagFor(R.id.forumFragment)) as? ForumFragment)
            ?.showGroupsTab()
    }

    /**
     * التنقل بين التابات: كنخليو كل صفحة حية (إخفاء/إظهار) بدل ما نهدمها ونعاود نبنيوها،
     * هكا التنقل فوري، والمحتوى كيبقى باين، وما كاين حتى إعادة تحميل غير ضرورية.
     */
    private fun switchToTab(id: Int) {
        val fm = supportFragmentManager
        val target = fm.findFragmentByTag(tagFor(id))
        val current = fm.findFragmentByTag(tagFor(currentTabId))
        if (target != null && target === current && !target.isHidden) return

        fm.beginTransaction().apply {
            setReorderingAllowed(true)
            if (current != null && current !== target) {
                hide(current)
                setMaxLifecycle(current, Lifecycle.State.STARTED)
            }
            if (target == null) {
                add(R.id.nav_host_fragment, createTab(id), tagFor(id))
            } else {
                show(target)
                setMaxLifecycle(target, Lifecycle.State.RESUMED)
            }
        }.commit()

        currentTabId = id
    }

    /** التابات اللي كتحتاج حساب: المنتدى، الأصدقاء، والدردشة */
    private fun isGatedTab(id: Int): Boolean =
        id == R.id.forumFragment || id == R.id.friendsFragment || id == R.id.chatListFragment


    private fun tagFor(id: Int) = "tab_$id"

    private fun createTab(id: Int): Fragment = when (id) {
        R.id.forumFragment -> ForumFragment()
        R.id.friendsFragment -> FriendsFragment()
        R.id.chatListFragment -> ChatListFragment()
        R.id.profileFragment -> if (isGuest) GuestProfileFragment() else ProfileFragment()
        else -> HomeFragment()
    }

    /** Android 13+ (API 33) كيطلب إذن صريح للإشعارات، وإلا ماغاديش تبان حتى لو وصلات من FCM */
    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    /** كنتأكدو التوكن ديال الإشعارات محفوظ فبروفايل المستخدم، فكل مرة يحل فيها التطبيق. */
    private fun ensureFcmTokenSaved() {
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return
        lifecycleScope.launch {
            try {
                val token = com.google.firebase.messaging.FirebaseMessaging.getInstance().token.await()
                Firebase.firestore.collection("users").document(uid)
                    .update("fcmToken", token).await()
            } catch (_: Exception) {
                // ما تكسرش التطبيق إلا فشل الحفظ، غادي يتعاود المحاولة المرة الجاية
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // إعدادات الإعلانات من لوحة التحكم: كنقراوها مرة كل 10 دقايق باش التبديل يبان بلا ما يعاود يحل التطبيق
        if (com.etudiantsdroitmaroc.app.utils.ReadThrottle.shouldHitServer("ads_cfg", 10 * 60 * 1000L)) {
            com.etudiantsdroitmaroc.app.utils.AdsConfig.syncFromServer(this)
        }
        com.etudiantsdroitmaroc.app.utils.ReviewPrompt.onAppUsed(this)
        // تحديث مرن من Google Play (زيادة على بوابة Firestore): كيبان غير إلا كانت النسخة من Play
        com.etudiantsdroitmaroc.app.utils.InAppUpdate.check(this)
        // إعدادات الإعلانات كتتحدث عند الرجوع للتطبيق بفاصل 10 دقايق (قراية وحدة كل مرة)،
        // باش إعلان جديد يبان بلا ما يعاود يحل التطبيق، وبلا ما ناكلو الكوطا
        if (com.etudiantsdroitmaroc.app.utils.ReadThrottle.shouldHitServer(
                "app_config:ads", 10 * 60 * 1000L
            )
        ) {
            com.etudiantsdroitmaroc.app.utils.AdsConfig.syncFromServer(this)
        }
        updateUnreadBadge()
    }

    private fun updateUnreadBadge() {
        // الزائر ما عندوش محادثات: لا قراية ولا عدّاد
        if (isGuest) return
        lifecycleScope.launch {
            try {
                val count = ChatRepository().getTotalUnreadCount()
                val badge = bottomNav.getOrCreateBadge(R.id.chatListFragment)
                if (count > 0) {
                    badge.isVisible = true
                    badge.number = count
                } else {
                    badge.isVisible = false
                }
            } catch (_: Exception) { }
        }
    }

    companion object {
        private const val KEY_TAB = "current_tab"
    }
}
