package com.etudiantsdroitmaroc.app.ui.chat

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.util.Patterns
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.ChatMessage
import com.etudiantsdroitmaroc.app.databinding.DialogChatMediaBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * وسائط وروابط ومستندات ديال المحادثة: الصور من الرسائل، الروابط اللي فالنصوص، والملفات.
 * ما محتاجة حتى حقل جديد فقاعدة البيانات: كلشي كيتقرا من الرسائل اللي كاينين.
 */
object ChatMediaSheet {

    fun show(activity: AppCompatActivity, threadId: String, loaded: List<ChatMessage>) {
        val dialog = BottomSheetDialog(activity)
        val b = DialogChatMediaBinding.inflate(android.view.LayoutInflater.from(activity))
        dialog.setContentView(b.root)
        (b.root.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)
        b.tvMediaSub.text = "كلشي اللي تصيفط فهاد المحادثة"

        val links = linksOf(loaded)
        addSection(activity, b.mediaContainer, "الروابط")
        if (links.isEmpty()) {
            addEmpty(activity, b.mediaContainer)
        } else {
            links.forEach { link -> addLink(activity, b.mediaContainer, link) }
        }

        val mediaHeader = addSection(activity, b.mediaContainer, "الوسائط")
        val mediaGrid = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        b.mediaContainer.addView(mediaGrid)

        val docsHeader = addSection(activity, b.mediaContainer, "المستندات")
        val docsBox = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        b.mediaContainer.addView(docsBox)

        dialog.show()
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.behavior.skipCollapsed = true

        val messages = Firebase.firestore.collection("chat_threads").document(threadId)
            .collection("messages")

        activity.lifecycleScope.launch {
            val images = try {
                messages.whereEqualTo("type", "image").get().await()
                    .toObjects<ChatMessage>()
                    .filter { it.imageUrl.isNotEmpty() }
                    .sortedByDescending { it.sentAt }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                emptyList()
            }
            if (images.isEmpty()) addEmpty(activity, mediaGrid) else addImages(activity, mediaGrid, images)
            mediaHeader.text = "الوسائط (${images.size})"

            val docs = try {
                messages.whereIn("type", listOf("document", "file")).get().await()
                    .toObjects<ChatMessage>()
                    .sortedByDescending { it.sentAt }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                emptyList()
            }
            if (docs.isEmpty()) addEmpty(activity, docsBox) else docs.forEach { d ->
                addLink(activity, docsBox, d.text.ifBlank { "مستند" })
            }
            docsHeader.text = "المستندات (${docs.size})"
        }
    }

    private fun linksOf(messages: List<ChatMessage>): List<String> =
        messages.asSequence()
            .filter { it.type == "text" && it.text.isNotBlank() }
            .flatMap { it.text.split(" ", "\n").asSequence() }
            .map { it.trim().trimEnd('.', ',', ')', ']') }
            .filter { it.isNotEmpty() && Patterns.WEB_URL.matcher(it).matches() }
            .distinct()
            .toList()

    private fun addSection(activity: AppCompatActivity, parent: LinearLayout, title: String): TextView {
        val tv = TextView(activity).apply {
            text = title
            textSize = 13.5f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(ContextCompat.getColor(activity, R.color.navy_dark))
            setPadding(0, (12 * activity.resources.displayMetrics.density).toInt(), 0, (6 * activity.resources.displayMetrics.density).toInt())
        }
        parent.addView(tv)
        return tv
    }

    private fun addEmpty(activity: AppCompatActivity, parent: LinearLayout) {
        parent.addView(TextView(activity).apply {
            text = "ما كاينش"
            textSize = 12.5f
            setTextColor(ContextCompat.getColor(activity, R.color.text_secondary))
        })
    }

    private fun addLink(activity: AppCompatActivity, parent: LinearLayout, link: String) {
        val density = activity.resources.displayMetrics.density
        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, (8 * density).toInt(), 0, (8 * density).toInt())
        }
        val icon = ImageView(activity).apply {
            setImageResource(R.drawable.ic_globe)
            setColorFilter(ContextCompat.getColor(activity, R.color.hint_blue))
        }
        row.addView(icon, LinearLayout.LayoutParams((18 * density).toInt(), (18 * density).toInt()))
        row.addView(TextView(activity).apply {
            text = link
            textSize = 12.5f
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.MIDDLE
            setTextColor(ContextCompat.getColor(activity, R.color.hint_blue))
            setPadding((10 * density).toInt(), 0, 0, 0)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.setOnClickListener {
            try {
                val url = if (link.startsWith("http")) link else "https://$link"
                activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (_: Exception) {
            }
        }
        parent.addView(row)
    }

    private fun addImages(activity: AppCompatActivity, parent: LinearLayout, images: List<ChatMessage>) {
        val density = activity.resources.displayMetrics.density
        val size = (84 * density).toInt()
        val gap = (8 * density).toInt()
        var row: LinearLayout? = null
        images.forEachIndexed { index, message ->
            if (index % 3 == 0) {
                val newRow = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(0, 0, 0, gap)
                }
                parent.addView(newRow)
                row = newRow
            }
            val image = ImageView(activity).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundColor(ContextCompat.getColor(activity, R.color.navy_soft_bg))
                setOnClickListener {
                    activity.startActivity(Intent(activity, com.etudiantsdroitmaroc.app.ui.common.ImageFullscreenActivity::class.java).apply {
                        putExtra("url", message.imageUrl)
                    })
                }
            }
            Glide.with(activity).load(message.imageUrl).into(image)
            row?.addView(image, LinearLayout.LayoutParams(size, size).apply { marginEnd = gap })
        }
    }
}
