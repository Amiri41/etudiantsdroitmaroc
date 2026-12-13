package com.etudiantsdroitmaroc.app.ui.friends

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.R
import com.etudiantsdroitmaroc.app.data.model.FriendRequest
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.data.remote.ChatRepository
import com.etudiantsdroitmaroc.app.data.remote.ForumRepository
import com.etudiantsdroitmaroc.app.databinding.FragmentFriendsBinding
import com.etudiantsdroitmaroc.app.ui.chat.ChatActivity
import com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * شاشة الأصدقاء بستيل فيسبوك بلباس التطبيق:
 * تبويبات رمادية، صفوف بيضاء بخطوط رقيقة، صورة كبيرة فاليمين، وأزرار أزرق/رمادي.
 */
class FriendsFragment : Fragment() {

    private var _binding: FragmentFriendsBinding? = null
    private val binding get() = _binding!!
    private val repository = ChatRepository()
    private val forumRepository = ForumRepository()
    private val db = FirebaseFirestore.getInstance()

    private var currentFilter = FILTER_ALL

    private var personRows: List<PersonItem> = emptyList()
    private var personMode: PersonMode = PersonMode.SUGGESTION
    private var requestRows: List<FriendRequest> = emptyList()
    private var requestSubtitles: Map<String, String> = emptyMap()
    private var listAdapter: FriendsListAdapter? = null

    // ---------- التصفح: 20 فالصفحة ----------
    private var peopleCursor: com.google.firebase.firestore.DocumentSnapshot? = null
    private var hasMorePeople = false
    private var loadingPeople = false
    private var friendUidsCache: Set<String>? = null
    private val pendingCache = mutableMapOf<String, Boolean>()

    // ---------- قراءات كيتمو مرة وحدة فالجلسة، وغير على اللي كيبان فالشاشة ----------
    private val lastPostCache = mutableMapOf<String, String?>()
    private val lastPostAsked = mutableSetOf<String>()
    private val mutualAsked = mutableSetOf<String>()
    private var mutualBudget = 4
    private val onlineAsked = mutableSetOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFriendsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.header.tvHeaderTitle.text = "الأصدقاء"
        binding.header.btnHeaderSearch.setOnClickListener { binding.etSearch.requestFocus() }
        // زر ذهبي "زيد صديق": كيرجعك للاقتراحات
        binding.header.btnHeaderAddFriend.visibility = View.VISIBLE
        binding.header.btnHeaderAddFriend.setOnClickListener { selectFilter(FILTER_ALL) }

        var wasOffline = false
        com.etudiantsdroitmaroc.app.utils.NetworkStatus.online.observe(viewLifecycleOwner) { on ->
            if (on) {
                if (wasOffline) { wasOffline = false; reloadCurrent() }
            } else wasOffline = true
        }

        binding.rvPeople.layoutManager = LinearLayoutManager(context)
        listAdapter = FriendsListAdapter(
            onOpenProfile = { openProfile(it) },
            onAccept = { acceptRequest(it) },
            onDecline = { declineRequest(it) },
            onPrimaryAction = { item -> if (personMode == PersonMode.SUGGESTION) sendRequest(item) },
            onSecondaryAction = { item -> removeFriend(item) },
            onMessage = { item -> openChat(item.profile) },
            onShowAllRequests = { selectFilter(FILTER_REQUESTS) },
            lastPostOf = { uid -> lastPostCache[uid] },
            onNeedLastPost = { uid -> loadLastPost(uid) },
            onNeedMutual = { uid -> loadMutual(uid) },
            onNeedPresence = { uid -> loadPresence(uid) }
        )
        binding.rvPeople.adapter = listAdapter

        com.etudiantsdroitmaroc.app.utils.BannerAdHelper.attach(requireContext(), binding.bannerAdContainer)

        binding.chipAll.setOnClickListener { selectFilter(FILTER_ALL) }
        binding.chipFriends.setOnClickListener { selectFilter(FILTER_FRIENDS) }
        binding.chipRequests.setOnClickListener { selectFilter(FILTER_REQUESTS) }
        styleFilterTabs()

