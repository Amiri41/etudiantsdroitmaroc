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
import com.etudiantsdroitmaroc.app.R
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
    /** كنمنعو الـ listener من الحفظ ملي كنعمر <-- القيمة من السيرفر */
    private var joinModeReady = false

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

        memberAdapter = GroupMemberAdapter(emptyList()) { member -> showMemberSheet(member) }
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
        // طريقة الانضمام: كتبدل فورا (ماشي مع زر الحفظ) — الأدمين كيشوف النتيجة ديريكت
        binding.cbManualJoin.setOnCheckedChangeListener { _, checked ->
            if (joinModeReady) saveJoinMode(checked)
        }
        renderJoinModeHint(true)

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
            // طريقة الانضمام الحالية: من joinMode، وإلا من isPrivate للمجموعات القديمة
            binding.cbManualJoin.isChecked = group.manualJoin
            renderJoinModeHint(group.manualJoin)
            joinModeReady = true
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
                loadPendingRequests()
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

    /**
     * شيت أفعال العضو: بروفيل، إضافة كأدمن، إزالة، حظر نهائي.
     * كل فعل كيبان ولا كيتخبى حسب وثيقة المجموعة: الأدمينات، المالك، وراس المستعمل.
     */
    private fun showMemberSheet(member: UserProfile) {
        lifecycleScope.launch {
            val group = try {
                repository.getGroup(groupId)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                null
            }
            val myUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
            if (group == null) {
                GroupMemberSheet.show(
                    this@GroupSettingsActivity, member,
                    isMemberAdmin = false, viewerIsAdmin = false,
                    isSelf = member.uid == myUid, isOwner = false,
                    onProfile = { openMemberProfile(member) },
                    onPromote = {}, onRemove = {}, onBlock = {},
                    onReport = { reportMember(member) }
                )
                return@launch
            }
            val isMemberAdmin = group.creatorUid == member.uid || group.adminUids.contains(member.uid)
            GroupMemberSheet.show(
                this@GroupSettingsActivity, member,
                isMemberAdmin = isMemberAdmin,
                viewerIsAdmin = repository.isGroupAdmin(group),
                isSelf = member.uid == myUid,
                isOwner = member.uid == group.creatorUid,
                onProfile = { openMemberProfile(member) },
                onPromote = { confirmPromote(member) },
                onRemove = { confirmRemoveMember(member) },
                onBlock = { confirmBlockMember(member) },
                onReport = { reportMember(member) }
            )
        }
    }

    /** الإبلاغ: كيمشي لنفس مسار الإبلاغ اللي فالتطبيق (نافذة الأسباب + تسجيل البلاغ) */
    private fun reportMember(member: UserProfile) {
        com.etudiantsdroitmaroc.app.ui.moderation.ReportDialog.show(
            this, lifecycleScope,
            targetType = "user",
            targetId = member.uid,
            targetOwnerUid = member.uid,
            targetOwnerName = member.name,
            targetPath = "users/${member.uid}"
        )
    }

    private fun openMemberProfile(member: UserProfile) {
        startActivity(
            android.content.Intent(this, com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity::class.java)
                .putExtra("uid", member.uid)
        )
    }

    /** حظر نهائي: كيتحيد من المجموعة وكيتحظر من التطبيق كامل، بتأكيد */
    private fun confirmBlockMember(member: UserProfile) {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("حظر نهائي")
            .setMessage("غادي يتحيد ${member.name} من المجموعة ويتحظر من التطبيق: ما غاديش يشوف منشوراتك ولا يقدر يصيفط ليك. هادشي ما كاينش فيه رجوع.")
            .setPositiveButton("حظر نهائي") { _, _ ->
                lifecycleScope.launch {
                    try {
                        com.etudiantsdroitmaroc.app.data.remote.ChatRepository().blockUser(member.uid)
                        repository.removeMember(groupId, member.uid)
                        Toast.makeText(this@GroupSettingsActivity, "تحظر وتحيّد من المجموعة", Toast.LENGTH_SHORT).show()
                        loadMembers()
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        Toast.makeText(
                            this@GroupSettingsActivity,
                            com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    /** ترقية عضو لأدمين (من شيت الأفعال) */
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

    /** شرح طريقة الانضمام تحت الخانة */
    private fun renderJoinModeHint(manual: Boolean) {
        binding.tvJoinModeHint.setText(
            if (manual) R.string.group_join_mode_hint_manual else R.string.group_join_mode_hint_auto
        )
    }

    /** تبديل طريقة الانضمام (الأدمين فقط، والقواعد كتتحقق من هادشي) */
    private fun saveJoinMode(manual: Boolean) {
        lifecycleScope.launch {
            try {
                repository.setJoinMode(groupId, manual)
                renderJoinModeHint(manual)
                Toast.makeText(this@GroupSettingsActivity, "تبدلت طريقة الانضمام ✅", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                // رجعنا الخانة لحالتها باش ما تبقاش كتقول حاجة ما تحفظاتش
                joinModeReady = false
                binding.cbManualJoin.isChecked = !manual
                joinModeReady = true
                Toast.makeText(
                    this@GroupSettingsActivity,
                    com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * طلبات الانضمام: كتتحمل غير إلا كنت أدمين وعندك طلبات.
     * الاسم والصورة كيتقراو من users/{uid} — قراية وحدة لكل طالب، ومحدودة.
     */
    private fun loadPendingRequests() {
        lifecycleScope.launch {
            try {
                val group = repository.getGroup(groupId) ?: return@launch
                val pending = group.pendingUids
                if (!repository.isGroupAdmin(group)) {
                    binding.pendingBlock.visibility = android.view.View.GONE
                    return@launch
                }
                binding.pendingBlock.visibility = android.view.View.VISIBLE
                binding.tvPendingTitle.text = getString(R.string.group_pending_title, pending.size)
                val rows = binding.llPending
                rows.removeAllViews()
                binding.tvPendingEmpty.visibility =
                    if (pending.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                if (pending.isEmpty()) return@launch
                val profiles = repository.getPendingProfiles(group)
                val byUid = profiles.associateBy { it.uid }
                pending.forEach { uid ->
                    val profile = byUid[uid]
                    val row = com.etudiantsdroitmaroc.app.databinding.ItemJoinRequestBinding
                        .inflate(layoutInflater, rows, false)
                    row.tvRequesterName.text = profile?.name?.takeIf { it.isNotBlank() } ?: uid
                    if (!profile?.photoUrl.isNullOrBlank()) {
                        Glide.with(this@GroupSettingsActivity)
                            .load(profile?.photoUrl)
                            .into(row.ivRequesterPhoto)
                    }
                    row.btnApprove.setOnClickListener { answerRequest(uid, approve = true) }
                    row.btnReject.setOnClickListener { answerRequest(uid, approve = false) }
                    rows.addView(row.root)
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
            }
        }
    }

    /** قبول ولا رفض طلب: كيتحدث العضو/الطلب فالمجموعة، ومن بعد كنعاودو نقراو */
    private fun answerRequest(uid: String, approve: Boolean) {
        lifecycleScope.launch {
            try {
                if (approve) repository.approveMember(groupId, uid)
                else repository.rejectMember(groupId, uid)
                Toast.makeText(
                    this@GroupSettingsActivity,
                    if (approve) R.string.group_pending_approved_toast else R.string.group_pending_rejected_toast,
                    Toast.LENGTH_SHORT
                ).show()
                loadMembers()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(
                    this@GroupSettingsActivity,
                    com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun confirmRemoveMember(member: UserProfile) {
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.Builder(this)
            .setTitle("إزالة من المجموعة")
            .setMessage("غادي يتحيد ${member.name} من المجموعة وماغاديش يقدر يقرا ولا يكتب فيها. تقدر تعاود تضيفو من بعد. واش متأكد؟")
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
