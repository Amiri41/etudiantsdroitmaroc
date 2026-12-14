package com.etudiantsdroitmaroc.app.ui.forum

import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.databinding.SheetGroupMemberBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * شيت أفعال العضو فالمجموعة (بحال واتساب):
 * مشاهدة البروفيل، إضافة كأدمن (غير للأدمينات ولعضو ماشي أدمين)، إزالة من المجموعة، حظر نهائي.
 * الإزالة والحظر ما كيبانوش للمالك ولا لراس المستعمل، وكيتطلب تأكيد قبل ما يتنفذو.
 */
object GroupMemberSheet {

    fun show(
        activity: AppCompatActivity,
        member: UserProfile,
        isMemberAdmin: Boolean,
        viewerIsAdmin: Boolean,
        isSelf: Boolean,
        isOwner: Boolean,
        onProfile: () -> Unit,
        onPromote: () -> Unit,
        onRemove: () -> Unit,
        onBlock: () -> Unit,
        onReport: () -> Unit
    ) {
        val dialog = BottomSheetDialog(activity)
        val b = SheetGroupMemberBinding.inflate(LayoutInflater.from(activity))
        dialog.setContentView(b.root)

        b.tvMemberName.text = member.name
        b.tvMemberRole.text = if (isMemberAdmin) "أدمين فالمجموعة" else "عضو فالمجموعة"
        if (member.photoUrl.isNotEmpty()) {
            Glide.with(activity).load(member.photoUrl).into(b.ivMemberAvatar)
        }

        // ما كيتزادش أدمين غير من طرف أدمين، ولعضو ماشي أدمين، وماشي المالك ولا راس المستعمل
        val canPromote = viewerIsAdmin && !isMemberAdmin && !isOwner && !isSelf
        // الإزالة والحظر: غير للأدمينات، وما كيديروش على المالك ولا على راس المستعمل
        val canManage = viewerIsAdmin && !isOwner && !isSelf
        b.rowPromote.visibility = if (canPromote) View.VISIBLE else View.GONE
        b.rowRemove.visibility = if (canManage) View.VISIBLE else View.GONE
        b.rowBlock.visibility = if (canManage) View.VISIBLE else View.GONE
        b.dividerManage.visibility = if (canManage) View.VISIBLE else View.GONE
        // الإبلاغ: أي واحد يقدر يبلغ على شي عضو آخر
        b.rowReport.visibility = if (isSelf) View.GONE else View.VISIBLE
        b.dividerReport.visibility = if (isSelf) View.GONE else View.VISIBLE

        b.btnSheetClose.setOnClickListener { dialog.dismiss() }
        b.rowProfile.setOnClickListener { dialog.dismiss(); onProfile() }
        b.rowPromote.setOnClickListener { dialog.dismiss(); onPromote() }
        b.rowRemove.setOnClickListener { dialog.dismiss(); onRemove() }
        b.rowBlock.setOnClickListener { dialog.dismiss(); onBlock() }
        b.rowReport.setOnClickListener { dialog.dismiss(); onReport() }
        dialog.show()
    }
}