        binding.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) { refreshList() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.btnLoadMorePeople.setOnClickListener { loadCurrentFilter(append = true) }
        loadSuggestions()
    }

    override fun onResume() {
        super.onResume()
        reloadCurrent()
    }

    private fun reloadCurrent() = loadCurrentFilter(forceServer = true)

    private fun selectFilter(filter: Int) {
        currentFilter = filter
        binding.etSearch.setText("")
        styleFilterTabs()
        loadCurrentFilter()
    }

    private fun loadCurrentFilter(append: Boolean = false, forceServer: Boolean = false) {
        when (currentFilter) {
            FILTER_ALL -> loadSuggestions(append, forceServer)
            FILTER_FRIENDS -> loadFriends(append, forceServer)
            FILTER_REQUESTS -> loadRequests()
        }
    }

    private fun styleFilterTabs() {
        styleTab(binding.chipAll, currentFilter == FILTER_ALL)
        styleTab(binding.chipFriends, currentFilter == FILTER_FRIENDS)
        styleTab(binding.chipRequests, currentFilter == FILTER_REQUESTS)
    }

    /** حبوب رمادية، واللي مختار بالكحلي ديال التطبيق */
    private fun styleTab(tab: android.widget.TextView, selected: Boolean) {
        tab.setBackgroundResource(if (selected) R.drawable.bg_friend_tab_on else R.drawable.bg_friend_tab)
        tab.setTextColor(
            androidx.core.content.ContextCompat.getColor(
                requireContext(),
                if (selected) R.color.white else R.color.text_primary
            )
        )
    }

    // ---------- رسم اللائحة ----------

    private fun refreshList() {
        val b = _binding ?: return
        val rows = buildRows()
        listAdapter?.submit(rows, personMode)
        b.tvEmpty.visibility = if (rows.any { it !is FriendsRow.Header }) View.GONE else View.VISIBLE
        updateLoadMorePeople()
    }

    private fun buildRows(): List<FriendsRow> {
        val query = binding.etSearch.text?.toString().orEmpty().trim()
        fun matches(name: String) = query.isEmpty() || name.contains(query, ignoreCase = true)
        val rows = ArrayList<FriendsRow>()

        if (currentFilter == FILTER_REQUESTS) {
            val reqs = requestRows.filter { matches(it.fromName) }
            rows += FriendsRow.Header("طلبات الصداقة (${reqs.size})", showLink = false)
            reqs.forEach { rows += FriendsRow.Request(it, requestSubtitles[it.fromUid].orEmpty()) }
            return rows
        }

        if (currentFilter == FILTER_ALL && requestRows.isNotEmpty()) {
            rows += FriendsRow.Header("طلبات الصداقة (${requestRows.size})", showLink = true)
            requestRows.filter { matches(it.fromName) }
                .forEach { rows += FriendsRow.Request(it, requestSubtitles[it.fromUid].orEmpty()) }
        }

        val people = personRows.filter { matches(it.profile.name) }
        val title = if (currentFilter == FILTER_FRIENDS) "أصدقاؤك (${personRows.size})" else "أشخاص قد تعرفهم"
        rows += FriendsRow.Header(title, showLink = false)
        people.forEach { rows += FriendsRow.Person(it) }
        return rows
    }

    private fun updateLoadMorePeople() {
        val b = _binding ?: return
        val show = hasMorePeople && currentFilter != FILTER_REQUESTS && personRows.isNotEmpty()
        b.btnLoadMorePeople.visibility = if (show) View.VISIBLE else View.GONE
        b.btnLoadMorePeople.isEnabled = !loadingPeople
        b.btnLoadMorePeople.text = if (loadingPeople) "كنحملو..." else "شوف المزيد"
    }

    // ---------- قراءات السطر تحت الاسم ----------

    private fun loadLastPost(uid: String) {
        if (!lastPostAsked.add(uid)) return
        viewLifecycleOwner.lifecycleScope.launch {
            val text = forumRepository.getLatestPostTitle(uid)
            lastPostCache[uid] = text
            personRows.firstOrNull { it.profile.uid == uid }?.lastPost = text.orEmpty()
            listAdapter?.updatePerson(uid)
        }
    }

    /**
     * الأصدقاء المشتركين: قراءة وحدة لكل شخص، ومحدودة بـ [mutualBudget] شخص فالجلسة
     * (باش ما نكلفوش السيرفر بقراءات كثيرة على سطر واحد).
     */
    private fun loadMutual(uid: String) {
        val myFriends = friendUidsCache ?: return
        if (mutualAsked.contains(uid) || mutualBudget <= 0) return
        mutualAsked += uid
        mutualBudget--
        viewLifecycleOwner.lifecycleScope.launch {
            val count = try {
                val snap = db.collection("users").document(uid)
                    .collection("friends")
                    .limit(30)
                    .get().await()
                snap.documents.count { it.id in myFriends }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                0
            }
            personRows.firstOrNull { it.profile.uid == uid }?.mutual = count
            listAdapter?.updatePerson(uid)
        }
    }

    private fun loadPresence(uid: String) {
        if (!onlineAsked.add(uid)) return
        viewLifecycleOwner.lifecycleScope.launch {
            val online = try {
                val d = db.collection("presence").document(uid).get().await()
                d.getBoolean("isOnline") == true &&
                    System.currentTimeMillis() - (d.getLong("lastSeen") ?: 0L) < 2 * 60 * 1000L
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                false
            }
            personRows.firstOrNull { it.profile.uid == uid }?.online = online
            listAdapter?.updatePerson(uid)
        }
    }

    // ---------- تحميل البيانات ----------

    private fun loadSuggestions(append: Boolean = false, forceServer: Boolean = false) {
        if (loadingPeople) return
        loadingPeople = true
        updateLoadMorePeople()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val page = when {
                    append -> repository.getUsersPage(peopleCursor, Source.SERVER)
                    forceServer -> repository.getUsersPage(null, Source.SERVER)
                    else -> {
                        val cached = try {
                            repository.getUsersPage(null, Source.CACHE)
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            null
                        }
                        if (cached != null && cached.users.isNotEmpty()) cached
                        else repository.getUsersPage(null, Source.SERVER)
                    }
                }

                val friendUids = friendUidsCache ?: repository.getMyFriendsUids().also { friendUidsCache = it }
                val items = page.users.map { profile ->
                    PersonItem(profile, if (friendUids.contains(profile.uid)) "friend" else "none")
                }

                val checked = coroutineScope {
                    items.map { item ->
                        async {
                            if (item.status != "none") return@async item
                            val known = pendingCache[item.profile.uid]
                            val pending = known ?: repository.hasPendingRequestTo(item.profile.uid)
                                .also { pendingCache[item.profile.uid] = it }
                            if (pending) item.copy(status = "pending") else item
                        }
                    }.awaitAll()
                }

                peopleCursor = page.cursor
                hasMorePeople = page.hasMore
                personRows = if (append) (personRows + checked).distinctBy { it.profile.uid } else checked
                personMode = PersonMode.SUGGESTION
                refreshList()
                // الطلبات كتبان فوق فالاقتراحات: كنقراوها مرة وحدة
                if (requestRows.isEmpty()) loadRequests()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            } finally {
                loadingPeople = false
                updateLoadMorePeople()
            }
        }
    }

    private fun loadFriends(append: Boolean = false, forceServer: Boolean = false) {
        if (loadingPeople) return
        loadingPeople = true
        updateLoadMorePeople()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val fromServer = append || forceServer
                var page = if (fromServer) {
                    repository.getFriendUidsPage(if (append) peopleCursor else null, Source.SERVER)
                } else {
                    repository.getFriendUidsPage(null, Source.CACHE)
                }
                var profiles = repository.getProfiles(
                    page.uids,
                    if (fromServer) Source.SERVER else Source.CACHE
                )
                if (!fromServer && profiles.isEmpty()) {
                    page = repository.getFriendUidsPage(null, Source.SERVER)
                    profiles = repository.getProfiles(page.uids, Source.SERVER)
                }
                val items = profiles.map { PersonItem(it, "friend") }
                peopleCursor = page.cursor
                hasMorePeople = page.hasMore
                personRows = if (append) (personRows + items).distinctBy { it.profile.uid } else items
                personMode = PersonMode.FRIEND
                refreshList()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            } finally {
                loadingPeople = false
                updateLoadMorePeople()
            }
        }
    }

    private fun loadRequests() {
        viewLifecycleOwner.lifecycleScope.launch {
            com.etudiantsdroitmaroc.app.utils.cacheThenServer(onError = { e ->
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }) {
                val requests = repository.getIncomingRequests()
                // الجامعة والمستوى: قراءة وحدة لكل طلب (الطلبات قلال)
                requestSubtitles = try {
                    repository.getProfiles(requests.map { it.fromUid }, Source.SERVER)
                        .associate { p ->
                            p.uid to listOfNotNull(
                                p.university.takeIf { it.isNotEmpty() },
                                p.level.takeIf { it.isNotEmpty() }
                            ).joinToString(" · ")
                        }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    emptyMap()
                }
                requestRows = requests
                refreshList()
            }
        }
    }

    // ---------- الأفعال ----------

    private fun openProfile(profile: UserProfile) {
        val intent = Intent(requireContext(), UserProfileActivity::class.java)
        intent.putExtra("uid", profile.uid)
        startActivity(intent)
    }

    /** الدردشة ديما متاحة بحال واتساب، حتى مع اللي مازال ماشي صديق */
    private fun openChat(profile: UserProfile) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val threadId = repository.getOrCreateThread(profile.uid, profile.name)
                val intent = Intent(requireContext(), ChatActivity::class.java)
                intent.putExtra("threadId", threadId)
                intent.putExtra("otherName", profile.name)
                intent.putExtra("otherUid", profile.uid)
                startActivity(intent)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendRequest(item: PersonItem) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repository.sendFriendRequest(item.profile.uid)
                Toast.makeText(context, "تم بعث طلب الصداقة ✅", Toast.LENGTH_SHORT).show()
                loadSuggestions()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun removeFriend(item: PersonItem) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repository.removeFriend(item.profile.uid)
                Toast.makeText(context, "تمت إزالة الصديق", Toast.LENGTH_SHORT).show()
                if (currentFilter == FILTER_FRIENDS) loadFriends() else loadSuggestions()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun acceptRequest(request: FriendRequest) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repository.acceptFriendRequest(request.fromUid)
                Toast.makeText(context, "أصبحتوا أصدقاء ✅", Toast.LENGTH_SHORT).show()
                friendUidsCache = null
                loadRequests()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun declineRequest(request: FriendRequest) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repository.declineFriendRequest(request.fromUid)
                loadRequests()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val FILTER_ALL = 0
        private const val FILTER_FRIENDS = 1
        private const val FILTER_REQUESTS = 2
    }
}
