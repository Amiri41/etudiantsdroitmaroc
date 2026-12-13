package com.etudiantsdroitmaroc.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.etudiantsdroitmaroc.app.databinding.ItemPostFeedBinding
import com.etudiantsdroitmaroc.app.ui.forum.PostViews
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * فحص بصري فقط لتخطيط كارت فيد المنتدى (item_post_feed.xml).
 * ما كيديرش تسجيل دخول، ما كيقراش Firestore، ما كيطلبش إعلانات، وما كيبدلش حتى إذن.
 * كيعمر الكارت بمعطيات محلية (fixtures) ويصوّرو باش نشوفو الشكل فالنهار والليل.
 */
@RunWith(AndroidJUnit4::class)
class PostCardRenderTest {

    private val ctx: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun themed(night: Boolean): Context {
        val cfg = Configuration(ctx.resources.configuration)
        cfg.uiMode = (cfg.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
            (if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO)
        // لازم ثيم Material على الـcontext، وإلا MaterialCardView كيفشل فالنفخ
        return ContextThemeWrapper(ctx.createConfigurationContext(cfg), R.style.Theme_EtudiantsDroitMaroc)
    }

    private fun render(name: String, night: Boolean, title: String, body: String, withImage: Boolean) {
        val c = themed(night)
        val b = ItemPostFeedBinding.inflate(LayoutInflater.from(c))
        val v = PostViews.from(b)

        v.tvAuthorName.text = "وليد أميري"
        v.tvTime.text = "دابا"
        v.tvCategory.text = "سؤال"
        v.tvTitle.text = title
        v.tvContent.text = body
        v.tvLikeLabel.text = "إعجاب"
        v.tvCommentLabel.text = "تعليق"
        v.tvShareLabel.text = "مشاركة"
        v.ivAuthorPhoto.setImageResource(R.drawable.ic_profile)
        v.ivVerified.visibility = View.VISIBLE
        v.tvPinned.visibility = View.GONE
        v.llTags.visibility = View.GONE
        v.btnPostMenu.visibility = View.GONE
        v.btnOpenPost.visibility = View.GONE

        if (withImage) {
            v.imageCard.visibility = View.VISIBLE
            v.ivPostImage.setImageResource(R.drawable.header_logo)
            v.btnPostAction.visibility = View.GONE
        } else {
            v.imageCard.visibility = View.GONE
            v.btnPostAction.visibility = View.VISIBLE
            v.btnPostAction.text = "افتح الرابط"
        }

        // سطر الأعداد: نفس القواعد ديال الكود (إعجابات وتعليقات فقط، بلا مشاركات)
        v.llCounts?.visibility = View.VISIBLE
        v.llReactionGroup?.visibility = View.VISIBLE
        v.tvReactionsCount?.text = "12"
        v.tvCommentsSummary?.visibility = View.VISIBLE
        v.tvCommentsSummary?.text = "3 تعليقات"

        val width = c.resources.displayMetrics.widthPixels
        val root = b.root
        root.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        root.layout(0, 0, root.measuredWidth, root.measuredHeight)
        val bmp = Bitmap.createBitmap(root.measuredWidth, root.measuredHeight, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bmp))

        // داخلي: باش نقدر نجبدو بـrun-as من غير ما نحتاجو صلاحية على Android/data
        val dir = File(ctx.filesDir, "shots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun renderAll() {
        render("light_text_only", false, "سؤال فالقانون المدني", "شنو هي المدة القانونية للتقادم فالدعوى المدنية؟", false)
        render("light_with_image", false, "إعلان عن ندوة", "الندوة غادي تكون فالكلية نهار الخميس على الساعة الرابعة.", true)
        render(
            "light_long_rtl_title", false,
            "سؤال طويل بزاف على حساب ما كاين فالمقرر: كيفاش كنحسبو التعويض عن الضرر فحالة الوفاة فالقانون المغربي؟",
            "بغيت نفهم الفرق بين التعويض المادي والتعويض المعنوي، وواش كاين شي سقف قانوني.", false
        )
        render("dark_text_only", true, "سؤال فالقانون المدني", "شنو هي المدة القانونية للتقادم فالدعوى المدنية؟", false)
        render("dark_with_image", true, "إعلان عن ندوة", "الندوة غادي تكون فالكلية نهار الخميس على الساعة الرابعة.", true)
    }
}
