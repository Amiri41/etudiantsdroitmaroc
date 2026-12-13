package com.etudiantsdroitmaroc.app.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.etudiantsdroitmaroc.app.data.remote.PromotionRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityPromoteServiceBinding
import kotlinx.coroutines.launch

/**
 * طلب ترويج خدمة: كيتسجل فـ Firestore (promotion_requests) باش الأدمين يشوفو،
 * والإيميل بقى كطريق ثاني إلا فشل التسجيل.
 */
class PromoteServiceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPromoteServiceBinding
    private val repository = PromotionRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPromoteServiceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.header.tvHeaderTitle.text = "أعلن عن خدمتك"
        binding.header.btnHeaderBack.visibility = android.view.View.VISIBLE
        binding.header.btnHeaderBack.setOnClickListener { finish() }
        // ما كاينش بحث فهاد الشاشة
        binding.header.btnHeaderSearch.visibility = android.view.View.GONE

        binding.btnSendPromoteRequest.setOnClickListener {
            val serviceName = binding.etServiceName.text?.toString()?.trim().orEmpty()
            val description = binding.etServiceDescription.text?.toString()?.trim().orEmpty()
            val contact = binding.etContactInfo.text?.toString()?.trim().orEmpty()

            if (serviceName.isEmpty() || description.isEmpty() || contact.isEmpty()) {
                Toast.makeText(this, "املأ جميع الخانات", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            sendRequest(serviceName, description, contact)
        }
    }

    /** التسجيل أولا، ومن بعد كنقولو للمستخدم أنه تصيفط. إلا فشل، كنعرضو عليه الإيميل */
    private fun sendRequest(serviceName: String, description: String, contact: String) {
        val button = binding.btnSendPromoteRequest
        button.isEnabled = false
        button.text = "جارٍ الإرسال..."

        lifecycleScope.launch {
            try {
                repository.create(serviceName, description, contact)
                Toast.makeText(
                    this@PromoteServiceActivity,
                    "تم إرسال طلبك، سنتواصل معك",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                button.isEnabled = true
                button.text = "إرسال الطلب"
                offerEmailFallback(serviceName, description, contact)
            }
        }
    }

    /** الطريق الثاني: نفس الإيميل القديم، كتبقى متاحة إلا ما قدرناش نسجلو الطلب */
    private fun offerEmailFallback(serviceName: String, description: String, contact: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("تعذّر تسجيل الطلب")
            .setMessage("هل تريد إرساله بالبريد الإلكتروني بدلا من ذلك؟")
            .setPositiveButton("أرسله بالبريد") { _, _ ->
                openEmail(serviceName, description, contact)
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun openEmail(serviceName: String, description: String, contact: String) {
        val emailBody = """
            اسم الخدمة: $serviceName
            الوصف: $description
            التواصل: $contact
        """.trimIndent()

        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf("etudiantsendroitmorocco@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, "طلب ترويج خدمة - $serviceName")
            putExtra(Intent.EXTRA_TEXT, emailBody)
        }

        try {
            startActivity(emailIntent)
            finish()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Toast.makeText(this, "لا يوجد تطبيق بريد مثبت على الجهاز", Toast.LENGTH_SHORT).show()
        }
    }
}
