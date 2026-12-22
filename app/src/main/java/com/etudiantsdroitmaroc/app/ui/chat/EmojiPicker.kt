package com.etudiantsdroitmaroc.app.ui.chat

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * لوحة الرموز التعبيرية: أقسام (وجوه، أيدي وأشخاص، قلوب ورموز، أشياء وطبيعة، أعلام)
 * وسطر «المستعملة مؤخرا» اللي كيتسجل فالجهاز.
 *
 * السلوك: الكيبورد كيتخبى ملي تتفتح اللوحة باش ما تتحركش الشاشة، واللوحة كتبقى محلولة
 * باش يتزادو بزاف ديال الرموز فوق بعضهم. كل ضغطة كتزيد الرمز فبلاصة المؤشر.
 */
object EmojiPicker {

    private const val PREFS = "emoji_prefs"
    private const val KEY_RECENT = "recent"
    private const val MAX_RECENT = 24

    data class Category(val id: String, val label: String, val emojis: List<String>)

    private val CATEGORIES = listOf(
        Category(
            "faces", "وجوه",
            listOf(
                "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣", "🙂", "🙃", "😉", "😊",
                "😇", "🥰", "😍", "🤩", "😘", "😗", "😚", "😙", "🥲", "😋", "😛", "😜",
                "🤪", "😝", "🤑", "🤗", "🤭", "🤫", "🤔", "🤐", "🤨", "😐", "😑", "😶",
                "😏", "😒", "🙄", "😬", "😮‍💨", "🤥", "😌", "😔", "😪", "🤤", "😴", "😷",
                "🤒", "🤕", "🤢", "🤮", "🥵", "🥶", "😵", "🤯", "🤠", "🥳", "😎", "🤓",
                "🧐", "😕", "😟", "🙁", "😮", "😯", "😲", "😳", "🥺", "😦", "😧", "😨",
                "😰", "😥", "😢", "😭", "😱", "😖", "😣", "😞", "😓", "😩", "😫", "🥱",
                "😤", "😡", "😠", "🤬", "😈", "👿", "💀", "💩", "🤡", "👻", "👽", "🤖"
            )
        ),
        Category(
            "hands", "أيدي وأشخاص",
            listOf(
                "👍", "👎", "👌", "🤌", "🤏", "✌️", "🤞", "🤟", "🤘", "🤙", "👈", "👉",
                "👆", "👇", "☝️", "👋", "🤚", "🖐️", "✋", "🖖", "👏", "🙌", "🤝", "🙏",
                "💪", "🦾", "✍️", "💅", "🤳", "🫶", "👀", "👁️", "🧠", "🫀", "👶", "🧒",
                "👦", "👧", "🧑", "👨", "👩", "🧓", "👴", "👵", "👮", "🕵️", "💂", "👷",
                "🧑‍⚖️", "🧑‍🏫", "🧑‍🎓", "🧑‍💻", "🧑‍🔧", "🧑‍🍳", "🤵", "👰", "🦸", "🦹",
                "🧕", "👳", "👲", "🤲", "🫱", "🫲", "🫳", "🫴"
            )
        ),
        Category(
            "symbols", "قلوب ورموز",
            listOf(
                "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "💔", "❣️", "💕",
                "💞", "💓", "💗", "💖", "💘", "💝", "💟", "☮️", "✝️", "☪️", "🕉️", "✡️",
                "🔯", "🕎", "☸️", "⚛️", "♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏",
                "♐", "♑", "♒", "♓", "⛎", "💯", "🔥", "⭐", "🌟", "✨", "⚡", "☄️",
                "💥", "💫", "🎉", "🎊", "🎈", "🎁", "🏆", "🥇", "🥈", "🥉", "🎯", "✅",
                "❌", "⭕", "❗", "❓", "⚠️", "💡", "📌", "🔗", "🔔", "🔒", "🔑", "♻️"
            )
        ),
        Category(
            "things", "أشياء وطبيعة",
            listOf(
                "📚", "📖", "📝", "📄", "📑", "🗂️", "📁", "📅", "⏰", "⌛", "💼", "🎓",
                "⚖️", "🏛️", "🏫", "📢", "📣", "🔍", "🖊️", "🖋️", "✒️", "📎", "📏", "📐",
                "💻", "📱", "🖥️", "⌨️", "🖨️", "📷", "🎥", "🎧", "🎵", "🎶", "📺", "📻",
                "☕", "🍵", "🥤", "🍽️", "🌙", "☀️", "🌤️", "⛅", "🌧️", "⛈️", "❄️", "🌈",
                "🌹", "🌸", "🌺", "🌻", "🌷", "🌿", "🍀", "🌴", "🌵", "🌊", "🏔️", "🏖️",
                "🚗", "🚕", "🚌", "🚑", "✈️", "🚀", "⚽", "🏀", "🎾", "🏋️", "🏃", "🚶",
                "🐱", "🐶", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🦁", "🐮", "🐷", "🐔"
            )
        ),
        Category(
            "flags", "أعلام",
            listOf(
                "🇲🇦", "🇩🇿", "🇹🇳", "🇱🇾", "🇪🇬", "🇸🇦", "🇦🇪", "🇶🇦", "🇰🇼", "🇧🇭",
                "🇴🇲", "🇯🇴", "🇱🇧", "🇸🇾", "🇮🇶", "🇵🇸", "🇾🇪", "🇸🇩", "🇲🇷", "🇸🇴",
                "🇫🇷", "🇪🇸", "🇩🇪", "🇮🇹", "🇬🇧", "🇺🇸", "🇨🇦", "🇧🇪", "🇳🇱", "🇨🇭",
                "🇹🇷", "🇵🇹", "🇸🇪", "🇳🇴", "🇩🇰", "🇬🇷", "🇷🇺", "🇨🇳", "🇯🇵", "🇰🇷",
                "🇮🇳", "🇧🇷", "🇦🇷", "🇲🇽", "🇦🇺", "🇿🇦", "🏳️", "🏴", "🏁", "🚩"
            )
        )
    )

