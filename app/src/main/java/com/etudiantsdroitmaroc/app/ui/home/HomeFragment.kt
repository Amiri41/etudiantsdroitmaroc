package com.etudiantsdroitmaroc.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.Subject
import com.etudiantsdroitmaroc.app.data.remote.AppConfigRepository
import com.etudiantsdroitmaroc.app.databinding.DialogSearchBinding
import com.etudiantsdroitmaroc.app.databinding.FragmentHomeBinding
import com.etudiantsdroitmaroc.app.ui.common.NavButtonAdapter
import com.etudiantsdroitmaroc.app.ui.common.NavItem
import com.etudiantsdroitmaroc.app.ui.subject.SubjectDetailActivity
import com.etudiantsdroitmaroc.app.ui.videos.VideosHomeActivity
import com.etudiantsdroitmaroc.app.utils.AdsConfig
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * الرئيسية: هيدر قصير (بحث + لوغو دائري) + 4 سطور عريضة للأقسام، كل سطر بصورة حقيقية
 * فالبلاصة الملونة فالبداية، والاسم فالنص، والسهم فالآخر. من بعدهم بلاصة البانر.
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val appConfigRepository = AppConfigRepository()
    private lateinit var rowsAdapter: HomeRowsAdapter

    // تبديل الإعلان المخصص بالدور: كيوقف فاش الشاشة ما كتكونش باينة (onPause)
    private val rotateHandler = Handler(Looper.getMainLooper())
    private val rotateRunnable = object : Runnable {
        override fun run() {
            val ctx = context ?: return
            rowsAdapter.advanceCustomAd()
            rotateHandler.postDelayed(this, AdsConfig.customRotateSeconds(ctx) * 1000L)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.header.btnHeaderSearch.setOnClickListener { showSearchDialog() }
        setupPromo()

        rowsAdapter = HomeRowsAdapter(requireContext())
        binding.homeRowsList.layoutManager = LinearLayoutManager(requireContext())
        // الأنيماسيون ديالنا هي اللي كتحكم فالسطور، بلا ما تزيد حركة ديال الـ RecyclerView
        binding.homeRowsList.itemAnimator = null
        binding.homeRowsList.adapter = rowsAdapter


        // سحب للأسفل = قراية جديدة من السيرفر بلا ما نستناو الساعة
        binding.swipeHome.setOnRefreshListener { loadHome(force = true) }

        loadHome(force = false)
    }

    /**
     * الرئيسية: الترتيب المحفوظ + أعداد الفصول. الكاش أولا دايما، والسيرفر غير إلا دازت ساعة
     * (ولا فاش الكاش خاوي، بحال أول تثبيت ولا بعد ما تمسح الكاش).
     */
    /** إلا كان true كنقرو أعداد الفصول من السيرفر فهاد المرة (سحب للأسفل) */
    private var forceChapters = false

    private fun loadHome(force: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            forceChapters = force
            // قراية وحدة: الترتيب المحفوظ من لوحة التحكم (كاش أولا، وإلا السيرفر)
            val order = appConfigRepository.getHomeOrder(Source.CACHE)
                ?: appConfigRepository.getHomeOrder(Source.SERVER)
            rowsAdapter.submit(buildItems(order), sectionSubtitles(emptyMap()))
            startCustomAdRotation()
            // الأعداد الحقيقية للفصول كتوصل من بعد، وكتعمر السطر الباهت بلا ما تعاود الشاشة تترسم
            val counts = chapterCounts()
            if (counts.isNotEmpty()) rowsAdapter.updateSubtitles(sectionSubtitles(counts))
            showStale()
            _binding?.swipeHome?.isRefreshing = false
        }
    }

    /**
     * بلاصة إشهار فالرئيسية فوق لائحة المواد: صورة (اختيارية) + عنوان + سطر + رابط.
     * المحتوى كيجي من بعيد (app_config/home_promo) باش يتبدل بلا نسخة جديدة، وإلا ما كانش
     * كنستعملو القيمة الافتراضية. إلا كان المحتوى خاوي ولا مطفي، البلاصة ما كتبانش أصلا.
     * السد كيتسجل فالهاتف باش ما يرجعش.
     */
    private fun setupPromo() {
        val prefs = requireContext().getSharedPreferences("home_prefs", android.content.Context.MODE_PRIVATE)
        val card = binding.promoInclude.promoCard
        if (prefs.getBoolean(KEY_PROMO_DISMISSED, false)) {
            card.visibility = View.GONE
            return
        }
        renderPromo(defaultPromo())

        // القراية من بعد ما تبان البلاصة: كاش أولا، وإلا السيرفر (قراية وحدة على وثيقة وحدة)
        viewLifecycleOwner.lifecycleScope.launch {
            val remote = try {
                val docRef = com.google.firebase.ktx.Firebase.firestore
                    .collection("app_config").document("home_promo")
                docRef.get(com.google.firebase.firestore.Source.CACHE).await().takeIf { it.exists() }
                    ?: docRef.get(com.google.firebase.firestore.Source.SERVER).await().takeIf { it.exists() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                null
            }
            if (remote != null) {
                val list = parsePromos(remote)
                if (list.isEmpty()) {
                    binding.promoInclude.promoCard.visibility = View.GONE
                } else {
                    renderNextPromo(list)
                }
            }
        }
    }

    /**
     * شكل الوثيقة app_config/home_promo:
     *   items: [ { imageUrl, title, text, linkUrl, active } ]  (حتى 10)
     * وإلا بقات الحقول القديمة (title/text/imageUrl/linkUrl/active) كنقروها كعنصر واحد.
     * العناصر المطفية ولا الناقصة كيتخطاو.
     */
    private fun parsePromos(doc: com.google.firebase.firestore.DocumentSnapshot): List<Promo> {
        val out = ArrayList<Promo>()
        val raw = doc.get("items")
        if (raw is List<*>) {
            for (entry in raw) {
                val map = entry as? Map<*, *> ?: continue
                val promo = Promo(
                    title = (map["title"] as? String).orEmpty(),
                    text = (map["text"] as? String).orEmpty(),
                    imageUrl = (map["imageUrl"] as? String).orEmpty(),
                    linkUrl = (map["linkUrl"] as? String).orEmpty(),
                    active = map["active"] as? Boolean ?: false
                )
                if (promo.active && promo.title.isNotBlank() && promo.linkUrl.isNotBlank()) out.add(promo)
                if (out.size >= MAX_PROMOS) break
            }
        }
        if (out.isEmpty()) {
            val legacy = Promo(
                title = doc.getString("title").orEmpty(),
                text = doc.getString("text").orEmpty(),
                imageUrl = doc.getString("imageUrl").orEmpty(),
                linkUrl = doc.getString("linkUrl").orEmpty(),
                active = doc.getBoolean("active") ?: false
            )
            if (legacy.active && legacy.title.isNotBlank() && legacy.linkUrl.isNotBlank()) out.add(legacy)
        }
        return out
    }

    /** كل مرة كتحل الرئيسية كيبان الإشهار اللي من بعد، بالترتيب، وكيدور */
    private fun renderNextPromo(list: List<Promo>) {
        if (list.isEmpty()) {
            binding.promoInclude.promoCard.visibility = View.GONE
            return
        }
        val prefs = requireContext().getSharedPreferences("home_prefs", android.content.Context.MODE_PRIVATE)
        val stored = prefs.getInt(KEY_PROMO_INDEX, -1)
        val next = if (stored + 1 >= list.size) 0 else stored + 1
        prefs.edit().putInt(KEY_PROMO_INDEX, next).apply()
        renderPromo(list[next])
    }

    private fun defaultPromo() = Promo(
        title = "شرح دروس القانون",
        text = "تابع قناتنا على واتساب: ملخصات وأسئلة جديدة كل يوم",
        imageUrl = "",
        linkUrl = WHATSAPP_CHANNEL_URL,
        active = true
    )

    private fun renderPromo(promo: Promo) {
        val v = binding.promoInclude
        val show = promo.active && promo.title.isNotBlank() && promo.linkUrl.isNotBlank()
        v.promoCard.visibility = if (show) View.VISIBLE else View.GONE
        if (!show) return
        v.tvPromoTitle.text = promo.title
        v.tvPromoText.text = promo.text
        v.tvPromoText.visibility = if (promo.text.isBlank()) View.GONE else View.VISIBLE
        if (promo.imageUrl.isBlank()) {
            v.ivPromoImage.visibility = View.GONE
        } else {
            v.ivPromoImage.visibility = View.VISIBLE
            com.bumptech.glide.Glide.with(this).load(promo.imageUrl).centerCrop().into(v.ivPromoImage)
        }
        v.btnPromoOpen.setOnClickListener { openPromoLink(promo.linkUrl) }
        v.btnPromoClose.setOnClickListener {
            requireContext().getSharedPreferences("home_prefs", android.content.Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_PROMO_DISMISSED, true).apply()
            v.promoCard.visibility = View.GONE
        }
    }

    private fun openPromoLink(url: String) {
        try {
            startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            android.widget.Toast.makeText(requireContext(), "ما قدرناش نفتحو الرابط", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private data class Promo(
        val title: String,
        val text: String,
        val imageUrl: String,
        val linkUrl: String,
        val active: Boolean
    )

    override fun onResume() {
        super.onResume()
        if (::rowsAdapter.isInitialized) startCustomAdRotation()
    }

    override fun onPause() {
        super.onPause()
        rotateHandler.removeCallbacks(rotateRunnable)
    }

    /** التبديل كيخدم غير إلا كان أكثر من إعلان مخصص واحد */
    private fun startCustomAdRotation() {
        rotateHandler.removeCallbacks(rotateRunnable)
        val ctx = context ?: return
        if (rowsAdapter.customAdCount() > 1) {
            rotateHandler.postDelayed(rotateRunnable, AdsConfig.customRotateSeconds(ctx) * 1000L)
        }
    }

    /**
     * السطر الباهت تحت كل قسم. الأعداد ديال الفصول كتجي من مجموعة chapters،
     * وإلا ما توصلاتش كنخليو غير الكلمات بلا رقم (باش ما نكذبوش على المستعمل).
     */
    private fun sectionSubtitles(chapterCounts: Map<String, Int>): Map<String, String> {
        fun lawLine(section: String): String {
            val n = chapterCounts[section] ?: 0
            val chapters = when {
                n <= 0 -> "فصول"
                n == 1 -> "فصل واحد"
                n == 2 -> "فصلان"
                else -> "$n " + com.etudiantsdroitmaroc.app.utils.Plural.label(n, "فصل", "فصول")
            }
            return "$chapters · محاضرات وملخصات"
        }
        return mapOf(
            "private" to lawLine("private"),
            "public" to lawLine("public"),
            "videos" to "مقاطع يوتيوب لمواد القانون",
            "research" to "ماستر · دكتوراه · مواضيع عامة"
        )
    }

    /** عدد الفصول النشيطة فكل قسم (قراية وحدة صغيرة، كاش أولا) */
    private suspend fun chapterCounts(): Map<String, Int> = try {
        val db = Firebase.firestore
        val cached = db.collection("chapters").get(Source.CACHE).await()
        // السيرفر غير إلا كان الكاش خاوي، ولا إلا سحب المستخدم للأسفل
        val daily = !forceChapters && com.etudiantsdroitmaroc.app.utils.DailyRefresh.claim(
            this@HomeFragment.requireContext(), KEY_CHAPTERS
        )
        val snap = if (cached.isEmpty || forceChapters || daily) {
            db.collection("chapters").get(Source.SERVER).await().also {
                com.etudiantsdroitmaroc.app.utils.DailyRefresh.markRefreshed(
                    this@HomeFragment.requireContext(), KEY_CHAPTERS
                )
            }
        } else cached
        snap.documents
            .mapNotNull { it.toObject(com.etudiantsdroitmaroc.app.data.model.Chapter::class.java) }
            .filter { it.active && it.section.isNotBlank() }
            .groupingBy { it.section }
            .eachCount()
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        emptyMap()
    }

    /** سطر صادق إلا كانت الأسطر من الكاش وقديمة أكثر من نهار، وإلا ما كتبينش والو */
    private fun showStale() {
        val line = com.etudiantsdroitmaroc.app.utils.DailyRefresh.staleLine(requireContext(), KEY_CHAPTERS)
        binding.tvStale.text = line.orEmpty()
        binding.tvStale.visibility = if (line == null) View.GONE else View.VISIBLE
    }

    /** سطر قسم حسب المعرّف اللي كتحفظو لوحة التحكم */
    private fun sectionItem(token: String): HomeItem.Section? = when (token) {
        "private" -> HomeItem.Section("private", "القانون الخاص", R.drawable.section_private, "#8138DF") {
            openSection("private", "القانون الخاص")
        }
        "public" -> HomeItem.Section("public", "القانون العام", R.drawable.section_public, "#30B284") {
            openSection("public", "القانون العام")
        }
        "videos" -> HomeItem.Section("videos", "الفيديوهات", R.drawable.section_videos, "#2B6CDF") {
            startActivity(Intent(requireContext(), VideosHomeActivity::class.java))
        }
        // المجموعات: تاب المجموعات فالمنتدى، فين كل الطلبة كيشوفو المجموعات وكيطلبو الانضمام
        "groups" -> HomeItem.Section("groups", "المجموعات", R.drawable.section_groups, "#F5B324") {
            startActivity(
                Intent(requireContext(), com.etudiantsdroitmaroc.app.ui.MainActivity::class.java)
                    .putExtra(com.etudiantsdroitmaroc.app.ui.forum.ForumFragment.EXTRA_TAB,
                        com.etudiantsdroitmaroc.app.ui.forum.ForumFragment.TAB_GROUPS_EXTRA)
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
        }
        // زر واحد للبحوث: كيجمع الماستر والدكتوراه والمواضيع العامة
        "research", "master", "phd", "general" ->
            HomeItem.Section("research", "بحوث ومقالات", R.drawable.section_research, "#0F9AA8") {
                openSection("research", "بحوث ومقالات")
            }
        else -> null
    }

    /**
     * الترتيب: كل معرّف فـ app_config/home_layout كيتحول لسطر.
     * الأقسام المخفية ما كترجعش، وأماكن الإعلانات كترجع غير إلا كانت الإعلانات خدامة.
     */
    private fun buildItems(order: List<String>?): List<HomeItem> {
        val ctx = requireContext()
        val adsOn = AdsConfig.feedAdEnabled(ctx)
        val customAds = AdsConfig.customAds(ctx)
        val tokens = order?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() } ?: DEFAULT_ORDER
        val out = ArrayList<HomeItem>()
        val seen = HashSet<String>()
        tokens.forEach { token ->
            if (token == "custom") {
                // الإعلان الخاص بالأدمين: كيبان غير إلا كان عندو إعلان مخصص واحد على الأقل
                if (customAds.isNotEmpty() && seen.add("custom")) {
                    out.add(HomeItem.CustomAdSlot("custom", customAds))
                }
            } else if (token.startsWith("ad")) {
                if (adsOn) out.add(HomeItem.AdSlot(token))
            } else {
                val item = sectionItem(token) ?: return@forEach
                if (seen.add(item.token)) out.add(item)
            }
        }
        // الترتيب ديال الإعلانات: بانر AdMob فوق (فـ fragment_home)، والإعلان الخاص
        // بالأدمين كيجي مباشرة تحته، يعني أول سطر فاللائحة، كيفما كان ترتيبو فاللوحة
        val customPos = out.indexOfFirst { it is HomeItem.CustomAdSlot }
        if (customPos > 0) out.add(0, out.removeAt(customPos))
        // إلا كان عندو إعلان مخصص والترتيب المحفوظ ما فيهش خانة «custom» (ترتيب قديم)،
        // كنزيدوه فوق اللائحة باش الإعلان ما يبقاش مخبي بلا ما يبان سبب
        if (customAds.isNotEmpty() && out.none { it is HomeItem.CustomAdSlot }) {
            out.add(0, HomeItem.CustomAdSlot("custom", customAds))
        }
        // إلا كان الترتيب المحفوظ ما فيهش حتى قسم، كنرجعو للأربعة الافتراضية
        if (out.none { it is HomeItem.Section }) {
            DEFAULT_ORDER.forEach { token ->
                sectionItem(token)?.let { if (seen.add(it.token)) out.add(it) }
            }
        }
        return out
    }

    private fun openSection(section: String, title: String) {
        // الماستر والدكتوراه والعام: PDF مباشرة. الخاص والعام: فصول ← مواد ← PDF
        val target = if (section == "master" || section == "phd" || section == "general" || section == "research")
            SubjectDetailActivity::class.java
        else SectionActivity::class.java
        startActivity(
            Intent(requireContext(), target)
                .putExtra("section", section)
                .putExtra("title", title)
        )
    }

    // ---------- البحث: زر الهيدر كيحل نافذة كتقلب فالمواد (من الكاش أولا) ----------

    private fun showSearchDialog() {
        val d = DialogSearchBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext()).setView(d.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val adapter = NavButtonAdapter { item ->
            dialog.dismiss()
            startActivity(
                Intent(requireContext(), SubjectDetailActivity::class.java)
                    .putExtra("subjectId", item.id)
                    .putExtra("subjectName", item.title)
            )
        }
        d.rvResults.layoutManager = LinearLayoutManager(requireContext())
        d.rvResults.adapter = adapter
        d.rvResults.isNestedScrollingEnabled = false
        d.tvNoResults.visibility = View.GONE

        var all: List<NavItem> = emptyList()

        fun render(query: String) {
            val q = query.trim()
            val list = if (q.isEmpty()) all.take(12)
            else all.filter { it.title.contains(q, ignoreCase = true) }
            adapter.submitList(list)
            d.tvNoResults.visibility =
                if (all.isNotEmpty() && list.isEmpty()) View.VISIBLE else View.GONE
        }

        d.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) = render(s?.toString().orEmpty())
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        viewLifecycleOwner.lifecycleScope.launch {
            all = loadSubjects()
            d.progressSearch.visibility = View.GONE
            if (all.isEmpty()) {
                d.tvNoResults.visibility = View.VISIBLE
                d.tvNoResults.text = "ما قدرناش نجيبو لائحة المواد، تحقق من الإنترنت"
            }
            render(d.etSearch.text?.toString().orEmpty())
        }

        dialog.show()
    }

    /** كل المواد (كاش أولا، وإلا السيرفر) */
    private suspend fun loadSubjects(): List<NavItem> {
        val db = Firebase.firestore
        suspend fun fetch(source: Source): List<NavItem> =
            db.collection("subjects").get(source).await().documents.mapNotNull { doc ->
                val subject = doc.toObject(Subject::class.java) ?: return@mapNotNull null
                subject.id = doc.id
                if (!subject.active || subject.name.isBlank()) null else NavItem(subject.id, subject.name)
            }
        return try {
            val cached = fetch(Source.CACHE)
            if (cached.isNotEmpty()) cached else fetch(Source.SERVER)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            try {
                fetch(Source.SERVER)
            } catch (e2: Exception) {
                if (e2 is CancellationException) throw e2
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e2), Toast.LENGTH_SHORT).show()
                emptyList()
            }
        }
    }

    companion object {
        private val DEFAULT_ORDER = listOf("private", "public", "ad1", "videos", "research")
        /** قناة «شرح دروس القانون» على واتساب */
        const val WHATSAPP_CHANNEL_URL = "https://whatsapp.com/channel/0029Vb7ieLAGehEWRZ3cTq3X"
        const val KEY_PROMO_DISMISSED = "home_promo_dismissed"
        const val KEY_PROMO_INDEX = "home_promo_index"
        const val MAX_PROMOS = 10
        /** مفاتيح كابح القراءات: أعداد الفصول ولائحة المواد فالرئيسية */
        const val KEY_CHAPTERS = "home:chapters"
        const val KEY_SUBJECTS = "home:subjects"
    }

    override fun onDestroyView() {
        rotateHandler.removeCallbacks(rotateRunnable)
        super.onDestroyView()
        _binding = null
    }
}
