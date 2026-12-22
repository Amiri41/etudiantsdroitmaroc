package com.etudiantsdroitmaroc.app.data.model

import com.google.firebase.firestore.PropertyName

/** مادة قانونية (بحال: القانون المدني، الدستوري...) */
data class Subject(
    var id: String = "",
    var name: String = "",
    var category: String = "", // "private" أو "public" (احتفظنا بيه للتوافق القديم)
    var section: String = "private", // "private" | "public" | "master" | "phd" | "general"
    var semester: Int = 0, // قديم - احتفظنا بيه للتوافق، الفصول دابا ديناميكية عبر chapterId
    var chapterId: String = "", // مرتبط بـ Chapter ديناميكي (خاص بـ private/public فقط)
    @get:PropertyName("active") @set:PropertyName("active")
    var active: Boolean = true,
    var iconUrl: String = "",
    var orderIndex: Int = 0,
    /** المسالك اللي كتنتمي ليها المادة (فارغة = «وحدات أخرى») */
    var parcoursIds: List<String> = emptyList()
)

/**
 * مسلك داخل القانون الخاص ولا العام (S5/S6): مثلا «المهن القانونية والقضائية».
 * مرتبط بفصل، والمواد كتتربط بالمسلك عبر Subject.parcoursIds.
 */
data class Parcours(
    var id: String = "",
    var name: String = "",
    var section: String = "private", // "private" | "public"
    var chapterId: String = "", // الفصل (S5/S6) اللي كينتمي ليه المسلك
    var orderIndex: Int = 0,
    var lang: String = "ar", // "ar" ولا "fr"
    @get:PropertyName("active") @set:PropertyName("active")
    var active: Boolean = true
)

/** فصل ديناميكي (بدال S1-S6 الثابتة) - الأدمين كيسمي ويزيد ويحيد قد ما بغا */
data class Chapter(
    var id: String = "",
    var section: String = "", // "private" أو "public"
    var name: String = "", // مثلا "الفصل 1" - قابل للتسمية من الأدمين
    var orderIndex: Int = 0,
    @get:PropertyName("active") @set:PropertyName("active")
    var active: Boolean = true
)

/** تحكم فظهور الأقسام الرئيسية الستة من الأدمين */
data class AppSectionsConfig(
    var showPrivate: Boolean = true,
    var showPublic: Boolean = true,
    var showVideos: Boolean = true,
    var showMaster: Boolean = true,
    var showPhd: Boolean = true,
    var showGeneral: Boolean = true
)

/** ملف PDF مرتبط بمادة */
data class PdfDocument(
    var id: String = "",
    var subjectId: String = "",
    var title: String = "",
    var storageUrl: String = "",
    var coverImageUrl: String = "",
    var description: String = "",
    var fileSizeKb: Long = 0,
    @get:PropertyName("isNew") @set:PropertyName("isNew")
    var isNew: Boolean = false,
    var uploadedAt: Long = System.currentTimeMillis(),
    /** true = رابط خارجي (صفحة ويب): كيتحل مباشرة فالمتصفح بلا قارئ PDF */
    var linkOnly: Boolean = false,
    /** true = مخبي مؤقتا من التطبيق (البيانات كتبقى) */
    var hidden: Boolean = false
)

/** منشور فالمنتدى (مرتبط بمادة أو عام) */
data class Post(
    var id: String = "",
    var authorUid: String = "",
    var authorName: String = "",
    var authorPhotoUrl: String = "",
    var subjectId: String = "", // فارغ = منتدى عام
    var content: String = "",
    var imageUrl: String = "",
    var likesCount: Int = 0,
    var commentsCount: Int = 0,
    var createdAt: Long = System.currentTimeMillis(),
    var category: String = "سؤال", // سؤال / ملخص / نقاش (الإعلانات كتجي من الحساب الرسمي)
    var groupId: String = "", // فارغ = المنشورات العامة، وإلا منشور داخل مجموعة
    var linkUrl: String = "", // رابط المنشور: كيبان زر لتحت المنشور، والضغط على الصورة كيحل نفس الرابط
    var linkLabel: String = "", // نص الزر. فارغ = كيتحدد أوتوماتيكيا (قيّم التطبيق / فتح الرابط)
    var announcement: Boolean = false, // منشور مثبت (إعلان الترحيب): كيبقى فوق الجميع
    var visibility: String = "public" // public = للعامة، friends = للأصدقاء فقط (كيتبان فتبويب الأصدقاء)
)

data class Comment(
    var id: String = "",
    var postId: String = "",
    var authorUid: String = "",
    var authorName: String = "",
    var authorPhotoUrl: String = "",
    var content: String = "",
    var imageUrl: String = "",
    var createdAt: Long = System.currentTimeMillis(),
    var parentId: String = "",          // الرد على تعليق: معرّف التعليق الأب (فارغ = تعليق عادي)
    var likesCount: Long = 0L           // عدد الإعجابات على التعليق
)

