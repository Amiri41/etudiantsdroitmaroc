package com.etudiantsdroitmaroc.app.ui.chat

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.GridLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.databinding.DialogChatBackgroundBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * خلفيات المحادثة: نفس الخلفيات الموجودة فالتطبيق، والخاتم الذهبي على المختارة.
 * الخلفية كتبان غير عند صاحب الحساب.
 */
object ChatBackgroundSheet {

    fun show(activity: AppCompatActivity, currentKey: String, onPick: (String) -> Unit) {
        val dialog = BottomSheetDialog(activity)
        val b = DialogChatBackgroundBinding.inflate(android.view.LayoutInflater.from(activity))
        dialog.setContentView(b.root)
        (b.root.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)

        val density = activity.resources.displayMetrics.density
        var selected = ChatWallpapers.find(currentKey)?.key ?: "default"
        val rings = HashMap<String, View>()

        ChatWallpapers.all.forEach { wp ->
            val card = FrameLayout(activity).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = (96 * density).toInt()
                    height = (92 * density).toInt()
                    setMargins(
                        (6 * density).toInt(), (6 * density).toInt(),
                        (6 * density).toInt(), (6 * density).toInt()
                    )
                }
                outlineProvider = object : ViewOutlineProvider() {
                    override fun getOutline(view: View, outline: android.graphics.Outline) {
                        outline.setRoundRect(0, 0, view.width, view.height, 16 * density)
                    }
                }
                clipToOutline = true
            }

            val preview = View(activity)
            if (wp.drawableRes != 0) {
                preview.background = ContextCompat.getDrawable(activity, wp.drawableRes)
            } else {
                preview.setBackgroundColor(ContextCompat.getColor(activity, R.color.off_white))
            }
            card.addView(
                preview,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )

            val ring = View(activity).apply { setBackgroundResource(R.drawable.bg_swatch_selected) }
            ring.visibility = if (wp.key == selected) View.VISIBLE else View.GONE
            card.addView(
                ring,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ).apply { gravity = Gravity.CENTER }
            )
            rings[wp.key] = ring

            card.setOnClickListener {
                selected = wp.key
                rings.forEach { (key, view) ->
                    view.visibility = if (key == selected) View.VISIBLE else View.GONE
                }
            }
            b.wallpaperGrid.addView(card)
        }

        b.btnDone.setOnClickListener {
            dialog.dismiss()
            onPick(selected)
        }

        dialog.show()
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.behavior.skipCollapsed = true
    }
}
