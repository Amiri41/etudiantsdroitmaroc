package com.etudiantsdroitmaroc.app.ui.forum

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.ForumGroup
import com.etudiantsdroitmaroc.app.data.remote.ForumRepository
import com.etudiantsdroitmaroc.app.data.remote.GroupRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityComposePostBinding
import com.etudiantsdroitmaroc.app.utils.BadWordFilter
import com.etudiantsdroitmaroc.app.utils.ImageLoader
import com.etudiantsdroitmaroc.app.utils.ImageUploader
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

/**
 * شاشة كتابة منشور جديد: عنوان، شرائح النوع، النص، صورة ولا رابط، والجمهور.
 * العنوان هو السطر الأول من محتوى المنشور (هكا كيتقرا فالكارت)، والنص كيجي تحتو.
 */
class ComposePostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComposePostBinding
    private val repository = ForumRepository()
    private val groupRepository = GroupRepository()

    private var pickedImageUri: Uri? = null
    private var linkUrl = ""
    private var category = "سؤال"
    private var audience = AUDIENCE_PUBLIC
    private var selectedGroup: ForumGroup? = null
    private var publishing = false

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedImageUri = uri
            binding.previewContainer.visibility = View.VISIBLE
            binding.ivPostImagePreview.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComposePostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val user = FirebaseAuth.getInstance().currentUser
        binding.tvComposeName.text = user?.displayName.orEmpty()
        user?.photoUrl?.let { ImageLoader.load(binding.ivComposeAvatar, it.toString()) }

        binding.btnComposeBack.setOnClickListener { finish() }
        binding.btnPublishPost.setOnClickListener { publish() }
        binding.btnAttachImage.setOnClickListener { pickImageLauncher.launch("image/*") }
        binding.btnAttachLink.setOnClickListener { askLink() }
        binding.btnAttachFile.setOnClickListener {
            Toast.makeText(this, "الملفات مازال ما مدعومة فالمنشورات", Toast.LENGTH_SHORT).show()
        }
        binding.btnRemoveImage.setOnClickListener {
            pickedImageUri = null
            binding.previewContainer.visibility = View.GONE
        }

        binding.chipTypeQuestion.setOnClickListener { category = "سؤال"; styleTypeChips() }
        binding.chipTypeSummary.setOnClickListener { category = "ملخص"; styleTypeChips() }
        binding.chipTypePost.setOnClickListener { category = "منشور"; styleTypeChips() }

        binding.audPublic.setOnClickListener { setAudience(AUDIENCE_PUBLIC) }
        binding.audFriends.setOnClickListener { setAudience(AUDIENCE_FRIENDS) }
        binding.audGroup.setOnClickListener { pickGroup() }

        styleTypeChips()
        styleAudience()
    }

    // ---------- النوع ----------

    private fun styleTypeChips() {
        val chips = listOf(
            binding.chipTypeQuestion to "سؤال",
            binding.chipTypeSummary to "ملخص",
            binding.chipTypePost to "منشور"
        )
        chips.forEach { (chip, value) ->
            val on = category == value
            chip.setBackgroundResource(if (on) R.drawable.bg_chip_on else R.drawable.bg_chip)
            chip.setTextColor(
                ContextCompat.getColor(this, if (on) R.color.white else R.color.text_primary)
            )
        }
    }

    // ---------- الجمهور ----------

    private fun setAudience(value: String) {
        audience = value
        styleAudience()
    }

    private fun styleAudience() {
        val onBg = R.drawable.bg_aud_on
        val offBg = R.drawable.bg_aud_off
        val onColor = ContextCompat.getColor(this, R.color.hint_blue)
        val offColor = ContextCompat.getColor(this, R.color.text_primary)

        fun style(row: LinearLayout, icon: View, label: android.widget.TextView, on: Boolean) {
            row.setBackgroundResource(if (on) onBg else offBg)
            label.setTextColor(if (on) onColor else offColor)
            (icon as android.widget.ImageView).setColorFilter(if (on) onColor else offColor)
        }

        style(binding.audPublic, binding.ivAudPublic, binding.tvAudPublic, audience == AUDIENCE_PUBLIC)
        style(binding.audFriends, binding.ivAudFriends, binding.tvAudFriends, audience == AUDIENCE_FRIENDS)
        style(binding.audGroup, binding.ivAudGroup, binding.tvAudGroup, audience == AUDIENCE_GROUP)

        binding.tvAudienceLine.text = when {
            audience == AUDIENCE_FRIENDS -> "غادي ينشر لأصدقائه"
            audience == AUDIENCE_GROUP && selectedGroup != null -> "غادي ينشر ف ${selectedGroup?.name}"
            audience == AUDIENCE_GROUP -> "اختار مجموعة"
            else -> "غادي ينشر للعامة"
        }
    }

    /** مجموعة: كنعرضو غير اللي هو عضو فيها */
    private fun pickGroup() {
        lifecycleScope.launch {
            val mine = try {
                groupRepository.getGroupsCachedFirst().filter { groupRepository.isMember(it) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                emptyList()
            }
            if (mine.isEmpty()) {
                Toast.makeText(this@ComposePostActivity, "ما عندكش مجموعات", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val names = mine.map { it.name }.toTypedArray()
            androidx.appcompat.app.AlertDialog.Builder(this@ComposePostActivity)
                .setTitle("اختار مجموعة")
                .setItems(names) { _, which ->
                    selectedGroup = mine[which]
                    audience = AUDIENCE_GROUP
                    styleAudience()
                }
                .setNegativeButton("إلغاء", null)
                .show()
        }
    }

    // ---------- الرابط ----------

    private fun askLink() {
        val input = EditText(this).apply {
            hint = "https://..."
            setText(linkUrl)
            setSingleLine()
            setPadding(40, 30, 40, 10)
        }
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("زيد رابط")
            .setView(input)
            .setPositiveButton("زيد") { _, _ ->
                linkUrl = input.text?.toString()?.trim().orEmpty()
                Toast.makeText(
                    this,
                    if (linkUrl.isEmpty()) "تحيد الرابط" else "تزاد الرابط",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    // ---------- النشر ----------

    private fun publish() {
        if (publishing) return
        val title = binding.etPostTitle.text?.toString()?.trim().orEmpty()
        val body = binding.etPostBody.text?.toString()?.trim().orEmpty()
        if (title.isEmpty() && body.isEmpty() && pickedImageUri == null && linkUrl.isEmpty()) {
            Toast.makeText(this, "كتب شي حاجة أو زيد صورة قبل النشر", Toast.LENGTH_SHORT).show()
            return
        }
        if (audience == AUDIENCE_GROUP && selectedGroup == null) {
            Toast.makeText(this, "اختار مجموعة قبل النشر", Toast.LENGTH_SHORT).show()
            return
        }
        val content = if (title.isEmpty()) body else if (body.isEmpty()) title else "$title\n$body"
        BadWordFilter.firstHit(this, content)?.let { hit ->
            Toast.makeText(this, "فيه كلمة ماشي مناسبة: «$hit». بدلها باش تنشر", Toast.LENGTH_SHORT).show()
            return
        }

        publishing = true
        binding.btnPublishPost.isEnabled = false
        binding.btnPublishPost.text = "كننشرو..."

        lifecycleScope.launch {
            var imageUrl = ""
            val uri = pickedImageUri
            if (uri != null) {
                val uploaded = ImageUploader.uploadImage(this@ComposePostActivity, uri)
                imageUrl = uploaded.getOrNull().orEmpty()
                if (imageUrl.isEmpty()) {
                    publishing = false
                    binding.btnPublishPost.isEnabled = true
                    binding.btnPublishPost.text = "نشر"
                    Toast.makeText(this@ComposePostActivity, "فشل رفع الصورة", Toast.LENGTH_SHORT).show()
                    return@launch
                }
            }

            val result = repository.createPost(
                content = content,
                imageUrl = imageUrl,
                category = category,
                groupId = if (audience == AUDIENCE_GROUP) selectedGroup?.id.orEmpty() else "",
                linkUrl = linkUrl,
                visibility = if (audience == AUDIENCE_FRIENDS) "friends" else "public"
            )

            publishing = false
            binding.btnPublishPost.isEnabled = true
            binding.btnPublishPost.text = "نشر"

            if (result.isSuccess) {
                setResult(Activity.RESULT_OK)
                Toast.makeText(this@ComposePostActivity, "تنشر المنشور", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(
                    this@ComposePostActivity,
                    com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(
                        result.exceptionOrNull() ?: Exception("فشل النشر")
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private companion object {
        const val AUDIENCE_PUBLIC = "public"
        const val AUDIENCE_FRIENDS = "friends"
        const val AUDIENCE_GROUP = "group"
    }
}
