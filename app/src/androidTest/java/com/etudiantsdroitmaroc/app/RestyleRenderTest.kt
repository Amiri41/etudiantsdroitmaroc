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
import com.etudiantsdroitmaroc.app.databinding.ItemPdfCardBinding
import com.etudiantsdroitmaroc.app.ui.common.PdfCardState
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * فحص بصري فقط للشاشات اللي تعاودو فالستيل الجديد: كارط القسم فالرئيسية،
 * سطر الفصل، وكارط الملف بحالاتو (عادي / محمل / كيتحمل).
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

    private fun pdfCard(c: Context, title: String, meta: String, state: PdfCardState, progress: Int): View {
        val b = ItemPdfCardBinding.inflate(LayoutInflater.from(c))
        b.tvPdfTitle.text = title
        b.tvPdfMeta.text = meta
        val blue = ContextCompat.getColor(c, R.color.link_blue)
        val green = ContextCompat.getColor(c, R.color.green)
        val gold = ContextCompat.getColor(c, R.color.gold_brand)
        when (state) {
            PdfCardState.DOWNLOADED -> {
                b.tvDownloadLabel.text = "تم التحميل"
                b.tvDownloadLabel.setTextColor(green)
                b.ivDownloadIcon.setImageResource(R.drawable.ic_check)
                b.ivDownloadIcon.setColorFilter(green)
                b.pbDownload.visibility = View.GONE
            }
            PdfCardState.DOWNLOADING -> {
                b.tvDownloadLabel.text = "$progress%"
                b.tvDownloadLabel.setTextColor(gold)
                b.ivDownloadIcon.setColorFilter(gold)
                b.pbDownload.visibility = View.VISIBLE
                b.pbDownload.progress = progress
            }
            else -> {
                b.tvDownloadLabel.text = "تحميل"
                b.tvDownloadLabel.setTextColor(blue)
                b.ivDownloadIcon.setColorFilter(blue)
                b.pbDownload.visibility = View.GONE
            }
        }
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
            shot("pdfs_$tag", night) { c, root ->
                root.addView(pdfCard(c, "المحاضرة 1: مفهوم القانون وخصائص القاعدة القانونية", "2.4 م.ب · ملف PDF", PdfCardState.NONE, -1))
                root.addView(pdfCard(c, "المحاضرة 2: مصادر القانون · التشريع والعرف", "1.8 م.ب · ملف PDF", PdfCardState.DOWNLOADED, -1))
                root.addView(pdfCard(c, "ملخص المادة · مدخل لدراسة القانون", "0.9 م.ب · ملف PDF", PdfCardState.DOWNLOADING, 62))
            }
        }
    }
}
