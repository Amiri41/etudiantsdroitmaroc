package com.etudiantsdroitmaroc.app.utils

import android.app.Activity
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import com.etudiantsdroitmaroc.app.databinding.DialogSharePostBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * ورقة المشاركة: واتساب / تطبيقات أخرى + معاينة النص اللي غادي يتصيفط.
 * نفس الورقة فكارط المنشور وفصفحة المنشور، والنص واحد فالجوج.
 */
object ShareSheet {

    fun show(activity: Activity, content: String) {
        val text = ShareHelper.postText(content)
        val dialog = BottomSheetDialog(activity)
        val b = DialogSharePostBinding.inflate(LayoutInflater.from(activity))
        dialog.setContentView(b.root)
        (b.root.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)

        b.tvPreview.text = text

        b.rowWhatsapp.setOnClickListener {
            dialog.dismiss()
            ShareHelper.toWhatsApp(activity, text)
        }
        b.rowFacebook.setOnClickListener {
            dialog.dismiss()
            ShareHelper.toFacebook(activity, text)
        }
        b.rowOther.setOnClickListener {
            dialog.dismiss()
            ShareHelper.toOther(activity, text)
        }

        dialog.show()
    }
}
