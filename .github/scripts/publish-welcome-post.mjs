import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';

const PROJECT = 'etudiants-droit-maroc';
const PLAY = 'https://play.google.com/store/apps/details?id=com.etudiantsdroitmaroc.app';
const IMAGE = 'https://i.ibb.co/Q3jgXqSp/2-welcome-135e564a.png';

const CONTENT = `مرحبا بكم فمجتمع طلبة القانون 👋

هاد التطبيق درناه باش نجمعو فبلاصة وحدة كلشي اللي كيحتاجو طالب القانون فالمغرب: دروس وملخصات PDF من S1 حتى S6، فيديوهات شرح، امتحانات سابقة، ومنتدى للأسئلة والنقاش.

شنو كيخدم بلا إنترنت: الملفات اللي كتحملها كتقراها بلا كونيكسيون، والفيديوهات والمنتدى خاصهم إنترنت.

إلا لقيتي شي مشكل ولا عندك اقتراح، كتب لينا هنا فالمنتدى. وإلا عجبك التطبيق، عطينا تقييم بالنجوم فـ Google Play 🙏
https://play.google.com/store/apps/details?id=com.etudiantsdroitmaroc.app`;

const app = initializeApp({ credential: applicationDefault(), projectId: PROJECT });
const db = getFirestore(app);
const posts = db.collection('posts');

const existing = await posts.where('announcement', '==', true).get();
const already = existing.docs.filter(d => (d.data().imageUrl || '') === IMAGE);
if (already.length) {
  console.log('ALREADY_EXISTS ' + already.map(d => d.id).join(','));
} else {

const ref = posts.doc();
const data = {
  id: ref.id,
  authorUid: 'zcSE6F8cMTM68kgKHM1SrH5KnX33',
  authorName: 'ÉTUDIANTS EN DROIT MAROC',
  authorPhotoUrl: 'https://i.ibb.co/tTVwNNZH/upload-temp.jpg',
  subjectId: '',
  content: CONTENT,
  imageUrl: IMAGE,
  likesCount: 0,
  commentsCount: 0,
  createdAt: Date.now(),
  category: 'إعلان',
  groupId: '',
  linkUrl: PLAY,
  linkLabel: 'قيّم التطبيق',
  announcement: true
};
await ref.set(data);
const snap = await ref.get();
console.log('CREATED ' + ref.id);
console.log(JSON.stringify(snap.data(), null, 2));
}

// ---- credit line for the section photos (CC BY-SA 4.0) on the "من نحن" page ----
const CREDIT = 'صور الأقسام: Wikimedia Commons، Jim Evans و Nabukodinosaure، رخصة CC BY-SA 4.0';
const pages = await db.collection('pages').get();
const about = pages.docs.find(d => (d.data().title || '').includes('من نحن'));
if (!about) {
  console.log('ABOUT_PAGE_NOT_FOUND');
} else {
  const data = about.data();
  const content = data.content || '';
  if (content.includes('CC BY-SA 4.0')) {
    console.log('CREDIT_ALREADY_THERE ' + about.id);
  } else {
    await about.ref.update({ content: (content.trimEnd() + '\n\n' + CREDIT).trim() });
    const after = await about.ref.get();
    console.log('CREDIT_ADDED ' + about.id);
    console.log('CONTENT_TAIL ' + JSON.stringify((after.data().content || '').slice(-160)));
  }
}
process.exit(0);
