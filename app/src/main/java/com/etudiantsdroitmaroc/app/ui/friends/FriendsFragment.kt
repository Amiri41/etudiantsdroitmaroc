package com.etudiantsdroitmaroc.app.ui.friends

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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
import com.etudiantsdroitmaroc.app.databinding.FragmentFriendsBinding
import com.etudiantsdroitmaroc.app.ui.chat.ChatActivity
import com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity
import kotlinx.coroutines.launch

class FriendsFragment : Fragment() {

    private var _binding: FragmentFriendsBinding? = null
    private val binding get() = _binding!!
    private val repository = ChatRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFriendsBinding.inflate(inflater, container, false)
        return binding.root
    }

    private var currentPeopleItems: List<PersonItem> = emptyList()
    private var currentPeopleMode: PersonMode = PersonMode.SUGGESTION
    private var currentRequests: List<FriendRequest> = emptyList()
    private var isRequestsTab = false

    // ---------- التصفح: 20 فالصفحة، و"شوف المزيد" كتجيب اللي موراها ----------
    private var peopleCursor: com.google.firebase.firestore.DocumentSnapshot? = null
    private var hasMorePeople = false
    private var loadingPeople = false
    private var friendUidsCache: Set<String>? = null
    private val pendingCache = mutableMapOf<String, Boolean>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.header.tvHeaderTitle.text = "الأصدقاء"
        binding.header.btnHeaderSearch.setOnClickListener { binding.etSearch.requestFocus() }
        // زر ذهبي "زيد صديق": كيرجعك لتبويب الكل فين كاينين الاقتراحات
        binding.header.btnHeaderAddFriend.visibility = View.VISIBLE
        binding.header.btnHeaderAddFriend.setOnClickListener { selectFilter(FILTER_ALL) }

        var wasOffline = false
        com.etudiantsdroitmaroc.app.utils.NetworkStatus.online.observe(viewLifecycleOwner) { on ->
            if (on) { if (wasOffline) { wasOffline = false; reloadCurrent() } } else wasOffline = true
        }
        binding.rvPeople.layoutManager = LinearLayoutManager(context)

        com.etudiantsdroitmaroc.app.utils.BannerAdHelper.attach(requireContext(), binding.bannerAdContainer)

        // التبويبات التلاتة (الكل / أصدقاؤك / طلبات الصداقة) فسطر واحد بحال المنتدى
        binding.chipAll.setOnClickListener { selectFilter(FILTER_ALL) }
        binding.chipFriends.setOnClickListener { selectFilter(FILTER_FRIENDS) }
        binding.chipRequests.setOnClickListener { selectFilter(FILTER_REQUESTS) }
        styleFilterTabs()

        binding.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                applySearchFilter(s?.toString().orEmpty())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.btnLoadMorePeople.setOnClickListener { loadCurrentFilter(append = true) }
        loadSuggestions()
    }

    private fun applySearchFilter(query: String) {
        if (isRequestsTab) {
            val filtered = if (query.isBlank()) currentRequests
                else currentRequests.filter { it.fromName.contains(query, ignoreCase = true) }
            val adapter = FriendRequestAdapter(filtered, ::acceptRequest, ::declineRequest, requestSubtitles)
            binding.btnLoadMorePeople.visibility = View.GONE
            binding.rvPeople.adapter = adapter
            binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        } else {
            val filtered = if (query.isBlank()) currentPeopleItems
                else currentPeopleItems.filter { it.profile.name.contains(query, ignoreCase = true) }
            bindPeopleAdapter(filtered, currentPeopleMode)
        }
    }

    override fun onResume() {
        super.onResume()
        reloadCurrent()
    }

    /** كيعاود يحدث الفلتر الحالي: ملي المستعمل يرجع للصفحة ولا ملي يرجع الانترنت */
    private fun reloadCurrent() {
        loadCurrentFilter(forceServer = true)
    }

    private var currentFilter = FILTER_ALL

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

    private fun updateLoadMorePeople() {
        val b = _binding ?: return
        val show = hasMorePeople && !isRequestsTab && currentPeopleItems.isNotEmpty()
        b.btnLoadMorePeople.visibility = if (show) View.VISIBLE else View.GONE
        b.btnLoadMorePeople.isEnabled = !loadingPeople
        b.btnLoadMorePeople.text = if (loadingPeople) "كنحملو..." else "شوف المزيد"
    }

    private fun styleFilterTabs() {
        styleTab(binding.chipAll, currentFilter == FILTER_ALL)
        styleTab(binding.chipFriends, currentFilter == FILTER_FRIENDS)
        styleTab(binding.chipRequests, currentFilter == FILTER_REQUESTS)
    }

    /** نفس شرائح المنتدى: أبيض بإطار، واللي مختار كحلي */
    private fun styleTab(tab: android.widget.TextView, selected: Boolean) {
        tab.setBackgroundResource(if (selected) R.drawable.bg_chip_on else R.drawable.bg_chip)
        val color = androidx.core.content.ContextCompat.getColor(
            requireContext(),
            if (selected) R.color.white else R.color.text_primary
        )
        tab.setTextColor(color)
        tab.setTypeface(null, if (selected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
    }

    companion object {
        private const val FILTER_ALL = 0
        private const val FILTER_FRIENDS = 1
        private const val FILTER_REQUESTS = 2
    }

    // ---------- آخر منشور ديال كل صديق + زر الرسالة ----------
    private val forumRepository = com.etudiantsdroitmaroc.app.data.remote.ForumRepository()
    private val lastPostCache = mutableMapOf<String, String?>()
    private val lastPostAsked = mutableSetOf<String>()
    private var peopleAdapter: PeopleAdapter? = null
    private var requestSubtitles: Map<String, String> = emptyMap()

    /** قراءة وحدة لكل شخص كيبان فالشاشة (ومرة وحدة فالجلسة) */
    private fun loadLastPost(uid: String) {
        if (!lastPostAsked.add(uid)) return
        viewLifecycleOwner.lifecycleScope.launch {
            val text = forumRepository.getLatestPostTitle(uid)
            lastPostCache[uid] = text
            peopleAdapter?.setLastPost(uid, text)
        }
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

    private fun openProfile(profile: UserProfile) {
        val intent = Intent(requireContext(), UserProfileActivity::class.java)
        intent.putExtra("uid", profile.uid)
        startActivity(intent)
    }

    private fun loadSuggestions(append: Boolean = false, forceServer: Boolean = false) {
        if (loadingPeople) return
        loadingPeople = true
        updateLoadMorePeople()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val page = when {
                    append -> repository.getUsersPage(peopleCursor, com.google.firebase.firestore.Source.SERVER)
                    forceServer -> repository.getUsersPage(null, com.google.firebase.firestore.Source.SERVER)
                    else -> {
                        // الكاش أولا (بلا قراءات)، وإلا السيرفر
                        val cached = try {
                            repository.getUsersPage(null, com.google.firebase.firestore.Source.CACHE)
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            null
                        }
                        if (cached != null && cached.users.isNotEmpty()) cached
                        else repository.getUsersPage(null, com.google.firebase.firestore.Source.SERVER)
                    }
                }

                val friendUids = friendUidsCache ?: repository.getMyFriendsUids().also { friendUidsCache = it }
                val items = page.users.map { profile ->
                    PersonItem(profile, if (friendUids.contains(profile.uid)) "friend" else "none")
                }

                // فحص الطلبات المعلقة: مرة وحدة لكل شخص فالجلسة، وغير على اللي فالصفحة (20 كحد أقصى)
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
                val merged = if (append) (currentPeopleItems + checked).distinctBy { it.profile.uid } else checked
                showPeople(merged, PersonMode.SUGGESTION)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), android.widget.Toast.LENGTH_SHORT).show()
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
                    repository.getFriendUidsPage(if (append) peopleCursor else null, com.google.firebase.firestore.Source.SERVER)
                } else {
                    // الكاش أولا (بلا قراءات)
                    repository.getFriendUidsPage(null, com.google.firebase.firestore.Source.CACHE)
                }
                var profiles = repository.getProfiles(
                    page.uids,
                    if (fromServer) com.google.firebase.firestore.Source.SERVER else com.google.firebase.firestore.Source.CACHE
                )
                if (!fromServer && profiles.isEmpty()) {
                    // ماكاينش فالكاش: نقراو من السيرفر
                    page = repository.getFriendUidsPage(null, com.google.firebase.firestore.Source.SERVER)
                    profiles = repository.getProfiles(page.uids, com.google.firebase.firestore.Source.SERVER)
                }
                val items = profiles.map { PersonItem(it, "friend") }
                peopleCursor = page.cursor
                hasMorePeople = page.hasMore
                val merged = if (append) (currentPeopleItems + items).distinctBy { it.profile.uid } else items
                showPeople(merged, PersonMode.FRIEND)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), android.widget.Toast.LENGTH_SHORT).show()
            } finally {
                loadingPeople = false
                updateLoadMorePeople()
            }
        }
    }

    private fun showPeople(items: List<PersonItem>, mode: PersonMode) {
        isRequestsTab = false
        currentPeopleItems = items
        currentPeopleMode = mode
        updateLoadMorePeople()
        val query = binding.etSearch.text?.toString().orEmpty()
        val filtered = if (query.isBlank()) items
            else items.filter { it.profile.name.contains(query, ignoreCase = true) }
        bindPeopleAdapter(filtered, mode)
    }

    private fun bindPeopleAdapter(items: List<PersonItem>, mode: PersonMode) {
        val adapter = PeopleAdapter(
            items,
            mode,
            onClickProfile = { openProfile(it) },
            onPrimaryAction = { item ->
                if (mode == PersonMode.SUGGESTION) sendRequest(item)
                else removeFriend(item)
            },
            onMessage = { item -> openChat(item.profile) },
            lastPostOf = { uid -> lastPostCache[uid] },
            onNeedLastPost = { uid -> loadLastPost(uid) }
        )
        peopleAdapter = adapter
        binding.rvPeople.adapter = adapter
        binding.tvEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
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
                loadFriends()
            } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadRequests() {
        viewLifecycleOwner.lifecycleScope.launch {
            com.etudiantsdroitmaroc.app.utils.cacheThenServer(onError = { e ->
                android.widget.Toast.makeText(context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), android.widget.Toast.LENGTH_SHORT).show()
            }) {
                val requests = repository.getIncomingRequests()
                // الجامعة والمستوى: قراءة وحدة لكل طلب (الطلبات قلال)
                requestSubtitles = try {
                    repository.getProfiles(
                        requests.map { it.fromUid },
                        com.google.firebase.firestore.Source.SERVER
                    ).associate { p ->
                        p.uid to listOfNotNull(
                            p.university.takeIf { it.isNotEmpty() },
                            p.level.takeIf { it.isNotEmpty() }
                        ).joinToString(" · ")
                    }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    emptyMap()
                }
                isRequestsTab = true
                currentRequests = requests
                val query = binding.etSearch.text?.toString().orEmpty()
                val filtered = if (query.isBlank()) requests
                    else requests.filter { it.fromName.contains(query, ignoreCase = true) }
                val adapter = FriendRequestAdapter(
                    filtered,
                    onAccept = { acceptRequest(it) },
                    onDecline = { declineRequest(it) },
                    subtitles = requestSubtitles
                )
                binding.rvPeople.adapter = adapter
                binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun acceptRequest(request: FriendRequest) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repository.acceptFriendRequest(request.fromUid)
                Toast.makeText(context, "أصبحتوا أصدقاء ✅", Toast.LENGTH_SHORT).show()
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
}
