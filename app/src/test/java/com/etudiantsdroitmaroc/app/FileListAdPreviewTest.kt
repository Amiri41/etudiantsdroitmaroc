package com.etudiantsdroitmaroc.app

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.view.ContextThemeWrapper
import androidx.recyclerview.widget.RecyclerView
import com.etudiantsdroitmaroc.app.databinding.ItemContentCardBinding
import com.etudiantsdroitmaroc.app.databinding.ItemNativeAdCompactBinding
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * رندر حقيقي (Robolectric native graphics) لشاشة لائحة ملفات المادة فـ 1080x1920
 * مع سطر الإعلان الأصلي المضغوط، باش نشوفو الشكل قبل ما نبنيو APK.
 * ماشي emulator: نفس ملفات XML، نفس الكثافة (xxhdpi = 3.0)، بكسل حقيقي.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rMA-w360dp-h640dp-xxhdpi")
class FileListAdPreviewTest {

    private val titles = listOf(
        "ملخص قانون الالتزامات والعقود - الفصل الأول",
        "الالتزامات والعقود: أحكام عامة",
        "محاضرات قانون الأسرة - المدونة",
        "سلسلة تمارين القانون المدني",
        "القانون التجاري: الشركات التجارية"
    )

    @Test
    fun renderFileListWithCompactNativeAd() {
        val app: Application = RuntimeEnvironment.getApplication()
        val themeRes = app.packageManager.getApplicationInfo(app.packageName, 0).theme
        val ctx = ContextThemeWrapper(app, themeRes)
        val inflater = LayoutInflater.from(ctx)

        val root: View = inflater.inflate(R.layout.activity_subject_detail, null)
        val toolbar = root.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        toolbar.title = "قانون الالتزامات والعقود"
        toolbar.setTitleTextColor(android.graphics.Color.WHITE)
        for (i in 0 until toolbar.childCount) {
            (toolbar.getChildAt(i) as? TextView)?.let { it.isSingleLine = false; it.maxLines = 1 }
        }
        val rv = root.findViewById<RecyclerView>(R.id.rvPdfs)
        val parent = rv.parent as ViewGroup
        val index = parent.indexOfChild(rv)
        parent.removeView(rv)

        val list = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        parent.addView(list, index, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val cardW = ctx.resources.displayMetrics.widthPixels / 2 - dp(ctx, 16)

        fun addCardRow(i: Int) {
            val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            for (k in 0..1) {
                val idx = i + k
                if (idx >= titles.size) {
                    row.addView(View(ctx), LinearLayout.LayoutParams(0, 1, 1f))
                    continue
                }
                val b = ItemContentCardBinding.inflate(inflater, row, false)
                b.tvCardTitle.text = titles[idx]
                b.tvCardTitle.isSelected = false
                // Robolectric native graphics ما كيرسمش النص فـ TextView singleLine: كنستعملو maxLines=1
                b.tvCardTitle.isSingleLine = false
                b.tvCardTitle.maxLines = 1
                b.tvCardTitle.ellipsize = android.text.TextUtils.TruncateAt.END
                b.tvCardDesc.text = "PDF • ${18 + idx * 7} صفحة"
                b.ivCardImage.setImageResource(R.drawable.ic_pdf)
                b.ivCardStatus.visibility = View.VISIBLE
                b.ivCardStatus.setImageResource(if (idx == 1) R.drawable.ic_check_circle else R.drawable.ic_download)
                row.addView(b.root, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                println("CARD${idx}_TITLE h=" + b.tvCardTitle.height + " w=" + b.tvCardTitle.width + " text=" + b.tvCardTitle.text)
            }
            list.addView(row)
        }

        addCardRow(0)
        addCardRow(2)

        // سطر الإعلان: نفس layout الإنتاج، غير المحتوى تجريبي (بلا SDK فـ JVM)
        val ad = ItemNativeAdCompactBinding.inflate(inflater, list, false)
        ad.adHeadline.text = "تطبيق المفكرة القانونية"
        ad.adBody.text = "حمل التطبيق مجانا من Google Play"
        ad.adCta.text = "تثبيت"
        val launcher = app.resources.getIdentifier("ic_launcher", "mipmap", app.packageName)
        if (launcher != 0) ad.adIcon.setImageResource(launcher)
        else ad.adIcon.setImageResource(R.drawable.ic_pdf)
        ad.adIcon.visibility = View.VISIBLE
        ad.adMedia.visibility = View.GONE
        list.addView(ad.root)

        addCardRow(4)

        // نفس الشي بحال تيليفون بالعربية: RTL
        root.layoutDirection = View.LAYOUT_DIRECTION_RTL

        val w = 1080
        val h = 1920
        root.measure(
            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        root.layout(0, 0, w, h)

        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        root.draw(canvas)

        val out = File("/tmp/preview_file_list_rtl.png")
        FileOutputStream(out).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("PREVIEW_WRITTEN " + out.absolutePath + " " + out.length())
        // تأكيدات بسيطة على القياسات
        println("AD_HEIGHT_PX " + ad.root.height + " AD_WIDTH_PX " + ad.root.width)
        println("CTA_HEIGHT_PX " + ad.adCta.height + " CTA_WIDTH_PX " + ad.adCta.width)
        println("CARD_TITLE_PX " + cardW)
        println("TOOLBAR_TITLE_PX " + toolbar.width + "x" + toolbar.height)
        for (i in 0 until toolbar.childCount) {
            val c = toolbar.getChildAt(i)
            println("TB_CHILD$i " + c.javaClass.simpleName + " w=" + c.width + " h=" + c.height + " vis=" + c.visibility + " txt=" + ((c as? TextView)?.text))
        }
        println("LAYOUT_DIR " + root.layoutDirection + " RTL=" + (root.layoutDirection == View.LAYOUT_DIRECTION_RTL))
    }

    private fun dp(ctx: android.content.Context, v: Int) = (v * ctx.resources.displayMetrics.density).toInt()
}
