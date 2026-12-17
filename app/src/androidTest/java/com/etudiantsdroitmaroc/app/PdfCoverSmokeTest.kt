package com.etudiantsdroitmaroc.app

import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.etudiantsdroitmaroc.app.ui.subject.SubjectDetailActivity
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PdfCoverSmokeTest {
    @Test
    fun rendersLivePageCoverInSubjectList() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val intent = Intent(context, SubjectDetailActivity::class.java)
            .putExtra("subjectId", "fvdhXjMgze03KnsAUdcN")
            .putExtra("subjectName", "مدخل لدراسة القانون")
            .putExtra("section", "private")
        ActivityScenario.launch<SubjectDetailActivity>(intent).use { scenario ->
            var realCover = false
            val deadline = SystemClock.elapsedRealtime() + 45_000
            while (!realCover && SystemClock.elapsedRealtime() < deadline) {
                scenario.onActivity { activity ->
                    val list = activity.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvPdfs)
                    realCover = (0 until list.childCount).any { index ->
                        val row = list.getChildAt(index)
                        val cover = row.findViewById<ImageView>(R.id.ivPdfThumb)
                        val number = row.findViewById<TextView>(R.id.tvPdfThumbNum)
                        val title = row.findViewById<TextView>(R.id.tvPdfTitle)?.text?.toString()
                        title == "المدخل لدراسة القانون" && cover?.visibility == View.VISIBLE &&
                            cover.drawable != null && number?.visibility == View.GONE
                    }
                }
                if (!realCover) Thread.sleep(500)
            }
            Thread.sleep(1200)
            val screenshot = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
            context.openFileOutput("subject-covers.png", 0).use {
                check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            assertTrue("The real first-page cover never replaced the numbered tile", realCover)
        }
    }
}
