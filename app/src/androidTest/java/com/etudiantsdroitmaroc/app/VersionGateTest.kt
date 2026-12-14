package com.etudiantsdroitmaroc.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.etudiantsdroitmaroc.app.databinding.ActivityVersionGateBinding
import com.etudiantsdroitmaroc.app.ui.VersionGateActivity
import com.etudiantsdroitmaroc.app.utils.LinkOpener
import com.etudiantsdroitmaroc.app.utils.VersionGate
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * بوّابة النسخة: جدول القرار + الشاشة نفسها فالـemulator.
 * ما كتقراش Firestore: القرار دالة صافية، والقراية من الشبكة عندها catch كيرجع null.
 */
@RunWith(AndroidJUnit4::class)
class VersionGateTest {

    private val ctx: Context = InstrumentationRegistry.getInstrumentation().targetContext

    /** الحالة 1: نسخة قديمة والحد الأدنى موجود → البوابة كتبان */
    @Test
    fun oldVersionIsLocked() {
        val d = VersionGate.decide(157L, "خاصك تحديث", 156)
        assertNotNull("النسخة 156 خاصها تتقفل مع حد أدنى 157", d)
        assertEquals(157L, d!!.minVersionCode)
        assertEquals("خاصك تحديث", d.message)
    }

    /** الحالة 2: نفس النسخة أو أحدث → ما كاين حتى بوابة */
    @Test
    fun currentOrNewerVersionPasses() {
        assertNull(VersionGate.decide(157L, null, 157))
        assertNull(VersionGate.decide(157L, null, 158))
    }

    /** الحالة 3: قراية فاشلة (كوطا/شبكة) = قيمة ناقصة → ما كاين حتى بوابة */
    @Test
    fun failedOrMissingConfigFailsOpen() {
        assertNull("قيمة ناقصة", VersionGate.decide(null, null, 1))
        assertNull("نص ماشي رقم", VersionGate.decide("قريبا", null, 1))
        assertNull("نص فارغ", VersionGate.decide("  ", null, 1))
        assertNull("صفر", VersionGate.decide(0L, null, 1))
        assertNull("سالب", VersionGate.decide(-5L, null, 1))
        assertNull("نوع غالط", VersionGate.decide(listOf(157), null, 1))
    }

    /** نص رقمي (بحال ما كيتكتب فلوحة التحكم) كيتقبل */
    @Test
    fun numericStringIsAccepted() {
        assertEquals(200L, VersionGate.decide("200", null, 156)?.minVersionCode)
        assertNull(VersionGate.decide("156", null, 156))
    }

    /** الشاشة: كتبان، والرجوع ما كيسدهاش */
    @Test
    fun gateScreenShowsAndIgnoresBack() {
        val intent = Intent(ctx, VersionGateActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra(VersionGateActivity.EXTRA_MESSAGE, "كاينة نسخة جديدة فيها إصلاحات مهمة.")
        ActivityScenario.launch<VersionGateActivity>(intent).use { scenario ->
            scenario.onActivity { a ->
                assertEquals(View.VISIBLE, a.findViewById<View>(R.id.btnGateUpdate).visibility)
                a.onBackPressedDispatcher.onBackPressed()
            }
            scenario.onActivity { a ->
                assertEquals("الرجوع ما خاصوش يسد الشاشة", false, a.isFinishing)
            }
        }
    }

    /** صورة الشاشة (نهار/ليل) باش تتراجع بالعين */
    @Test
    fun renderGateScreen() {
        for (night in listOf(false, true)) {
            val cfg = Configuration(ctx.resources.configuration)
            cfg.uiMode = (cfg.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                (if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO)
            val c = ContextThemeWrapper(ctx.createConfigurationContext(cfg), R.style.Theme_EtudiantsDroitMaroc)
            val b = ActivityVersionGateBinding.inflate(LayoutInflater.from(c))
            val dm = c.resources.displayMetrics
            val root = b.root
            root.measure(
                View.MeasureSpec.makeMeasureSpec(dm.widthPixels, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(dm.heightPixels, View.MeasureSpec.EXACTLY)
            )
            root.layout(0, 0, root.measuredWidth, root.measuredHeight)
            val bmp = Bitmap.createBitmap(root.measuredWidth, root.measuredHeight, Bitmap.Config.ARGB_8888)
            bmp.eraseColor(Color.WHITE)
            root.draw(Canvas(bmp))
            val dir = File(ctx.filesDir, "shots").apply { mkdirs() }
            val name = if (night) "version_gate_dark.png" else "version_gate_light.png"
            FileOutputStream(File(dir, name)).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    /**
     * زر التحديث: market:// أولاً (Play Store)، وإلا https Play فالمتصفح.
     * عمره ما كيحل GitHub ولا أي رابط تحميل آخر. كنطبعو شنو كيحل على هاد الجهاز.
     */
    @Test
    fun updateButtonTargetsPlayStoreOnly() {
        val pm = ctx.packageManager
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + LinkOpener.PACKAGE))
        val web = Intent(Intent.ACTION_VIEW, Uri.parse(LinkOpener.PLAY_WEB))
        val marketRes = pm.resolveActivity(market, 0)?.activityInfo?.packageName
        val webRes = pm.resolveActivity(web, 0)?.activityInfo?.packageName
        println("GATE-TAP market:// resolves to: $marketRes")
        println("GATE-TAP https Play resolves to: $webRes")
        assertTrue(LinkOpener.PLAY_WEB.startsWith("https://play.google.com/store/apps/details?id="))
        assertTrue(LinkOpener.isPlayStore("market://details?id=" + LinkOpener.PACKAGE))
        assertTrue(LinkOpener.isPlayStore(LinkOpener.PLAY_WEB))
        assertFalse("رابط التحديث عمره ما يكون GitHub", LinkOpener.PLAY_WEB.contains("github"))
        assertTrue("خاص يكون حل احتياطي: المتصفح على رابط Play", webRes != null)
    }

    /** الكليك على الزر ما كيكسرش الشاشة، والبوابة كتبقى موجودة */
    @Test
    fun gateButtonClickDoesNotCrash() {
        val intent = Intent(ctx, VersionGateActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ActivityScenario.launch<VersionGateActivity>(intent).use { scenario ->
            scenario.onActivity { a -> a.findViewById<View>(R.id.btnGateUpdate).performClick() }
            scenario.onActivity { a -> assertEquals(false, a.isFinishing) }
        }
    }
}
