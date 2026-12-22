package com.etudiantsdroitmaroc.app.ui.forum

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.remote.GroupRepository
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

/**
 * لائحة أعضاء المجموعة، للقراءة فقط: كل عضو كيشوف شكون معاه فالمجموعة.
 * الأدمين والمنشئ عندهم علامة "أدمين" حدا الاسم.
 */
object GroupMembersSheet {

    fun show(activity: AppCompatActivity, groupId: String) {
        val repository = GroupRepository()
        val dialog = BottomSheetDialog(activity)
        val density = activity.resources.displayMetrics.density

        val container = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_sheet_top)
            setPadding((16 * density).toInt(), (14 * density).toInt(), (16 * density).toInt(), (18 * density).toInt())
        }
        val title = TextView(activity).apply {
            text = activity.getString(R.string.group_members)
            setTextColor(ContextCompat.getColor(activity, R.color.navy_dark))
            textSize = 15f
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 0, 0, (10 * density).toInt())
        }
        container.addView(title)

        val list = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(activity).apply {
            addView(list)
            isFillViewport = true
        }
        container.addView(
            scroll,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (420 * density).toInt())
        )

        dialog.setContentView(container)
        (container.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)
        dialog.show()
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.behavior.skipCollapsed = true

        activity.lifecycleScope.launch {
            val group = repository.getGroup(groupId)
            val members = repository.getGroupMembers(groupId)
            val admins = buildSet {
                group?.creatorUid?.let { add(it) }
                group?.adminUids?.let { addAll(it) }
            }
            title.text = activity.getString(R.string.group_members_count, members.size)
            if (members.isEmpty()) {
                list.addView(TextView(activity).apply {
                    text = activity.getString(R.string.group_members_empty)
                    setTextColor(ContextCompat.getColor(activity, R.color.text_secondary))
                    textSize = 13f
                    setPadding(0, (12 * density).toInt(), 0, 0)
                })
                return@launch
            }
            members.forEach { member ->
                val row = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, (8 * density).toInt(), 0, (8 * density).toInt())
                }
                val avatar = de.hdodenhof.circleimageview.CircleImageView(activity).apply {
                    layoutParams = LinearLayout.LayoutParams((38 * density).toInt(), (38 * density).toInt())
                    setImageResource(R.drawable.ic_profile)
                }
                if (member.photoUrl.isNotEmpty()) {
                    Glide.with(activity).load(member.photoUrl).into(avatar)
                }
                row.addView(avatar)
                row.addView(TextView(activity).apply {
                    text = member.name
                    setTextColor(ContextCompat.getColor(activity, R.color.text_primary))
                    textSize = 14f
                    setPadding((12 * density).toInt(), 0, (8 * density).toInt(), 0)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                })
                if (admins.contains(member.uid)) {
                    row.addView(TextView(activity).apply {
                        text = activity.getString(R.string.group_admin_tag)
                        setTextColor(ContextCompat.getColor(activity, R.color.gold_brand))
                        textSize = 11f
                        setTypeface(typeface, Typeface.BOLD)
                    })
                }
                list.addView(row)
            }
        }
    }
}
