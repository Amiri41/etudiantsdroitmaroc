package com.etudiantsdroitmaroc.app.ui.chat

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.data.model.ChatThread
import com.etudiantsdroitmaroc.app.data.model.UserProfile
import com.etudiantsdroitmaroc.app.data.remote.ChatRepository
import com.etudiantsdroitmaroc.app.databinding.FragmentChatListBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.etudiantsdroitmaroc.app.R

class ChatListFragment : Fragment() {

    private var _binding: FragmentChatListBinding? = null
    private val binding get() = _binding!!

    private val repository = ChatRepository()
    private lateinit var threadAdapter: ThreadAdapter
    private lateinit var onlineAdapter: OnlineUserAdapter
    private var allThreads: List<ChatThread> = emptyList()
    private val myUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    /** محادثة جديدة: لائحة الأصدقاء، ومن بعد كنحلو المحادثة */
    private fun showNewChatDialog() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val uids = repository.getMyFriendsUids().toList()
                if (uids.isEmpty()) {
                    android.widget.Toast.makeText(
                        context, "زيد شي صديق باش تبدا محادثة", android.widget.Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                val profiles = repository.getProfiles(uids, null)
                if (profiles.isEmpty()) return@launch
                showFriendsPicker(profiles)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.widget.Toast.makeText(
                    context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /** نافذة «محادثة جديدة» بستيل التطبيق: لائحة الأصدقاء بصورهم، والضغط كيحل المحادثة */
    private fun showFriendsPicker(profiles: List<UserProfile>) {
        val ctx = context ?: return
        val b = com.etudiantsdroitmaroc.app.databinding.DialogNewChatBinding.inflate(layoutInflater)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(ctx).setView(b.root).create()
        val d = resources.displayMetrics.density
        profiles.forEach { p ->
            val row = com.etudiantsdroitmaroc.app.databinding.ItemPickUserBinding
                .inflate(layoutInflater, b.llFriends, false)
            row.tvPickName.text = p.name
            if (p.photoUrl.isNotEmpty()) {
                com.etudiantsdroitmaroc.app.utils.ImageLoader.load(row.ivPickPhoto, p.photoUrl)
            }
            row.root.setOnClickListener {
                dialog.dismiss()
                openChatWith(p)
            }
            b.llFriends.addView(row.root)
        }
        // إلا كانو بزاف، اللائحة كتسد حوالي 6 صفوف وكتصير قابلة للتمرير
        val maxRows = 6
        if (profiles.size > maxRows) {
            b.svFriends.layoutParams.height = (54 * d).toInt() * maxRows
        }
        com.etudiantsdroitmaroc.app.ui.common.AppDialog.styleWindow(ctx, dialog)
    }

    private fun openChatWith(profile: UserProfile) {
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
                android.widget.Toast.makeText(
                    context, com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e), android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.header.tvHeaderTitle.setText(R.string.nav_chat)
        // البحث: زر الهيدر كيبين سطر البحث ويحط عليه الفوكوس
        binding.header.btnHeaderSearch.setOnClickListener {
            binding.searchRow.visibility = View.VISIBLE
            binding.etSearch.requestFocus()
        }
        // زر الكتابة العائم: محادثة جديدة مع شي صديق
        binding.fabNewChat.setOnClickListener { showNewChatDialog() }

        var wasOffline = false
        com.etudiantsdroitmaroc.app.utils.NetworkStatus.online.observe(viewLifecycleOwner) { on ->
            if (on) { if (wasOffline) { wasOffline = false; loadData() } } else wasOffline = true
        }


        onlineAdapter = OnlineUserAdapter(emptyList()) { user -> openUserProfile(user) }
        binding.rvOnlineUsers.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        binding.rvOnlineUsers.adapter = onlineAdapter

        threadAdapter = ThreadAdapter(
            emptyList(),
            onClick = { thread -> openThread(thread) },
            onAvatarClick = { uid -> openUserProfileByUid(uid) }
        )
        binding.rvThreads.layoutManager = LinearLayoutManager(context)
        binding.rvThreads.setHasFixedSize(true)
        binding.rvThreads.adapter = threadAdapter

        binding.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                filterThreads(s?.toString().orEmpty())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        loadData()
    }

    private fun filterThreads(query: String) {
        val filtered = if (query.isBlank()) {
            allThreads
        } else {
            allThreads.filter { thread ->
                val otherUid = thread.participantUids.firstOrNull { it != myUid } ?: ""
                val otherName = thread.participantNames[otherUid] ?: ""
                otherName.contains(query, ignoreCase = true)
            }
        }
        threadAdapter.updateData(filtered)
        binding.emptyState.visibility = if (allThreads.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadData() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.errorState?.visibility = View.GONE

            // المتصلين: ما خاصهمش يوقفو المحادثات إلا فشلو
            launch {
                try {
                    onlineAdapter.updateData(repository.getOnlineUsers())
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    android.util.Log.w("EDM", "online users failed", e)
                }
            }

            // 1) عرض فوري من الكاش
            try {
                allThreads = withContext(com.etudiantsdroitmaroc.app.utils.CacheOnly()) { repository.getMyThreads() }
                _binding?.let { filterThreads(it.etSearch.text?.toString().orEmpty()) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
            }

            // 2) السيرفر. الفشل ما كيتخباش: إلا كانت اللائحة فارغة كتبان حالة خطأ بزر إعادة المحاولة
            try {
                allThreads = repository.getMyThreads()
                _binding?.let {
                    it.errorState.visibility = View.GONE
                    filterThreads(it.etSearch.text?.toString().orEmpty())
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.util.Log.e("EDM", "chat list load failed", e)
                val message = com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e)
                if (allThreads.isEmpty()) showLoadError(message)
                else android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showLoadError(message: String) {
        val b = _binding ?: return
        b.emptyState.visibility = View.GONE
        b.errorState.visibility = View.VISIBLE
        b.tvLoadError.text = message
        b.btnRetryChats.setOnClickListener { loadData() }
    }

    private fun openUserProfile(user: UserProfile) = openUserProfileByUid(user.uid)

    private fun openUserProfileByUid(uid: String) {
        if (uid.isEmpty()) return
        val intent = Intent(requireContext(), com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity::class.java)
        intent.putExtra("uid", uid)
        startActivity(intent)
    }

    private fun openThreadWith(user: UserProfile) {
        viewLifecycleOwner.lifecycleScope.launch {
            val threadId = repository.getOrCreateThread(user.uid, user.name)
            val intent = Intent(requireContext(), ChatActivity::class.java)
            intent.putExtra("threadId", threadId)
            intent.putExtra("otherName", user.name)
            intent.putExtra("otherUid", user.uid)
            startActivity(intent)
        }
    }

    private fun openThread(thread: ChatThread) {
        val myUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        val otherUid = thread.participantUids.firstOrNull { it != myUid } ?: ""
        val otherName = thread.participantNames[otherUid] ?: "طالب"

        // إلا ما كانش المعرّف (محادثة قديمة بلا خانة "id"): كنحسبوه بنفس طريقة getOrCreateThread
        val threadId = thread.id.ifEmpty {
            if (otherUid.isEmpty()) "" else listOf(myUid, otherUid).sorted().joinToString("_")
        }
        if (threadId.isEmpty()) return

        val intent = Intent(requireContext(), ChatActivity::class.java)
        intent.putExtra("threadId", threadId)
        intent.putExtra("otherName", otherName)
        intent.putExtra("otherUid", otherUid)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
