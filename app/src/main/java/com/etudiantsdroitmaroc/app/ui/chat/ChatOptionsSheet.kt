package com.etudiantsdroitmaroc.app.ui.chat

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.DialogChatOptionsBinding
import com.etudiantsdroitmaroc.app.databinding.ItemChatOptionBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * ورقة خيارات المحادثة، كتبان من زر النقط الثلاثة فالهيدر ديال المحادثة.
 * نفس العناصر اللي كانت فالقائمة القديمة، ولكن بشكل ورقة من تحت بحال التطبيقات الكبار.
 */
object ChatOptionsSheet {

    fun show(
        activity: AppCompatActivity,
        name: String,
        muted: Boolean,
        backgroundLabel: String,
        readReceipts: Boolean,
        onBackground: () -> Unit,
        onMute: () -> Unit,
        onReadReceipts: () -> Unit,
        onMedia: () -> Unit,
        onClear: () -> Unit,
        onReport: () -> Unit,
        onBlock: () -> Unit,
        onDelete: () -> Unit
    ) {
        val dialog = BottomSheetDialog(activity)
        val b = DialogChatOptionsBinding.inflate(LayoutInflater.from(activity))
        dialog.setContentView(b.root)
        (b.root.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)

        b.tvSheetSub.text = name

        fun row(iconRes: Int, label: String, trailing: String, danger: Boolean, divider: Boolean, action: () -> Unit) {
            addRow(b.rowsContainer, iconRes, label, trailing, danger, divider) {
                dialog.dismiss()
                action()
            }
        }

        row(R.drawable.ic_palette, "تغيير الخلفية", backgroundLabel, false, false, onBackground)
        row(R.drawable.ic_bell, "كتم الإشعارات", if (muted) "مكتوم" else "", false, true, onMute)
        row(
            R.drawable.ic_tick_double,
            "إشعارات القراية",
            if (readReceipts) "مفعّلة" else "مطفية",
            false, true, onReadReceipts
        )
        row(R.drawable.ic_image, "وسائط وروابط ومستندات", "", false, true, onMedia)
        row(R.drawable.ic_trash, "مسح محتوى الدردشة", "", false, true, onClear)
        row(R.drawable.ic_flag, "إبلاغ", "", true, true, onReport)
        row(R.drawable.ic_block, "حظر", "", true, true, onBlock)
        row(R.drawable.ic_delete_forever, "حذف المحادثة", "", true, true, onDelete)

        dialog.show()
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.behavior.skipCollapsed = true
    }

    private fun addRow(
        parent: LinearLayout,
        iconRes: Int,
        label: String,
        trailing: String,
        danger: Boolean,
        divider: Boolean,
        onClick: () -> Unit
    ) {
        val row = ItemChatOptionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        row.divider.visibility = if (divider) View.VISIBLE else View.GONE
        row.icon.setImageResource(iconRes)
        val color = ContextCompat.getColor(
            parent.context,
            if (danger) R.color.red_accent else R.color.navy_dark
        )
        row.icon.setColorFilter(color)
        row.label.text = label
        row.label.setTextColor(color)
        row.trailing.text = trailing
        row.trailing.visibility = if (trailing.isBlank()) View.GONE else View.VISIBLE
        row.root.setOnClickListener { onClick() }
        parent.addView(row.root)
    }
}
