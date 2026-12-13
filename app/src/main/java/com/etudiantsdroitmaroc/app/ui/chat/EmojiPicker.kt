package com.etudiantsdroitmaroc.app.ui.chat

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.etudiantsdroitmaroc.app.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * ورقة الرموز التعبيرية: شبكة بسيطة بلا أي مكتبة زايدة.
 * الضغطة على رمز كتزيدو فخانة الكتابة فالموضع اللي كاين فيه المؤشر، والورقة كتبقى محلولة باش يزيد أكثر من واحد.
 */
object EmojiPicker {

    private val EMOJI = listOf(
        "😀", "😁", "😂", "🤣", "😊", "😍", "😘", "😎",
        "🤔", "😅", "😉", "🙃", "😴", "😢", "😭", "😡",
        "🤯", "😱", "🥳", "🤗", "😇", "😌", "🙄", "😬",
        "👍", "👎", "👏", "🙏", "💪", "✌️", "👌", "🤝",
        "👋", "🙌", "👀", "🧠", "❤️", "🧡", "💛", "💚",
        "💙", "💜", "🖤", "💔", "💯", "🔥", "⭐", "✨",
        "🎉", "🎊", "🎁", "🏆", "🥇", "📌", "📚", "📖",
        "⚖️", "📝", "✍️", "📄", "📑", "🗂️", "💼", "🎓",
        "🏛️", "✅", "❌", "⚠️", "❓", "❗", "💡", "⏰",
        "📅", "📍", "🔗", "☕", "🍵", "🌙", "☀️", "🌹",
        "🌸", "🌿", "🐱", "🐶", "💰", "💳", "📱", "💻",
        "📸", "🎥", "🎵", "🚀", "⚽", "🌍", "🙏🏻", "🫡"
    )

    fun show(activity: AppCompatActivity, onPick: (String) -> Unit) {
        val dialog = BottomSheetDialog(activity)
        val density = activity.resources.displayMetrics.density

        val container = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_sheet_top)
            setPadding((14 * density).toInt(), (10 * density).toInt(), (14 * density).toInt(), (16 * density).toInt())
        }

        container.addView(TextView(activity).apply {
            text = activity.getString(R.string.chat_emoji_title)
            setTextColor(ContextCompat.getColor(activity, R.color.navy_dark))
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            setPadding((4 * density).toInt(), (4 * density).toInt(), (4 * density).toInt(), (10 * density).toInt())
        })

        val grid = GridLayout(activity).apply {
            columnCount = 8
            alignmentMode = GridLayout.ALIGN_BOUNDS
        }
        EMOJI.forEach { emoji ->
            grid.addView(TextView(activity).apply {
                text = emoji
                textSize = 22f
                gravity = Gravity.CENTER
                setPadding(0, (6 * density).toInt(), 0, (6 * density).toInt())
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                }
                setOnClickListener { onPick(emoji) }
            })
        }

        val scroll = ScrollView(activity).apply {
            addView(grid)
            isFillViewport = true
        }
        container.addView(
            scroll,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (300 * density).toInt())
        )

        dialog.setContentView(container)
        (container.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)
        dialog.show()
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.behavior.skipCollapsed = true
    }
}
