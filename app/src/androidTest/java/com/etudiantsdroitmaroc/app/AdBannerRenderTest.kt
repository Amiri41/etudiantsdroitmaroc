package com.etudiantsdroitmaroc.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.etudiantsdroitmaroc.app.databinding.ItemAdBannerBinding
import com.etudiantsdroitmaroc.app.databinding.ItemCustomAdBinding
import com.etudiantsdroitmaroc.app.databinding.ItemPdfCardBinding
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * فحص بصري لإعلان الأدمين: شريط الإعلان فوق لائحة الملفات، وكارط الإعلان فالرئيسية.
 * معطيات محلية فقط: ما كاين لا تسجيل دخول، لا Firestore، لا تحميل صورة من الشبكة.
 * الصورة فهاد الفحص بديل محلي (تدرّج لوني) حيت الـemulator ما عندوش نت ولا إعلان حقيقي،
 * والشكل والكتابة والقياسات هوما اللي كيتشافو.
 */
@RunWith(AndroidJUnit4::class)
class AdBannerRenderTest {

    private val ctx: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun themed(night: Boolean): Context {
        val cfg = Configuration(ctx.resources.configuration)
        cfg.uiMode = (cfg.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
            (if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO)
        return ContextThemeWrapper(ctx.createConfigurationContext(cfg), R.style.Theme_EtudiantsDroitMaroc)
    }

    private fun dp(c: Context, v: Int): Int = (v * c.resources.displayMetrics.density).toInt()

    /** صورة بديلة: تدرّج كحلي/ذهبي فبلاصة صورة الإعلان الحقيقية */
    private fun placeholder(c: Context, w: Int, h: Int): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                ContextCompat.getColor(c, R.color.navy),
                ContextCompat.getColor(c, R.color.gold)
            )
        ).apply {
            setSize(dp(c, w), dp(c, h))
            cornerRadius = dp(c, 9).toFloat()
        }

    private fun shot(name: String, night: Boolean, build: (Context, LinearLayout) -> Unit) {
        val c = themed(night)
        val root = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(c, R.color.canvas))
            setPadding(dp(c, 8), dp(c, 8), dp(c, 8), dp(c, 8))
            // التطبيق عربي RTL: بلا هاد السطر الصورة كتخرج معكوسة فالفحص
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        build(c, root)
        val width = c.resources.displayMetrics.widthPixels
        root.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        root.layout(0, 0, root.measuredWidth, root.measuredHeight)
        val bmp = Bitmap.createBitmap(root.measuredWidth, root.measuredHeight, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.TRANSPARENT)
        root.draw(Canvas(bmp))
        val dir = File(ctx.filesDir, "shots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun banner(c: Context, title: String): View {
        val b = ItemAdBannerBinding.inflate(LayoutInflater.from(c))
        b.tvAdBannerTitle.text = title
        b.ivAdBannerThumb.setImageDrawable(placeholder(c, 58, 42))
        return b.root
    }

    private fun fileCard(c: Context, title: String, author: String, meta: String, number: Int): View {
        val b = ItemPdfCardBinding.inflate(LayoutInflater.from(c))
        b.tvPdfTitle.text = title
        b.tvPdfAuthor.text = author
        b.tvPdfAuthor.visibility = if (author.isEmpty()) View.GONE else View.VISIBLE
        b.tvPdfMeta.text = meta
        b.tvPdfThumbNum.text = number.toString()
        return b.root
    }

    private fun homeAdCard(c: Context, title: String): View {
        val b = ItemCustomAdBinding.inflate(LayoutInflater.from(c))
        b.tvCustomTitle.text = title
        b.ivCustomImage.setImageDrawable(placeholder(c, 320, 150))
        return b.root
    }

    @Test
    fun renderListBanner() {
        val title = "ملخصات القانون الخاص 2026 — جديد على السرفر"
        for (night in listOf(false, true)) {
            val tag = if (night) "dark" else "light"
            // الشريط فوق لائحة الملفات كيف كيبان فشاشة المادة
            shot("ad_banner_in_list_$tag", night) { c, root ->
                root.addView(banner(c, title))
                root.addView(fileCard(c, "القانون المدني — ملخص الفصل الأول", "الأستاذ عبد الله بوعبيد", "PDF · 2.4 MB", 1))
                root.addView(fileCard(c, "أصول المحاكمات المدنية — دروس", "الأستاذة سميرة العلوي", "PDF · 1.1 MB", 2))
            }
            // الشريط بوحدو، باش القياسات تبان
            shot("ad_banner_alone_$tag", night) { c, root -> root.addView(banner(c, title)) }
            // كارط الإعلان فالرئيسية
            shot("home_ad_card_$tag", night) { c, root -> root.addView(homeAdCard(c, title)) }
        }
    }
}
