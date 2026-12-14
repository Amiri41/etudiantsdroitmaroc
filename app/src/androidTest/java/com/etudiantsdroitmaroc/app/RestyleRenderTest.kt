package com.etudiantsdroitmaroc.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.etudiantsdroitmaroc.app.databinding.ItemHomeSectionBinding
import com.etudiantsdroitmaroc.app.databinding.ItemNavButtonBinding
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * فحص بصري فقط للشاشات اللي تعاودو فالستيل الجديد: كارط القسم فالرئيسية وسطر الفصل.
 * ما كيديرش تسجيل دخول، ما كيقراش Firestore، وما كيطلبش إعلانات: غير معطيات محلية.
 */
@RunWith(AndroidJUnit4::class)
class RestyleRenderTest {

    private val ctx: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun themed(night: Boolean): Context {
        val cfg = Configuration(ctx.resources.configuration)
        cfg.uiMode = (cfg.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
            (if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO)
        return ContextThemeWrapper(ctx.createConfigurationContext(cfg), R.style.Theme_EtudiantsDroitMaroc)
    }

    private fun dp(c: Context, v: Int): Int = (v * c.resources.displayMetrics.density).toInt()

    private fun shot(name: String, night: Boolean, build: (Context, LinearLayout) -> Unit) {
        val c = themed(night)
        val root = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(c, R.color.canvas))
            setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10))
        }
        build(c, root)
        val width = c.resources.displayMetrics.widthPixels
        root.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        root.layout(0, 0, root.measuredWidth, root.measuredHeight)
        val bmp = Bitmap.createBitmap(root.measuredWidth, root.measuredHeight, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bmp))
        val dir = File(ctx.filesDir, "shots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun sectionCard(c: Context, title: String, sub: String, photo: Int): View {
        val b = ItemHomeSectionBinding.inflate(LayoutInflater.from(c))
        b.tvSectionTitle.text = title
        b.tvSectionSubtitle.text = sub
        b.tvSectionSubtitle.visibility = View.VISIBLE
        b.ivSectionIcon.setImageResource(photo)
        return b.root
    }

    private fun navCard(c: Context, title: String): View {
        val b = ItemNavButtonBinding.inflate(LayoutInflater.from(c))
        b.tvNavTitle.text = title
        b.tvNavSub.visibility = View.GONE
        return b.root
    }

    @Test
    fun renderAll() {
        val sections = listOf(
            Triple("القانون الخاص", "6 فصول · محاضرات وملخصات", R.drawable.section_private),
            Triple("القانون العام", "6 فصول · محاضرات وملخصات", R.drawable.section_public),
            Triple("الفيديوهات", "مقاطع يوتيوب لمواد القانون", R.drawable.section_videos),
            Triple("بحوث ومقالات", "ماستر · دكتوراه · مواضيع عامة", R.drawable.section_research)
        )
        for (night in listOf(false, true)) {
            val tag = if (night) "dark" else "light"
            shot("home_$tag", night) { c, root ->
                sections.forEach { (t, s, p) -> root.addView(sectionCard(c, t, s, p)) }
            }
            shot("chapters_$tag", night) { c, root ->
                listOf(
                    "مدخل لدراسة القانون",
                    "النظرية العامة للقانون الدستوري",
                    "المدخل لدراسة الشريعة",
                    "علم الاجتماع القانوني"
                ).forEach { root.addView(navCard(c, it)) }
            }
        }
    }
}
