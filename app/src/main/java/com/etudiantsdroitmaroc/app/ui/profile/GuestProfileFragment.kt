package com.etudiantsdroitmaroc.app.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.etudiantsdroitmaroc.app.databinding.FragmentGuestProfileBinding
import com.etudiantsdroitmaroc.app.utils.DarkModeHelper
import com.etudiantsdroitmaroc.app.utils.GuestMode
import com.etudiantsdroitmaroc.app.utils.ReviewPrompt

/**
 * «حسابي» عند الزائر: ما كاينش حساب، فكنبينو دعوة لتسجيل الدخول
 * + الإعدادات اللي ما كتحتاجش حساب (المظهر، التقييم، المشاركة، القانوني).
 * الحساب الحقيقي كيبقى فـ ProfileFragment، هاد الصفحة كتبان غير للزوار.
 */
class GuestProfileFragment : Fragment() {

    private var _binding: FragmentGuestProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGuestProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        com.etudiantsdroitmaroc.app.utils.BannerAdHelper
            .attach(requireContext(), binding.bannerAdContainer)

        binding.header.tvHeaderTitle.text = "حسابي"
        binding.header.btnHeaderSearch.visibility = View.GONE

        // الباب الوحيد للدخول من هاد الصفحة
        binding.btnGuestSignIn.setOnClickListener {
            GuestMode.signIn(requireActivity())
        }

        binding.btnGuestTheme.setOnClickListener { showThemeDialog() }
        binding.btnGuestRate.setOnClickListener { ReviewPrompt.openStorePage(requireContext()) }
        binding.btnGuestShare.setOnClickListener { ReviewPrompt.shareApp(requireContext()) }
        binding.btnGuestPrivacy.setOnClickListener { openUrl(PRIVACY_URL) }
        binding.btnGuestTerms.setOnClickListener { openUrl(TERMS_URL) }

        binding.tvGuestVersion.text = "الإصدار ${versionName()} · وضع الزائر"
        updateThemeState()
    }

    private fun updateThemeState() {
        binding.tvGuestThemeState.text = when (DarkModeHelper.getSavedMode(requireContext())) {
            "light" -> "فاتح"
            "dark" -> "داكن"
            else -> "حسب النظام"
        }
    }

    private fun showThemeDialog() {
        val ctx = requireContext()
        val values = listOf("light", "dark", "system")
        val labels = arrayOf("فاتح", "داكن", "حسب النظام")
        val current = DarkModeHelper.getSavedMode(ctx)
        val checked = values.indexOf(current).let { if (it < 0) values.size - 1 else it }
        androidx.appcompat.app.AlertDialog.Builder(ctx)
            .setTitle("مظهر التطبيق")
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                DarkModeHelper.setMode(ctx, values[which])
                dialog.dismiss()
                updateThemeState()
            }
            .show()
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    private fun versionName(): String = try {
        requireContext().packageManager
            .getPackageInfo(requireContext().packageName, 0).versionName ?: ""
    } catch (_: Exception) {
        ""
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val PRIVACY_URL = "https://amiri41.github.io/etudiantsdroitmaroc/privacy.html"
        const val TERMS_URL = "https://amiri41.github.io/etudiantsdroitmaroc/terms.html"
    }
}
