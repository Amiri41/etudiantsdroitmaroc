package com.etudiantsdroitmaroc.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.etudiantsdroitmaroc.app.databinding.ActivitySubjectDetailBinding
import com.etudiantsdroitmaroc.app.databinding.ItemPdfCardBinding
import com.etudiantsdroitmaroc.app.utils.DailyRefresh
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * السطر الصادق («آخر تحديث قبل N أيام») على شاشة ملفات المادة، بمعطيات محلية فقط.
 * ما كاين لا تسجيل دخول، لا Firestore، لا شبكة: كنعرضو نفس الـlayout ديال الشاشة.
 */
@RunWith(AndroidJUnit4::class)
class StaleLineRenderTest {

    private val ctx: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun themed(night: Boolean): Context {
        val cfg = Configuration(ctx.resources.configuration)
        cfg.uiMode = (cfg.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
            (if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO)
        return ContextThemeWrapper(ctx.createConfigurationContext(cfg), R.style.Theme_EtudiantsDroitMaroc)
    }

    private fun fileCard(c: Context, title: String, author: String, meta: String, number: Int): View {
        val b = ItemPdfCardBinding.inflate(LayoutInflater.from(c))
        b.tvPdfTitle.text = title
        b.tvPdfAuthor.text = author
        b.tvPdfMeta.text = meta
        b.tvPdfThumbNum.text = number.toString()
        return b.root
    }

    /** سطر الكاش: نهار واحد كيقول «قبل يوم»، وأكثر كيقول عدد الأيام */
    @Test
    fun staleLineText() {
        val key = "render:stale"
        DailyRefresh.init(ctx)
        assertNull("بلا وقت مسجل ما كتبينش والو", DailyRefresh.staleLine(ctx, key))
        DailyRefresh.markRefreshed(ctx, key)
        assertNull("تحديث اليوم ما كيبينش سطر", DailyRefresh.staleLine(ctx, key))
        val p = ctx.getSharedPreferences("daily_refresh", Context.MODE_PRIVATE)
        val day = 24L * 60L * 60L * 1000L
        p.edit().putLong("t:$key", System.currentTimeMillis() - day - 60_000L).apply()
        assertNotNull("نهار كامل = سطر", DailyRefresh.staleLine(ctx, key))
        p.edit().putLong("t:$key", System.currentTimeMillis() - 3 * day).apply()
        val three = DailyRefresh.staleLine(ctx, key)
        assertNotNull(three)
        assertTrue("خاص السطر يقول 3 أيام: $three", three!!.contains("3"))
        p.edit().remove("t:$key").apply()
    }

    @Test
    fun renderStaleLineInList() {
        for (night in listOf(false, true)) {
            val tag = if (night) "dark" else "light"
            val c = themed(night)
            val b = ActivitySubjectDetailBinding.inflate(LayoutInflater.from(c))
            b.toolbar.title = "القانون المدني"
            b.tvStale.text = "آخر تحديث قبل 3 أيام"
            b.tvStale.visibility = View.VISIBLE
            b.tvEmpty.visibility = View.GONE
            // بلاصة اللائحة: كارطات محلية بنفس الشكل
            b.rvPdfs.visibility = View.GONE
            val list = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            repeat(4) { i ->
                list.addView(
                    fileCard(
                        c,
                        if (i == 0) "ملخص القانون المدني — الفصل الأول" else "ملخص المادة $i",
                        "الأستاذ عبد الله بوعبيد",
                        "PDF · 2.4 MB",
                        i + 1
                    )
                )
            }
            val root = b.root
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
            (root as LinearLayout).addView(list, root.indexOfChild(b.rvPdfs), params)
            root.layoutDirection = View.LAYOUT_DIRECTION_RTL
            root.measure(
                View.MeasureSpec.makeMeasureSpec(c.resources.displayMetrics.widthPixels, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(c.resources.displayMetrics.heightPixels, View.MeasureSpec.EXACTLY)
            )
            root.layout(0, 0, root.measuredWidth, root.measuredHeight)
            val bmp = Bitmap.createBitmap(root.measuredWidth, root.measuredHeight, Bitmap.Config.ARGB_8888)
            bmp.eraseColor(Color.TRANSPARENT)
            root.draw(Canvas(bmp))
            val dir = File(ctx.filesDir, "shots").apply { mkdirs() }
            FileOutputStream(File(dir, "stale_line_list_$tag.png")).use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