/** محادثة خاصة بين طالبين */
data class ChatThread(
    var id: String = "",
    var participantUids: List<String> = emptyList(),
    var participantNames: Map<String, String> = emptyMap(),
    var lastMessage: String = "",
    var lastMessageAt: Long = System.currentTimeMillis(),
    var unreadCounts: Map<String, Long> = emptyMap(), // uid -> عدد الرسائل غير المقروءة
    var lastSenderUid: String = "" // شكون كتب آخر رسالة (باش نكتبو "أنت:" فاللائحة)
)

data class ChatMessage(
    var id: String = "",
    var senderUid: String = "",
    var text: String = "",
    var type: String = "text", // "text" أو "image"
    var imageUrl: String = "",
    var sentAt: Long = System.currentTimeMillis(),
    var seen: Boolean = false,
    var deliveredAt: Long = 0L, // وقت وصول الرسالة لتطبيق المستقبل (0 = ما وصلاتش)
    var seenAt: Long = 0L,      // وقت قراءتها
    var replyToId: String = "", // رد على رسالة (فارغ = رسالة عادية)
    var replyText: String = "", // نص مختصر من الرسالة المردود عليها
    var forwarded: Boolean = false, // رسالة محوّلة من محادثة أخرى
    @get:com.google.firebase.firestore.Exclude var pending: Boolean = false, // محلي فقط: قيد الإرسال (ما كيتكتبش فـ Firestore)
    @get:com.google.firebase.firestore.Exclude var failed: Boolean = false,  // محلي فقط: ما صيفطاتش (بلا انترنت)
    var participantUids: List<String> = emptyList() // مكررة عمدا هنا باش قواعد الأمان تتحقق بلا ما تحتاج تقرا الوثيقة الأصل (كيفادي مشكل السباق مع المحادثات الجداد)
)

/** صفحة عامة (من نحن، الخصوصية، روابط...) - محتواها كامل قابل للتعديل من لوحة التحكم */
data class AppPage(
    var id: String = "",
    var title: String = "",
    var type: String = "text", // "text" أو "link"
    var content: String = "",  // نص الصفحة (إلا type = text)
    var url: String = "",      // رابط خارجي (إلا type = link)
    var iconName: String = "",
    var subtitle: String = "", // وصف قصير كيبان تحت العنوان (اختياري)
    @get:PropertyName("active") @set:PropertyName("active")
    var active: Boolean = true,
    var orderIndex: Int = 0
)
data class UserProfile(
    var uid: String = "",
    var name: String = "",
    var email: String = "",
    var photoUrl: String = "",
    var university: String = "",
    var level: String = "",
    var isOnline: Boolean = false,   // قديم: الحالة دابا فـ presence/{uid}
    var lastSeen: Long = 0L,
    var coverUrl: String = "",       // صورة الغلاف فالبروفايل (فارغة = الشريط الكحلي)
    var youtubeUrl: String = ""      // رابط قناة يوتيوب (فارغ = ما كيبانش فالبروفايل)
)

/** بانر/إعلان كيتحكم فيه الأدمين، كيبان للمستخدم ملي يحل التطبيق */
data class AppAnnouncement(
    var type: String = "promo", // "promo" أو "update"
    var title: String = "",
    var message: String = "",
    var imageUrl: String = "",
    var linkUrl: String = "",
    var active: Boolean = false,
    var intervalMinutes: Int = 0, // 0 = مرة وحدة بس، >0 = يتكرر كل X دقيقة مادام التطبيق نشيط
    var updatedAt: Long = 0,
    var buttonText: String = "",   // نص الزر (فارغ = "اكتشف المزيد")
    var rewardText: String = "",   // غير مستعمل: الإعلان كيقول "شاهد" ديما، ما كاين حتى وعد
    var htmlContent: String = "",  // كود HTML+CSS اختياري (بلا JavaScript): إلا كان موجود كيعوض التصميم الجاهز
    var videoUrl: String = "",     // رابط فيديو: يوتيوب (مشغل التطبيق) أو mp4 مباشر (داخل الإعلان)؛ غير ذلك كيتحل كرابط
    var minGapMinutes: Int = 15,   // الفاصل بين ظهورين (الحد الأدنى 5 فالتطبيق)
    var maxPerDay: Int = 3,        // أقصى عدد مرات فاليوم لكل مستعمل (1..10)
    var showAfterPdf: Boolean = true,    // يبان بعد ما يسد المستخدم ملف PDF
    var showAfterVideo: Boolean = true   // يبان بعد ما يسد المستخدم فيديو
)

/** طلب صداقة معلق (بحال فيسبوك: طلب → قبول/رفض) */
data class FriendRequest(
    var fromUid: String = "",
    var fromName: String = "",
    var fromPhoto: String = "",
    var timestamp: Long = System.currentTimeMillis()
)

