package com.etudiantsdroitmaroc.app.ui.pages

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.data.model.AppPage
import com.etudiantsdroitmaroc.app.data.remote.PagesRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityPagesListBinding
import kotlinx.coroutines.launch

class PagesListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPagesListBinding
    private val repository = PagesRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPagesListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.tvHeaderTitle.text = "صفحات إضافية"
        binding.header.btnHeaderBack.visibility = android.view.View.VISIBLE
        binding.header.btnHeaderBack.setOnClickListener { finish() }
        // ما كاينش بحث فهاد الشاشة
        binding.header.btnHeaderSearch.visibility = android.view.View.GONE

        val adapter = PageAdapter(emptyList()) { page -> openPage(page) }
        binding.rvPages.layoutManager = LinearLayoutManager(this)
        binding.rvPages.adapter = adapter

        lifecycleScope.launch {
            try {
                val pages = repository.getPages()
                adapter.updateData(pages)
                binding.tvPagesEmpty.visibility = if (pages.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                // ما نخليوهاش شاشة خاوية بلا خبر: كنقولو للمستخدم واش وقع
                adapter.updateData(emptyList())
                binding.tvPagesEmpty.visibility = View.VISIBLE
                android.widget.Toast.makeText(
                    this@PagesListActivity,
                    com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun openPage(page: AppPage) {
        if (page.type == "link" && page.url.isNotEmpty()) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(page.url)))
        } else {
            val intent = Intent(this, PageDetailActivity::class.java)
            intent.putExtra("title", page.title)
            intent.putExtra("content", page.content)
            if (page.type == "html") intent.putExtra("html", page.content)
            startActivity(intent)
        }
    }
}