    fun show(activity: AppCompatActivity, target: android.widget.EditText?, onPick: (String) -> Unit) {
        // الكيبورد كيتخبى قبل ما تبان اللوحة، باش الشيت ما يتحركش ويبقى ثابت
        try {
            val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            val token = activity.currentFocus?.windowToken
            if (token != null) imm.hideSoftInputFromWindow(token, 0)
        } catch (_: Exception) {
        }

        val dialog = BottomSheetDialog(activity)
        val root = LayoutInflater.from(activity).inflate(R.layout.sheet_emoji, null)
        dialog.setContentView(root)

        val recents = loadRecent(activity)
        val list = root.findViewById<RecyclerView>(R.id.rvEmoji)
        val tabs = root.findViewById<android.widget.LinearLayout>(R.id.llEmojiTabs)
        root.findViewById<View>(R.id.btnEmojiClose).setOnClickListener { dialog.dismiss() }

        val rows = ArrayList<Row>()
        if (recents.isNotEmpty()) {
            rows.add(Row.Header("المستعملة مؤخرا", "recent"))
            recents.forEach { rows.add(Row.Emoji(it)) }
        }
        CATEGORIES.forEach { category ->
            rows.add(Row.Header(category.label, category.id))
            category.emojis.forEach { rows.add(Row.Emoji(it)) }
        }

        val adapter = EmojiAdapter(rows) { emoji ->
            onPick(emoji)
            saveRecent(activity, emoji)
            // اللوحة كتسد باش تبان خانة الكتابة بالرمز اللي تزاد، والكيبورد كيرجع
            dialog.dismiss()
            target?.let { et ->
                et.requestFocus()
                et.post {
                    val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.showSoftInput(et, InputMethodManager.SHOW_IMPLICIT)
                }
            }
        }
        val glm = GridLayoutManager(activity, 8)
        glm.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int =
                if (position in rows.indices && rows[position] is Row.Header) 8 else 1
        }
        list.layoutManager = glm
        list.adapter = adapter
        list.itemAnimator = null

        // أزرار الأقسام: كتنزل للقسم فالشبكة
        val density = activity.resources.displayMetrics.density
        CATEGORIES.forEach { category ->
            val chip = TextView(activity).apply {
                text = category.label
                textSize = 12.5f
                setTextColor(ContextCompat.getColor(activity, R.color.text_primary))
                setBackgroundResource(R.drawable.bg_chip)
                setPadding((11 * density).toInt(), (5 * density).toInt(), (11 * density).toInt(), (5 * density).toInt())
                val lp = android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.marginEnd = (6 * density).toInt()
                layoutParams = lp
                setOnClickListener {
                    val index = rows.indexOfFirst { it is Row.Header && it.id == category.id }
                    if (index >= 0) {
                        (list.layoutManager as? GridLayoutManager)?.scrollToPositionWithOffset(index, 0)
                    }
                }
            }
            tabs.addView(chip)
        }

        dialog.show()
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.behavior.skipCollapsed = true
    }

    private sealed class Row {
        data class Header(val title: String, val id: String) : Row()
        data class Emoji(val emoji: String) : Row()
    }

    private class EmojiAdapter(
        private val rows: List<Row>,
        private val onPick: (String) -> Unit
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        override fun getItemViewType(position: Int) = if (rows[position] is Row.Header) 0 else 1
        override fun getItemCount() = rows.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val density = parent.resources.displayMetrics.density
            return if (viewType == 0) {
                val tv = TextView(parent.context).apply {
                    setTextColor(ContextCompat.getColor(parent.context, R.color.text_secondary))
                    textSize = 12f
                    gravity = Gravity.START
                    setPadding((6 * density).toInt(), (12 * density).toInt(), (6 * density).toInt(), (4 * density).toInt())
                }
                HeaderVH(tv)
            } else {
                val tv = TextView(parent.context).apply {
                    textSize = 24f
                    gravity = Gravity.CENTER
                    setPadding(0, (7 * density).toInt(), 0, (7 * density).toInt())
                }
                EmojiVH(tv)
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            when (val row = rows[position]) {
                is Row.Header -> (holder as HeaderVH).tv.apply { text = row.title }
                is Row.Emoji -> (holder as EmojiVH).tv.apply {
                    text = row.emoji
                    setOnClickListener { onPick(row.emoji) }
                }
            }
        }

        class HeaderVH(val tv: TextView) : RecyclerView.ViewHolder(tv)
        class EmojiVH(val tv: TextView) : RecyclerView.ViewHolder(tv)
    }

    private fun loadRecent(context: Context): List<String> {
        val raw = try {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_RECENT, "") ?: ""
        } catch (_: Exception) {
            ""
        }
        return raw.split("\u0001").filter { it.isNotBlank() }
    }

    private fun saveRecent(context: Context, emoji: String) {
        try {
            val current = loadRecent(context).toMutableList()
            current.remove(emoji)
            current.add(0, emoji)
            while (current.size > MAX_RECENT) current.removeAt(current.size - 1)
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_RECENT, current.joinToString("\u0001")).apply()
        } catch (_: Exception) {
        }
    }
}