/** طلب صداقة مرسل مني ومازال ما تجاوبش عليه (من collection group ديال incoming_requests) */
data class SentRequest(
    var toUid: String = "",
    var name: String = "",
    var photoUrl: String = "",
    var timestamp: Long = 0L
)

/** مجموعة/مجتمع فالمنتدى (بحال مجموعات واتساب) */
data class ForumGroup(
    var id: String = "",
    var name: String = "",
    var description: String = "",
    var iconUrl: String = "",
    var creatorUid: String = "",
    var creatorName: String = "",
    var memberUids: List<String> = emptyList(),
    var createdAt: Long = System.currentTimeMillis(),
    var adminUids: List<String> = emptyList(), // أدمينات زايدين على اللي خلقها
    var pendingUids: List<String> = emptyList(), // طلبات الانضمام اللي كتسنى موافقة الأدمين
    /**
     * طريقة الانضمام: [JOIN_MODE_AUTO] الطالب كيدخل مباشرة، ولا [JOIN_MODE_MANUAL]
     * كيصيفط طلب وكيتسنى موافقة أدمين المجموعة.
     * فارغة = مجموعة قديمة (قبل ما توجد الخانة): كيتحدد من [isPrivate]، خاصة = بموافقة.
     */
    var joinMode: String = "",
    /** مخفية من لائحة المجموعات (كيتحكم فيها الأدمين من لوحة التحكم). ماشي عضو فيها = ما كيشوفهاش */
    var hidden: Boolean = false,
    var isPrivate: Boolean = false,
    var lastMessage: String = "",                                  // آخر رسالة فالمجموعة (لليستة)
    var lastMessageAt: Long = 0L,
    var lastSenderUid: String = "",
    var unreadCounts: Map<String, Long> = emptyMap()               // عدادات غير مقروءة لكل عضو
) {
    /** واش الانضمام كيتسنى موافقة الأدمين؟ (كيتحسب، ما كيتكتبش فـ Firestore) */
    @get:com.google.firebase.firestore.Exclude
    val manualJoin: Boolean
        get() = when (joinMode) {
            JOIN_MODE_AUTO -> false
            JOIN_MODE_MANUAL -> true
            else -> isPrivate
        }

    companion object {
        const val JOIN_MODE_AUTO = "auto"
        const val JOIN_MODE_MANUAL = "manual"
    }
}

/** رسالة داخل مجموعة (فيها اسم المرسل، بخلاف الدردشة الفردية) */
data class GroupMessage(
    var id: String = "",
    var senderUid: String = "",
    var senderName: String = "",
    var senderPhoto: String = "",
    var text: String = "",
    var type: String = "text", // "text" أو "image"
    var imageUrl: String = "",
    var sentAt: Long = System.currentTimeMillis(),
    var replyToId: String = "",   // رد على رسالة فالمجموعة (فارغ = رسالة عادية)
    var replyText: String = ""    // نص مختصر من الرسالة المردود عليها
)

/** فيديو تعليمي (يوتيوب) كيتحكم فيه الأدمين، مرتبط بمادة معينة */
/** مادة خاصة بالفيديوهات فقط - مستقلة تماما عن مواد PDF، عندها الشجرة ديالها (قسم/فصل/مادة) */
data class VideoSubject(
    var id: String = "",
    var name: String = "",
    var section: String = "private", // "private" | "public"
    var chapterId: String = "", // مرتبط بـ VideoChapter
    var iconUrl: String = "",
    var orderIndex: Int = 0,
    @get:PropertyName("active") @set:PropertyName("active")
    var active: Boolean = true,
    /** المسالك اللي كتنتمي ليها مادة الفيديو (فارغة = «وحدات أخرى») */
    var parcoursIds: List<String> = emptyList()
)

data class VideoLesson(
    var id: String = "",
    var videoSubjectId: String = "",
    var title: String = "",
    var description: String = "",
    var youtubeId: String = "",
    var thumbnailUrl: String = "",
    /** مدة الفيديو كنص جاهز ("12:30") - اختيارية: كتبان فالشارة غير إلا كانت مسجلة */
    var duration: String = "",
    @get:PropertyName("active") @set:PropertyName("active")
    var active: Boolean = true,
    var orderIndex: Int = 0,
    var createdAt: Long = System.currentTimeMillis()
)

/** إبلاغ عن محتوى (منشور/تعليق/رسالة/مستخدم) - كيتخزن باش يشوفو الأدمين ويتخذ إجراء */
data class Report(
    var id: String = "",
    var reporterUid: String = "",
    var reporterName: String = "",
    var targetType: String = "", // "post" | "comment" | "message" | "user"
    var targetId: String = "",
    var targetPath: String = "", // المسار الكامل للوثيقة (باش الأدمين يمسحها)
    var targetOwnerUid: String = "",
    var targetOwnerName: String = "",
    var reason: String = "",
    var extraDetails: String = "",
    var status: String = "pending", // "pending" | "reviewed"
    var createdAt: Long = System.currentTimeMillis()
)
