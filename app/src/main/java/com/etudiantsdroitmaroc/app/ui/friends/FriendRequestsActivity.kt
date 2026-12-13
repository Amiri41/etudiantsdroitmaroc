package com.etudiantsdroitmaroc.app.ui.friends

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.etudiantsdroitmaroc.app.data.model.FriendRequest
import com.etudiantsdroitmaroc.app.data.model.SentRequest
import com.etudiantsdroitmaroc.app.data.remote.ChatRepository
import com.etudiantsdroitmaroc.app.databinding.ActivityFriendRequestsBinding
import com.etudiantsdroitmaroc.app.utils.Plural
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * طلبات الصداقة: الطلبات الواصلة (صفوف رقيقة: أفاتار بحلقة ذهبية، الاسم، الأصدقاء المشتركون،
 * الوقت، تأكيد أزرق + حذف هادي)، والطلبات المرسلة تحتهم، والحالة الفارغة.
 */
class FriendRequestsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFriendRequestsBinding
    private val repository = ChatRepository()
    private lateinit var adapter: FriendRequestAdapter
    private lateinit var sentAdapter: SentRequestAdapter

    /** صورة الطالب فطلب الصداقة: كتحل بروفيلو */
    private fun openProfile(uid: String) {
        if (uid.isEmpty()) return
        startActivity(
            Intent(this, com.etudiantsdroitmaroc.app.ui.userprofile.UserProfileActivity::class.java)
                .putExtra("uid", uid)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFriendRequestsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.tvHeaderTitle.text = "طلبات الصداقة"
        binding.header.btnHeaderBack.visibility = View.VISIBLE
        binding.header.btnHeaderBack.setOnClickListener { finish() }
        binding.header.btnHeaderSearch.visibility = View.GONE

        adapter = FriendRequestAdapter(emptyList(), ::onAccept, ::onDecline, ::openProfile)
        binding.rvRequests.layoutManager = LinearLayoutManager(this)
        binding.rvRequests.adapter = adapter

        sentAdapter = SentRequestAdapter(emptyList(), ::onCancelSent)
        binding.rvSent.layoutManager = LinearLayoutManager(this)
        binding.rvSent.adapter = sentAdapter

        binding.chipSuggestions.setOnClickListener { finishWithTab("suggestions") }
        binding.chipFriends.setOnClickListener { finishWithTab("friends") }
        binding.btnEmptySuggestions.setOnClickListener { finishWithTab("suggestions") }

        loadAll()
    }

    /** كنرجعو لشاشة الأصدقاء على التبويب اللي تختار */
    private fun finishWithTab(tab: String) {
        setResult(Activity.RESULT_OK, Intent().putExtra("tab", tab))
        finish()
    }

    private fun loadAll() {
        lifecycleScope.launch {
            try {
                val requests = repository.getIncomingRequests()
                adapter.updateData(requests)
                adapter.updateMutuals(loadMutualCounts(requests))

                val hasIncoming = requests.isNotEmpty()
                binding.secIncoming.visibility = if (hasIncoming) View.VISIBLE else View.GONE
                binding.emptyIncoming.visibility = if (hasIncoming) View.GONE else View.VISIBLE
                binding.tvRequestsCount.text = requests.size.toString()
                binding.tvRequestsCount.visibility = if (hasIncoming) View.VISIBLE else View.GONE
                binding.tvIncomingCount.text = requests.size.toString() + " " +
                    Plural.label(requests.size, "طلب", "طلبات")

                val sent = resolveSent(repository.getSentRequests())
                sentAdapter.updateData(sent)
                binding.secSent.visibility = if (sent.isEmpty()) View.GONE else View.VISIBLE
                binding.tvSentCount.text = sent.size.toString() + " " +
                    Plural.label(sent.size, "طلب مرسل", "طلبات مرسلة")
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(
                    this@FriendRequestsActivity,
                    com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * الأصدقاء المشتركون لكل طلب: تقاطع اللائحتين. قراءة وحدة لليائحة ديالي + قراءة لكل طلب،
     * وكنوقفو ف 12 صف باش ما نكتروش القراءات.
     */
    private suspend fun loadMutualCounts(requests: List<FriendRequest>): Map<String, Int> {
        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: return emptyMap()
        if (requests.isEmpty()) return emptyMap()
        return try {
            val db = FirebaseFirestore.getInstance()
            val mine = db.collection("users").document(myUid).collection("friends")
                .get().await().documents.map { it.id }.toSet()
            if (mine.isEmpty()) return emptyMap()
            val out = HashMap<String, Int>()
            requests.take(12).forEach { r ->
                val theirs = db.collection("users").document(r.fromUid).collection("friends")
                    .get().await().documents.map { it.id }.toSet()
                val n = mine.intersect(theirs).size
                if (n > 0) out[r.fromUid] = n
            }
            out
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            emptyMap()
        }
    }

    /** الطلبات المرسلة فيها غير الـ uid، كناخدو الاسم والصورة من وثيقة المستخدم */
    private suspend fun resolveSent(list: List<SentRequest>): List<SentRequest> {
        if (list.isEmpty()) return emptyList()
        val db = FirebaseFirestore.getInstance()
        return list.take(20).map { r ->
            try {
                val doc = db.collection("users").document(r.toUid).get().await()
                r.copy(
                    name = doc.getString("name") ?: "مستخدم",
                    photoUrl = doc.getString("photoUrl") ?: ""
                )
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                r.copy(name = "مستخدم")
            }
        }
    }

    private fun onAccept(request: FriendRequest) {
        lifecycleScope.launch {
            try {
                repository.acceptFriendRequest(request.fromUid)
                Toast.makeText(this@FriendRequestsActivity, "أصبحتما صديقين", Toast.LENGTH_SHORT).show()
                loadAll()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(
                    this@FriendRequestsActivity,
                    com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun onDecline(request: FriendRequest) {
        lifecycleScope.launch {
            try {
                repository.declineFriendRequest(request.fromUid)
                loadAll()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(
                    this@FriendRequestsActivity,
                    com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun onCancelSent(request: SentRequest) {
        lifecycleScope.launch {
            try {
                repository.cancelFriendRequest(request.toUid)
                loadAll()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Toast.makeText(
                    this@FriendRequestsActivity,
                    com.etudiantsdroitmaroc.app.utils.ErrorUtils.friendly(e),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
