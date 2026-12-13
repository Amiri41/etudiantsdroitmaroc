package com.etudiantsdroitmaroc.app.ui.forum

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.data.remote.GroupRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityGroupSettingsBinding
import com.etudiantsdroitmaroc.app.utils.ImageUploader
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class GroupSettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGroupSettingsBinding
    private val repository = GroupRepository()
    private lateinit var groupId: String
    private lateinit var memberAdapter: GroupMemberAdapter
    private var pickedIconUri: Uri? = null

    // آخر حالة محفوظة: الزر الذهبي كيتقفل حتى يتبدل شي حاجة
    private var originalName = ""
    private var originalDescription = ""

    private val pickIconLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedIconUri = uri
            Glide.with(this).load(uri).into(binding.ivGroupIconPreview)
            updateSaveState()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        groupId = intent.getStringExtra("groupId") ?: return
        binding.header.tvHeaderTitle.text = "إعدادات المجموعة"
        binding.header.btnHeaderBack.visibility = android.view.View.VISIBLE
        binding.header.btnHeaderBack.setOnClickListener { finish() }
        // ما كاينش بحث فهاد الشاشة
        binding.header.btnHeaderSearch.visibility = android.view.View.GONE

        memberAdapter = GroupMemberAdapter(
            emptyList(),
            onRemove = { member -> confirmRemoveMember(member) },
            onLongPress = { member -> confirmPromote(member) }
        )
        binding.rvMembers.layoutManager = LinearLayoutManager(this)
        binding.rvMembers.adapter = memberAdapter

        binding.btnChangeIcon.setOnClickListener { pickIconLauncher.launch("image/*") }

        // كل تبديل فالخانات كيحدث حالة زر الحفظ
        val onEdit = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = updateSaveState()
            override fun afterTextChanged(s: android.text.Editable?) {}
        }
        binding.etGroupName.addTextChangedListener(onEdit)
        binding.etGroupDescription.addTextChangedListener(onEdit)
        updateSaveState()
        binding.btnSaveGroupInfo.setOnClickListener { saveGroupInfo() }
        binding.btnDeleteGroup.setOnClickListener { confirmDeleteGroup() }

        loadGroupInfo()
        loadMembers()
    }

    private fun loadGroupInfo() {
        lifecycleScope.launch {
            val group = repository.getGroup(groupId) ?: return@launch
            binding.etGroupName.setText(group.name)
            binding.etGroupDescription.setText(group.description)
            originalName = group.name.trim()
            originalDescription = group.description.trim()
            if (group.iconUrl.isNotEmpty()) {
                Glide.with(this@GroupSettingsActivity).load(group.iconUrl).into(binding.ivGroupIconPreview)
            }
            // شارة "أدمن" حدى المنشئ والأدمينات
            memberAdapter.setAdmins((listOf(group.creatorUid) + group.adminUids).toSet())
            updateSaveState()
        }
    }

    /** الزر الذهبي كيتفعل غير ملي كيتبدل شي حاجة، وما كيبقاش بحال زر ميت */
    private fun updateSaveState() {
        if (!::memberAdapter.isInitialized) return
        val name = binding.etGroupName.text?.toString()?.trim().orEmpty()
        val desc = binding.etGroupDescription.text?.toString()?.trim().orEmpty()
        val changed = name != originalName || desc != originalDescription || pickedIconUri != null
        binding.btnSaveGroupInfo.isEnabled = changed
        binding.btnSaveGroupInfo.alpha = if (changed) 1f else 0.45f
    }

    private fun loadMembers() {
        lifecycleScope.launch {
            try {
                val members = repository.getGroupMembers(groupId)
                memberAdapter.updateData(members)
                binding.tvMembersCount.text = members.size.toString()
                checkPendingRequests()
            } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(this@GroupSettingsActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveGroupInfo() {
        val name = binding.etGroupName.text?.toString()?.trim().orEmpty()
        val description = binding.etGroupDescription.text?.toString()?.trim().orEmpty()
        if (name.isEmpty()) {
            Toast.makeText(this, "أدخل اسم المجموعة", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val button = binding.btnSaveGroupInfo
            val label = button.text
            button.isEnabled = false
            button.text = "جارٍ الحفظ..."
            var iconUrl = ""
            val iconUri = pickedIconUri
            try {
                if (iconUri != null) {
                    val result = ImageUploader.uploadImage(this@GroupSettingsActivity, iconUri)
                    iconUrl = result.getOrNull() ?: ""
                }
                repository.updateGroupInfo(groupId, name, description, iconUrl)
                // من بعد الحفظ: هادي هي الحالة الجديدة، والزر كيرجع مقفول
                originalName = name
                originalDescription = description
                pickedIconUri = null
                Toast.makeText(this@GroupSettingsActivity, "تم الحفظ ✅", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(this@GroupSettingsActivity, "فشل الحفظ: ${com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e)}", Toast.LENGTH_SHORT).show()
            } finally {
                button.text = label
                updateSaveState()
            }
        }
    }

    /** ترقية عضو لأدمين (ضغطة طويلة على الاسم) */
    private fun confirmPromote(member: UserProfile) {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("ترقية لأدمين")
            .setMessage("هل تريد جعل ${member.name} أدمن في المجموعة؟")
            .setPositiveButton("اجعله أدمن") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repository.promoteToAdmin(groupId, member.uid)
                        Toast.makeText(this@GroupSettingsActivity, "تمت الترقية إلى أدمن", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(this@GroupSettingsActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    /** طلبات الانضمام: الأدمين كيقبل ولا كيرفض */
    private fun checkPendingRequests() {
        lifecycleScope.launch {
            try {
                val group = repository.getGroup(groupId) ?: return@launch
                if (group.pendingUids.isEmpty()) return@launch
                if (!repository.isGroupAdmin(group)) return@launch
                val uids = group.pendingUids
                val labels = ArrayList<String>()
                for (uid in uids) {
                    var name = uid
                    try {
                        val doc = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                            .collection("users").document(uid).get().await()
                        name = doc.getString("name") ?: doc.getString("displayName") ?: uid
                    } catch (_: Exception) {
                    }
                    labels.add(name)
                }
                AlertDialog.Builder(this@GroupSettingsActivity)
                    .setTitle("طلبات الانضمام (${uids.size})")
                    .setItems(labels.toTypedArray()) { _, which -> askApprove(uids[which], labels[which]) }
                    .setNegativeButton("لاحقا", null)
                    .show()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
            }
        }
    }

    private fun askApprove(uid: String, name: String) {
        AlertDialog.Builder(this)
            .setTitle(name)
            .setMessage("هل تقبل هذا العضو في المجموعة؟")
            .setPositiveButton("قبول") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repository.approveMember(groupId, uid)
                        loadMembers()
                        Toast.makeText(this@GroupSettingsActivity, "تم قبول العضو", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(this@GroupSettingsActivity, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("رفض") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repository.rejectMember(groupId, uid)
                        loadMembers()
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                    }
                }
            }
            .show()
    }

    private fun confirmRemoveMember(member: UserProfile) {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("حظر العضو")
            .setMessage("هل تريد إزالة ${member.name} من المجموعة؟")
            .setPositiveButton("إزالة") { _, _ ->
                lifecycleScope.launch {
                    repository.removeMember(groupId, member.uid)
                    loadMembers()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun confirmDeleteGroup() {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("حذف المجموعة")
            .setMessage("سيتم حذف المجموعة وكل رسائلها نهائيا، بلا رجعة. هل أنت متأكد؟")
            .setPositiveButton("حذف نهائيا") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repository.deleteGroup(groupId)
                        Toast.makeText(this@GroupSettingsActivity, "تم حذف المجموعة", Toast.LENGTH_SHORT).show()
                        setResult(RESULT_OK)
                        finish()
                    } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(this@GroupSettingsActivity, "فشل الحذف: ${com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e)}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }
}
