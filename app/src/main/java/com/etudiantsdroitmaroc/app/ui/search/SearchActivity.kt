package com.etudiantsdroitmaroc.app.ui.search

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.ForumGroup
import com.etudiantsdroitmaroc.app.data.model.Post
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.data.remote.ChatRepository
import com.etudiantsdroitmaroc.app.data.remote.SearchRepository
import com.etudiantsdroitmaroc.app.databinding.ActivitySearchBinding
import com.etudiantsdroitmaroc.app.databinding.ItemSearchRecentBinding
import com.etudiantsdroitmaroc.app.ui.forum.CommentsActivity
import com.etudiantsdroitmaroc.app.ui.forum.ForumFeedAdapter
import com.etudiantsdroitmaroc.app.ui.forum.GroupChatActivity
import com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity
import com.etudiantsdroitmaroc.app.utils.SearchHistory
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * البحث: خانة فبلاصة الهيدر، فلاتر (الكل · أشخاص · منشورات · مجموعات)،
 * أقسام بعدادات + عرض الكل، الأبحاث الأخيرة (محلية)، أشخاص مقترحون، والتصنيفات.
 */
class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private val repo = SearchRepository()
    private val chatRepository = ChatRepository()
    private lateinit var history: SearchHistory

    private lateinit var peopleAdapter: SearchPersonAdapter
    private lateinit var groupAdapter: SearchGroupAdapter
    private lateinit var postsAdapter: ForumFeedAdapter

    private var people: List<UserProfile> = emptyList()
    private var posts: List<Post> = emptyList()
    private var groups: List<ForumGroup> = emptyList()
    private var rels: MutableMap<String, SearchRepository.Rel> = mutableMapOf()

    private var filter = FILTER_ALL
    private var job: Job? = null
    private var suggestionsLoaded = false
    /** كنوقفو الـ watcher ملي كنحطو النص بالكود (التصنيفات) */
    private var suppressWatcher = false

    companion object {
        private const val FILTER_ALL = 0
        private const val FILTER_PEOPLE = 1
        private const val FILTER_POSTS = 2
        private const val FILTER_GROUPS = 3

        /** التصنيفات الحقيقية ديال المنتدى: اللي كيبان فالشيب → القيمة المخزنة فـ post.category */
        private val CATEGORIES = listOf(
            "أسئلة" to "سؤال",
            "ملخصات" to "ملخص",
            "إعلانات" to "إعلان",
            "نقاش" to "نقاش"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        history = SearchHistory(this)

        peopleAdapter = SearchPersonAdapter(emptyList(), ::openProfile, ::addFriend, ::cancelRequest)
        binding.rvPeople.layoutManager = LinearLayoutManager(this)
        binding.rvPeople.adapter = peopleAdapter

        groupAdapter = SearchGroupAdapter(emptyList(), ::openGroup)
        binding.rvGroups.layoutManager = LinearLayoutManager(this)
        binding.rvGroups.adapter = groupAdapter

        postsAdapter = ForumFeedAdapter(
            this,
            emptyList(),
            onLikeClick = { post -> openPost(post) },
            onEditClick = { post -> openPost(post) },
            onDeleteClick = { post -> openPost(post) },
            onReportClick = { post -> openPost(post) },
            onBlockClick = { post -> openPost(post) }
        )
        binding.rvPosts.layoutManager = LinearLayoutManager(this)
        binding.rvPosts.adapter = postsAdapter

        binding.btnBack.setOnClickListener { finish() }
        binding.btnClear.setOnClickListener { binding.etSearch.setText("") }
        binding.chipAll.setOnClickListener { setFilter(FILTER_ALL) }
        binding.chipPeople.setOnClickListener { setFilter(FILTER_PEOPLE) }
        binding.chipPosts.setOnClickListener { setFilter(FILTER_POSTS) }
        binding.chipGroups.setOnClickListener { setFilter(FILTER_GROUPS) }
        binding.tvPeopleAll.setOnClickListener { setFilter(FILTER_PEOPLE) }
        binding.tvPostsAll.setOnClickListener { setFilter(FILTER_POSTS) }
        binding.tvGroupsAll.setOnClickListener { setFilter(FILTER_GROUPS) }
        binding.btnClearHistory.setOnClickListener {
            history.clear()
            renderHistory()
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (suppressWatcher) return
                val q = s?.toString().orEmpty()
                binding.btnClear.visibility = if (q.isEmpty()) View.GONE else View.VISIBLE
                job?.cancel()
                if (q.isBlank()) {
                    showIdle()
                } else {
                    job = lifecycleScope.launch {
                        delay(350)
                        search(q.trim())
                    }
                }
            }
        })

        buildCategoryChips()
        showIdle()

        // كنجيبو الداتا (محدودة) فالخلفية باش أول بحث يكون فوري
        lifecycleScope.launch { repo.warmUp() }
    }

    // ---------------- قبل الكتابة ----------------

    private fun showIdle() {
        binding.stateIdle.visibility = View.VISIBLE
        binding.stateResults.visibility = View.GONE
        binding.chipsRow.visibility = View.GONE
        renderHistory()
        if (!suggestionsLoaded) {
            suggestionsLoaded = true
            lifecycleScope.launch {
                val list = repo.suggestedPeople()
                peopleAdapter.submit(list)
                fillRelationships(list)
            }
        }
    }

    private fun renderHistory() {
        binding.recentBox.removeAllViews()
        val items = history.all()
        binding.tvNoRecent.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        binding.btnClearHistory.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
        items.forEach { text ->
            val row = ItemSearchRecentBinding.inflate(layoutInflater, binding.recentBox, false)
            row.tvText.text = text
            row.tvText.setOnClickListener {
                binding.etSearch.setText(text)
                binding.etSearch.setSelection(text.length)
            }
            row.btnRemove.setOnClickListener {
                history.remove(text)
                renderHistory()
            }
            binding.recentBox.addView(row.root)
        }
    }

    private fun buildCategoryChips() {
        binding.catsRow.removeAllViews()
        CATEGORIES.forEach { (label, value) ->
            val chip = TextView(this).apply {
                text = label
                textSize = 11f
                setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.text_primary))
                setBackgroundResource(R.drawable.bg_friend_tab)
                gravity = android.view.Gravity.CENTER
                setPadding(dp(13), 0, dp(13), 0)
                layoutParams = android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, dp(30)
                ).apply { marginEnd = dp(7) }
                setOnClickListener {
                    suppressWatcher = true
                    binding.etSearch.setText(label)
                    binding.etSearch.setSelection(label.length)
                    binding.btnClear.visibility = View.VISIBLE
                    suppressWatcher = false
                    job?.cancel()
                    job = lifecycleScope.launch { searchCategory(label, value) }
                }
            }
            binding.catsRow.addView(chip)
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    // ---------------- البحث ----------------

    private suspend fun search(query: String) {
        val (p, o, g) = coroutineScope {
            val a = async { repo.searchPeople(query) }
            val b = async { repo.searchPosts(query) }
            val c = async { repo.searchGroups(query) }
            Triple(a.await(), b.await(), c.await())
        }
        people = p
        posts = o
        groups = g
        rels.clear()
        showResults()
        fillRelationships(p)
        if (p.isNotEmpty() || o.isNotEmpty() || g.isNotEmpty()) history.add(query)
    }

    private suspend fun searchCategory(label: String, value: String) {
        people = emptyList()
        groups = emptyList()
        posts = repo.postsByCategory(value)
        rels.clear()
        filter = FILTER_POSTS
        showResults()
    }

    private fun showResults() {
        binding.stateIdle.visibility = View.GONE
        binding.stateResults.visibility = View.VISIBLE
        binding.chipsRow.visibility = View.VISIBLE

        val total = people.size + posts.size + groups.size
        binding.stateEmpty.visibility = if (total == 0) View.VISIBLE else View.GONE
        val q = binding.etSearch.text?.toString().orEmpty()
        binding.tvEmptyTitle.text = "لا توجد نتائج لـ «" + q + "»"
        binding.secPeople.visibility = if (people.isEmpty() || total == 0) View.GONE else View.VISIBLE
        binding.rvPeople.visibility = binding.secPeople.visibility
        binding.secPosts.visibility = if (posts.isEmpty() || total == 0) View.GONE else View.VISIBLE
        binding.secGroups.visibility = if (groups.isEmpty() || total == 0) View.GONE else View.VISIBLE
        binding.rvGroups.visibility = binding.secGroups.visibility

        binding.tvPeopleCount.text = people.size.toString()
        binding.tvPostsCount.text = posts.size.toString()
        binding.tvGroupsCount.text = groups.size.toString()

        setFilter(if (total == 0) FILTER_ALL else filter)
    }

    private fun setFilter(f: Int) {
        filter = f
        styleChip(binding.chipAll, f == FILTER_ALL)
        styleChip(binding.chipPeople, f == FILTER_PEOPLE)
        styleChip(binding.chipPosts, f == FILTER_POSTS)
        styleChip(binding.chipGroups, f == FILTER_GROUPS)

        val showPeople = people.isNotEmpty() && (f == FILTER_ALL || f == FILTER_PEOPLE)
        val showPosts = posts.isNotEmpty() && (f == FILTER_ALL || f == FILTER_POSTS)
        val showGroups = groups.isNotEmpty() && (f == FILTER_ALL || f == FILTER_GROUPS)

        binding.secPeople.visibility = if (showPeople) View.VISIBLE else View.GONE
        binding.rvPeople.visibility = binding.secPeople.visibility
        binding.secPosts.visibility = if (showPosts) View.VISIBLE else View.GONE
        binding.rvPosts.visibility = binding.secPosts.visibility
        binding.secGroups.visibility = if (showGroups) View.VISIBLE else View.GONE
        binding.rvGroups.visibility = binding.secGroups.visibility

        // فالكل كنقصر كل قسم، وإلا كنوري كولشي
        peopleAdapter.submit(if (f == FILTER_ALL) people.take(6) else people)
        postsAdapter.updateData(if (f == FILTER_ALL) posts.take(3) else posts)
        groupAdapter.submit(if (f == FILTER_ALL) groups.take(4) else groups)
    }

    private fun styleChip(chip: TextView, on: Boolean) {
        chip.setBackgroundResource(if (on) R.drawable.bg_friend_tab_on else R.drawable.bg_friend_tab)
        chip.setTextColor(
            androidx.core.content.ContextCompat.getColor(
                this,
                if (on) R.color.white else R.color.text_primary
            )
        )
    }

    private fun fillRelationships(list: List<UserProfile>) {
        if (list.isEmpty()) return
        lifecycleScope.launch {
            list.take(10).forEach { p ->
                val r = repo.relationship(p.uid)
                rels[p.uid] = r
            }
            peopleAdapter.submitRelationships(rels.toMap())
        }
    }

    // ---------------- الأفعال ----------------

    private fun openProfile(p: UserProfile) {
        startActivity(
            Intent(this, UserProfileActivity::class.java).putExtra("uid", p.uid)
        )
    }

    private fun openGroup(g: ForumGroup) {
        startActivity(
            Intent(this, GroupChatActivity::class.java)
                .putExtra("groupId", g.id)
                .putExtra("groupName", g.name)
                .putExtra("groupIcon", g.iconUrl)
        )
    }

    private fun openPost(post: Post) {
        startActivity(
            Intent(this, CommentsActivity::class.java).putExtra("postId", post.id)
        )
    }

    private fun addFriend(p: UserProfile) {
        lifecycleScope.launch {
            try {
                chatRepository.sendFriendRequest(p.uid)
                rels[p.uid] = SearchRepository.Rel.PENDING
                peopleAdapter.submitRelationships(rels.toMap())
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(
                    this@SearchActivity,
                    com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun cancelRequest(p: UserProfile) {
        lifecycleScope.launch {
            try {
                chatRepository.cancelFriendRequest(p.uid)
                rels[p.uid] = SearchRepository.Rel.NONE
                peopleAdapter.submitRelationships(rels.toMap())
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(
                    this@SearchActivity,
                    com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
