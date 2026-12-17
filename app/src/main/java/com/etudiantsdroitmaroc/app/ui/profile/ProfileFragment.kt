package com.etudiantsdroitmaroc.app.ui.profile

import com.etudiantsdroitmaroc.app.utils.AdsConfig
import com.etudiantsdroitmaroc.app.utils.ImageUploader
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.data.remote.AuthRepository
import com.etudiantsdroitmaroc.app.data.remote.ForumRepository
import com.etudiantsdroitmaroc.app.databinding.FragmentProfileBinding
import com.etudiantsdroitmaroc.app.ui.auth.LoginActivity
import com.etudiantsdroitmaroc.app.utils.getFast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    private lateinit var myPostsAdapter: com.etudiantsdroitmaroc.app.ui.forum.ForumFeedAdapter
    private val forumRepository = com.etudiantsdroitmaroc.app.data.remote.ForumRepository()

    private val pickCoverLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { uploadCover(it) } }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // البانر تحت الهيدر مباشرة، بحال باقي الشاشات (البانر أولا، وإعلان الأدمن كيجي مورا).
        // البلاصة اللي فآخر الصفحة كتبقى خاوية على قصد.
        com.etudiantsdroitmaroc.app.utils.BannerAdHelper.attach(requireContext(), binding.bannerAdContainer, AdsConfig.SCREEN_ACCOUNT)
        binding.header.tvHeaderTitle.text = "حسابي"
        // حسابي ما فيهاش بحث
        binding.header.btnHeaderSearch.visibility = View.GONE


        binding.ivCameraBadge.setOnClickListener { binding.btnEditProfile.performClick() }
        // الغلاف: كتكليكي عليه وكتبدلو (غير فالبروفايل ديالك)
        binding.coverBox.setOnClickListener { pickCoverLauncher.launch("image/*") }
        binding.ivCoverEdit.setOnClickListener { pickCoverLauncher.launch("image/*") }
        binding.tvBadge.text = "طالب قانون"
        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(requireContext(), com.etudiantsdroitmaroc.app.ui.profile.EditProfileActivity::class.java))
        }

        binding.btnPages.setOnClickListener {
            startActivity(Intent(requireContext(), com.etudiantsdroitmaroc.app.ui.pages.PagesListActivity::class.java))
        }

        // صفوف رقيقة: معلومات / الأصدقاء
        binding.btnRowInfo.setOnClickListener { binding.btnEditProfile.performClick() }
        binding.btnRowFriends.setOnClickListener {
            (activity as? com.etudiantsdroitmaroc.app.ui.MainActivity)
                ?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(
                    com.etudiantsdroitmaroc.app.R.id.bottom_nav
                )?.selectedItemId = com.etudiantsdroitmaroc.app.R.id.friendsFragment
        }

        // منشوراتي فنفس الصفحة، بنفس كارط المنشور
        myPostsAdapter = com.etudiantsdroitmaroc.app.ui.forum.ForumFeedAdapter(
            requireContext(),
            emptyList(),
            onLikeClick = { post -> likePost(post) },
            onEditClick = { post -> openPostDetail(post) },
            onDeleteClick = { post -> openPostDetail(post) },
            onReportClick = { post -> openPostDetail(post) },
            onBlockClick = { post -> openPostDetail(post) }
        )
        binding.rvMyPosts.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        binding.rvMyPosts.adapter = myPostsAdapter
        loadMyPosts()

        // كارط الصورة والسمية: كتحل البروفايل الكامل (غلاف، تفاصيل، عدادات، منشورات)
        val openMyProfile = {
            val myUid = FirebaseAuth.getInstance().currentUser?.uid
            if (myUid != null) {
                val intent = Intent(requireContext(), com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity::class.java)
                intent.putExtra("uid", myUid)
                startActivity(intent)
            }
        }
        binding.profileHeadCard.setOnClickListener { openMyProfile() }
        binding.btnMyPosts.setOnClickListener { openMyProfile() }

        binding.btnPromoteService.setOnClickListener {
            startActivity(Intent(requireContext(), PromoteServiceActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            AuthRepository(requireContext()).signOut()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }

        binding.btnDarkMode.setOnClickListener {
            showDarkModeDialog()
        }

        updateIntroSoundButton()
        binding.btnIntroSound.setOnClickListener {
            val ctx = requireContext()
            com.etudiantsdroitmaroc.app.utils.IntroSound.setEnabled(ctx, !com.etudiantsdroitmaroc.app.utils.IntroSound.isEnabled(ctx))
            updateIntroSoundButton()
        }

        val openLink = { url: String ->
            try {
                startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
            } catch (_: Exception) {
            }
        }
        binding.btnLegal.setOnClickListener { showLegalSheet(openLink) }

        binding.btnRateApp.setOnClickListener { com.etudiantsdroitmaroc.app.utils.ReviewPrompt.openStorePage(requireContext()) }
        binding.btnShareApp.setOnClickListener { com.etudiantsdroitmaroc.app.utils.ReviewPrompt.shareApp(requireContext()) }

        updatePresenceButton()
        binding.btnPresence.setOnClickListener {
            val ctx = requireContext()
            val now = com.etudiantsdroitmaroc.app.utils.PresenceManager.isVisible(ctx)
            com.etudiantsdroitmaroc.app.utils.PresenceManager.setVisible(ctx, !now)
            updatePresenceButton()
            android.widget.Toast.makeText(
                ctx,
                if (now) "تم إخفاء حالة الاتصال وآخر ظهور" else "حالة الاتصال ظاهرة لأصدقائك",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnDeleteAccount.setOnClickListener {
            confirmDeleteAccount()
        }

        loadProfile()
    }

    private fun updatePresenceButton() {
        val on = com.etudiantsdroitmaroc.app.utils.PresenceManager.isVisible(requireContext())
        binding.tvPresenceState.text = if (on) "ظاهرة للأصدقاء" else "مخفية"
    }

    private fun updateIntroSoundButton() {
        val on = com.etudiantsdroitmaroc.app.utils.IntroSound.isEnabled(requireContext())
        binding.tvIntroSoundState.text = if (on) "مفعّل" else "موقوف"
    }

    private fun showDarkModeDialog() {
        val ctx = requireContext()
        val view = LayoutInflater.from(ctx).inflate(com.etudiantsdroitmaroc.app.R.layout.dialog_theme_mode, null)
        val values = listOf("light", "dark", "system")
        val rows = listOf(
            com.etudiantsdroitmaroc.app.R.id.optLight,
            com.etudiantsdroitmaroc.app.R.id.optDark,
            com.etudiantsdroitmaroc.app.R.id.optSystem
        )
        val checks = listOf(
            com.etudiantsdroitmaroc.app.R.id.chkLight,
            com.etudiantsdroitmaroc.app.R.id.chkDark,
            com.etudiantsdroitmaroc.app.R.id.chkSystem
        )
        val current = com.etudiantsdroitmaroc.app.utils.DarkModeHelper.getSavedMode(ctx)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(ctx).setView(view).create()

        rows.forEachIndexed { i, id ->
            val row = view.findViewById<View>(id)
            val selected = values[i] == current
            row.setBackgroundResource(
                if (selected) com.etudiantsdroitmaroc.app.R.drawable.bg_option_selected
                else com.etudiantsdroitmaroc.app.R.drawable.bg_option
            )
            view.findViewById<View>(checks[i]).visibility = if (selected) View.VISIBLE else View.INVISIBLE
            row.setOnClickListener {
                com.etudiantsdroitmaroc.app.utils.DarkModeHelper.setMode(ctx, values[i])
                dialog.dismiss()
            }
        }
        view.findViewById<View>(com.etudiantsdroitmaroc.app.R.id.btnCancelTheme).setOnClickListener { dialog.dismiss() }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.92f).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun confirmDeleteAccount() {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(requireContext())
            .setTitle("حذف الحساب نهائيا")
            .setMessage("هاد العملية ماغاديش ترجع فيها. غادي يتحذف حسابك، البروفايل، الأصدقاء، المنشورات، التعليقات والرسائل اللي بعتي. الصور اللي رفعتي (فـ Firebase Storage) كتبقى، وتقدر تطلب مسحها بالإيميل. متأكد بغيتي تكمل؟")
            .setPositiveButton("حذف نهائيا") { _, _ -> deleteAccount() }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun deleteAccount() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val uid = user.uid
        // Firebase كيطلب دخول حديث لحذف الحساب: نتأكدو قبل ما نمسحو أي بيانات
        val lastSignIn = user.metadata?.lastSignInTimestamp ?: 0L
        if (System.currentTimeMillis() - lastSignIn > 4 * 60 * 1000L) {
            android.widget.Toast.makeText(
                context,
                "خاصك تسجل الدخول مرة أخرى قبل الحذف (لأسباب أمان). سجل الخروج ثم الدخول وعاود جرب.",
                android.widget.Toast.LENGTH_LONG
            ).show()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val db = Firebase.firestore
                // المنشورات، التعليقات، الرسائل، الأصدقاء، الحظر، المجموعات
                val allErased = com.etudiantsdroitmaroc.app.data.remote.AccountDataEraser(db).eraseAll(uid)
                // البروفايل من Firestore قبل حذف الحساب
                db.collection("users").document(uid).delete().await()
                user.delete().await()
                android.widget.Toast.makeText(
                    context,
                    if (allErased) "تم حذف الحساب" else "تم حذف الحساب. بعض التعليقات أو الرسائل ما تمسحوش، صيفط لينا إيميل باش نمسحوها.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                AuthRepository(requireContext()).signOut()
                startActivity(Intent(requireContext(), LoginActivity::class.java))
                requireActivity().finish()
            } catch (e: com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException) {
                android.widget.Toast.makeText(
                    context,
                    "خاصك تسجل الدخول مرة أخرى قبل الحذف (لأسباب أمان). سجل الخروج ثم الدخول وعاود جرب.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfile()
    }

    private fun loadProfile() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        binding.tvName.text = user.displayName ?: ""
        // الإيميل خاص، ما كنعرضوش فالواجهة
        user.photoUrl?.let { Glide.with(this).load(it).into(binding.ivProfilePhoto) }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val doc = Firebase.firestore.collection("users").document(user.uid).getFast()
                val profile = doc.toObject<UserProfile>()
                if (profile != null) {
                    val parts = listOfNotNull(
                        profile.university.takeIf { it.isNotEmpty() },
                        profile.level.takeIf { it.isNotEmpty() }
                    )
                    binding.tvUniversityLevel.text = parts.joinToString(" · ")
                    binding.tvInfoState.text = parts.joinToString(" · ")
                    bindYoutubeLink(profile.youtubeUrl)
                    if (profile.photoUrl.isNotEmpty()) {
                        Glide.with(this@ProfileFragment).load(profile.photoUrl).into(binding.ivProfilePhoto)
                    }
                    // الغلاف: إلا ما كانش، كيبقى الشريط الكحلي
                    if (profile.coverUrl.isNotEmpty()) {
                        Glide.with(this@ProfileFragment).load(profile.coverUrl).into(binding.ivCover)
                    } else {
                        binding.ivCover.setImageDrawable(null)
                    }
                    loadProfileStats(user.uid)
                }
            } catch (_: Exception) {
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /** الغلاف: نفس مسار رفع صور المنشورات (ImageUploader -> Worker -> imgbb) */
    private fun uploadCover(uri: android.net.Uri) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            android.widget.Toast.makeText(requireContext(), "كنرفعو الغلاف...", android.widget.Toast.LENGTH_SHORT).show()
            ImageUploader.uploadImage(requireContext(), uri)
                .onSuccess { url ->
                    try {
                        Firebase.firestore.collection("users").document(user.uid)
                            .update("coverUrl", url).await()
                        Glide.with(this@ProfileFragment).load(url).into(binding.ivCover)
                        android.widget.Toast.makeText(requireContext(), "تبدل الغلاف", android.widget.Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(requireContext(), "ماقدرناش نسجلو الغلاف", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
                .onFailure {
                    android.widget.Toast.makeText(requireContext(), "ماقدرناش نرفعو الصورة", android.widget.Toast.LENGTH_LONG).show()
                }
        }
    }

    /** الأرقام ديال البروفايل: عدد المنشورات وعدد الأصدقاء */
    private fun loadProfileStats(uid: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            val repo = ForumRepository()
            val statsText = com.etudiantsdroitmaroc.app.utils.StatsText
            // حالة «كنحسبو» قبل ما نوصلو للنتيجة
            binding.tvPostsStat.text = statsText.LOADING
            binding.tvFriendsStat.text = statsText.LOADING
            binding.tvPostsCount.text = statsText.LOADING
            binding.tvFriendsCount.text = statsText.LOADING
            val posts = repo.countPostsByAuthor(uid)
            val friends = repo.countFriends(uid)
            val postsText = statsText
                .format(requireContext(), statsText.key("posts", uid), posts, "منشور", "منشوران", "منشورات", "منشورا")
            val friendsText = statsText
                .format(requireContext(), statsText.key("friends", uid), friends, "صديق", "صديقان", "أصدقاء", "صديقا")
            binding.tvPostsStat.text = postsText
            binding.tvFriendsStat.text = friendsText
            binding.tvPostsCount.text = postsText
            binding.tvFriendsCount.text = friendsText
        }
    }

    private fun likePost(post: com.etudiantsdroitmaroc.app.data.model.Post) {
        viewLifecycleOwner.lifecycleScope.launch {
            forumRepository.toggleLike(post.id)
            loadMyPosts()
        }
    }

    private fun openPostDetail(post: com.etudiantsdroitmaroc.app.data.model.Post) {
        val i = Intent(requireContext(), com.etudiantsdroitmaroc.app.ui.forum.CommentsActivity::class.java)
        i.putExtra("postId", post.id)
        startActivity(i)
    }

    /** منشوراتي: كل المنشورات، باش العدد اللي فوق يطابق اللي كتشوف بزاف */
    private fun loadMyPosts() {
        // الفيد الداخلي تحيد من حسابي (المنشورات ولّاو فالبروفايل الكامل)
        if (binding.rvMyPosts.visibility != View.VISIBLE) return
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val posts = forumRepository.getPostsByUser(uid)
            if (::myPostsAdapter.isInitialized) {
                myPostsAdapter.updateData(posts)
                binding.tvMyPostsEmpty.visibility = if (posts.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    /** الشروط: ورقة صغيرة فيها سياسة الخصوصية وشروط الاستخدام */
    private fun showLegalSheet(openLink: (String) -> Unit) {
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(requireContext())
        val sheet = com.etudiantsdroitmaroc.app.databinding.DialogLegalBinding.inflate(layoutInflater)
        dialog.setContentView(sheet.root)
        (sheet.root.parent as? android.view.View)?.setBackgroundColor(android.graphics.Color.TRANSPARENT)

        val privacy = "https://amiri41.github.io/etudiantsdroitmaroc/privacy.html"
        val terms = "https://amiri41.github.io/etudiantsdroitmaroc/terms.html"
        sheet.rowPrivacy.setOnClickListener { dialog.dismiss(); openLink(privacy) }
        sheet.rowTerms.setOnClickListener { dialog.dismiss(); openLink(terms) }
        sheet.tvPolicyLink.setOnClickListener { dialog.dismiss(); openLink(privacy) }
        sheet.tvTermsLink.setOnClickListener { dialog.dismiss(); openLink(terms) }
        dialog.show()
    }

    /**
     * رابط قناة يوتيوب فالبروفايل: كيبان غير إلا كان مسجل، وكيتفتح ف تطبيق يوتيوب
     * (ولا المتصفح إلا ما كانش)، بلا ما نعرضو روابط غير يوتيوب.
     */
    private fun bindYoutubeLink(url: String) {
        val link = url.trim()
        if (link.isEmpty() || !isYoutubeLink(link)) {
            binding.btnRowYoutube.visibility = android.view.View.GONE
            binding.dividerYoutube.visibility = android.view.View.GONE
            return
        }
        binding.btnRowYoutube.visibility = android.view.View.VISIBLE
        binding.dividerYoutube.visibility = android.view.View.VISIBLE
        binding.tvYoutubeHandle.text = link
            .removePrefix("https://").removePrefix("http://")
            .removePrefix("www.").trimEnd('/')
        binding.btnRowYoutube.setOnClickListener {
            val full = if (link.startsWith("http")) link else "https://$link"
            try {
                startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(full)))
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(requireContext(), "ما قدرناش نفتحو الرابط", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun isYoutubeLink(url: String): Boolean {
        val u = url.lowercase()
        return u.contains("youtube.com") || u.contains("youtu.be")
    }

}
