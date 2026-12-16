// etudiants-notify: Cloudflare Worker لإرسال الإشعارات (FCM)
// المتغيرات اللي خاصها تكون فـ Cloudflare (Settings > Variables and Secrets):
//   FIREBASE_SERVICE_ACCOUNT  (Secret)  : JSON ديال service account ديال Firebase (كيبقى كيف هو)
//   APP_SECRET                (Secret)  : الكلمة السرية القديمة، فقط للنسخ القديمة من التطبيق (مؤقتا)
//   LEGACY_OFF                (اختياري) : حطها "true" باش تقفل الكلمة السرية القديمة نهائيا
//   ADMIN_UID                 (اختياري) : معرّف الأدمين (إلا ما تحطش، كنستعملو الثابت اللي تحت)
//   IMGBB_API_KEY             (Secret)  : مفتاح imgbb ديال رفع الصور (كيبقى هنا فقط، ما كيدخلش فالتطبيق)

const ADMIN_UID = "pndM3rNT9DRVCPxODaHFFnBO9jU2";
// خيار سهل: إلا ما بغيتيش تزيد Secret، الصق مفتاح imgbb بين الجوج ديال "" هنا، مباشرة فـ Cloudflare.
// (ما تصيفطوش فالمحادثة ولا فـ GitHub. الأفضل يكون Secret باسم IMGBB_API_KEY)
const IMGBB_KEY_IN_CODE = "";

const ALLOWED_ORIGIN = "https://etudiants-droit-maroc.netlify.app";
const JWK_URL = "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com";

// ---------- base64url ----------
function b64urlToBytes(s) {
  s = s.replace(/-/g, "+").replace(/_/g, "/");
  while (s.length % 4) s += "=";
  const bin = atob(s);
  const out = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
  return out;
}
function b64urlToString(s) {
  return new TextDecoder().decode(b64urlToBytes(s));
}
function base64urlEncodeString(str) {
  return btoa(str).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}
function base64urlEncodeArrayBuffer(buf) {
  const bytes = new Uint8Array(buf);
  let binary = "";
  for (let i = 0; i < bytes.byteLength; i++) binary += String.fromCharCode(bytes[i]);
  return btoa(binary).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}

class HttpError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

// ---------- التحقق من Firebase ID token ----------
let jwkCache = { keys: null, exp: 0 };
async function getJwks(force) {
  const now = Date.now();
  if (!force && jwkCache.keys && now < jwkCache.exp) return jwkCache.keys;
  const res = await fetch(JWK_URL);
  if (!res.ok) throw new HttpError(503, "jwk_unavailable");
  const json = await res.json();
  jwkCache = { keys: json.keys || [], exp: now + 3600 * 1000 };
  return jwkCache.keys;
}

async function verifyIdToken(idToken, projectId) {
  const parts = String(idToken || "").split(".");
  if (parts.length !== 3) throw new HttpError(401, "bad_token");
  let header, payload;
  try {
    header = JSON.parse(b64urlToString(parts[0]));
    payload = JSON.parse(b64urlToString(parts[1]));
  } catch (e) {
    throw new HttpError(401, "bad_token");
  }
  if (header.alg !== "RS256" || !header.kid) throw new HttpError(401, "bad_token");

  let keys = await getJwks(false);
  let jwk = keys.find((k) => k.kid === header.kid);
  if (!jwk) {
    keys = await getJwks(true); // مفتاح جديد: نعاودو نجيبو
    jwk = keys.find((k) => k.kid === header.kid);
  }
  if (!jwk) throw new HttpError(401, "unknown_key");

  const key = await crypto.subtle.importKey(
    "jwk",
    { kty: jwk.kty, n: jwk.n, e: jwk.e, alg: "RS256", ext: true },
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["verify"]
  );
  const ok = await crypto.subtle.verify(
    "RSASSA-PKCS1-v1_5",
    key,
    b64urlToBytes(parts[2]),
    new TextEncoder().encode(parts[0] + "." + parts[1])
  );
  if (!ok) throw new HttpError(401, "bad_signature");

  const now = Math.floor(Date.now() / 1000);
  if (payload.aud !== projectId) throw new HttpError(401, "bad_audience");
  if (payload.iss !== "https://securetoken.google.com/" + projectId) throw new HttpError(401, "bad_issuer");
  if (!payload.exp || payload.exp < now - 30) throw new HttpError(401, "expired");
  if (payload.iat && payload.iat > now + 60) throw new HttpError(401, "bad_iat");
  if (!payload.sub || typeof payload.sub !== "string") throw new HttpError(401, "bad_subject");
  return { uid: payload.sub, name: payload.name || "" };
}

// ---------- Firestore REST (بصلاحيات المستعمل نفسو، والقواعد هي اللي كتحكم) ----------
async function fsGet(projectId, path, idToken) {
  const res = await fetch(
    `https://firestore.googleapis.com/v1/projects/${projectId}/databases/(default)/documents/${path}`,
    { headers: { Authorization: "Bearer " + idToken } }
  );
  if (res.status === 404) return null;
  if (res.status === 401 || res.status === 403) throw new HttpError(403, "forbidden");
  if (!res.ok) throw new HttpError(502, "firestore_error");
  return await res.json();
}

function strField(doc, name) {
  return doc && doc.fields && doc.fields[name] && typeof doc.fields[name].stringValue === "string"
    ? doc.fields[name].stringValue
    : "";
}
function listField(doc, name) {
  const vals = doc && doc.fields && doc.fields[name] && doc.fields[name].arrayValue && doc.fields[name].arrayValue.values;
  return (vals || []).map((v) => v.stringValue).filter((v) => typeof v === "string");
}

// ---------- FCM ----------
let accessCache = { token: null, exp: 0 };
let datastoreCache = { token: null, exp: 0 };

// كنسينيو JWT ديال حساب الخدمة ونبدلوه بتوكن ديال Google، بالـ scope اللي بغينا
async function mintAccessToken(serviceAccount, scope) {
  const header = { alg: "RS256", typ: "JWT" };
  const now = Math.floor(Date.now() / 1000);
  const claim = {
    iss: serviceAccount.client_email,
    scope,
    aud: "https://oauth2.googleapis.com/token",
    exp: now + 3600,
    iat: now
  };
  const unsigned = `${base64urlEncodeString(JSON.stringify(header))}.${base64urlEncodeString(JSON.stringify(claim))}`;
  const pemContents = serviceAccount.private_key
    .replace(/-----BEGIN PRIVATE KEY-----/, "")
    .replace(/-----END PRIVATE KEY-----/, "")
    .replace(/\s/g, "");
  const binaryDer = Uint8Array.from(atob(pemContents), (c) => c.charCodeAt(0));
  const cryptoKey = await crypto.subtle.importKey(
    "pkcs8",
    binaryDer.buffer,
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["sign"]
  );
  const signature = await crypto.subtle.sign("RSASSA-PKCS1-v1_5", cryptoKey, new TextEncoder().encode(unsigned));
  const jwt = `${unsigned}.${base64urlEncodeArrayBuffer(signature)}`;

  const tokenRes = await fetch("https://oauth2.googleapis.com/token", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: `grant_type=urn:ietf:params:oauth:grant-type:jwt-bearer&assertion=${jwt}`
  });
  const tokenJson = await tokenRes.json();
  if (!tokenJson.access_token) throw new HttpError(500, "token_failed");
  return tokenJson.access_token;
}

// توكن ديال FCM
async function getAccessToken(serviceAccount) {
  const nowMs = Date.now();
  if (accessCache.token && nowMs < accessCache.exp) return accessCache.token;
  const token = await mintAccessToken(serviceAccount, "https://www.googleapis.com/auth/firebase.messaging");
  accessCache = { token, exp: nowMs + 50 * 60 * 1000 };
  return accessCache.token;
}

// توكن ديال Firestore: كنقراو بيه إعدادات المحادثة ديال المستقبل، اللي قواعد الأمان كتخبيها على الآخرين
async function getDatastoreToken(serviceAccount) {
  const nowMs = Date.now();
  if (datastoreCache.token && nowMs < datastoreCache.exp) return datastoreCache.token;
  const token = await mintAccessToken(serviceAccount, "https://www.googleapis.com/auth/datastore");
  datastoreCache = { token, exp: nowMs + 50 * 60 * 1000 };
  return datastoreCache.token;
}

// قراءة وثيقة بحساب الخدمة. إلا فشلت، كنرجعو null وما كنمنعوش الإشعار
async function fsGetAsAdmin(projectId, path, serviceAccount) {
  // أي خطأ هنا (توكن، شبكة، صلاحية) كيرجع null: الإشعار كيمشي عادي ولا ما كيتوقفش
  try {
    const token = await getDatastoreToken(serviceAccount);
    const res = await fetch(
      `https://firestore.googleapis.com/v1/projects/${projectId}/databases/(default)/documents/${path}`,
      { headers: { Authorization: "Bearer " + token } }
    );
    if (!res.ok) {
      console.log("fsGetAsAdmin_status", path, res.status);
      return null;
    }
    return await res.json();
  } catch (e) {
    console.log("fsGetAsAdmin_error", path, (e && e.message) || String(e));
    return null;
  }
}

function boolField(doc, name) {
  return !!(doc && doc.fields && doc.fields[name] && doc.fields[name].booleanValue === true);
}

async function sendFcm(serviceAccount, fcmMessage) {
  const accessToken = await getAccessToken(serviceAccount);
  const res = await fetch(`https://fcm.googleapis.com/v1/projects/${serviceAccount.project_id}/messages:send`, {
    method: "POST",
    headers: { Authorization: `Bearer ${accessToken}`, "Content-Type": "application/json" },
    body: JSON.stringify({ message: fcmMessage })
  });
  const json = await res.json().catch(() => ({}));
  return { status: res.status, json };
}

// ---------- أدوات ----------
const ID_RE = /^[A-Za-z0-9_-]{1,128}$/;
function clip(v, n) {
  return String(v == null ? "" : v).slice(0, n);
}
function corsHeaders(request) {
  const origin = request.headers.get("Origin");
  const h = {
    "Access-Control-Allow-Methods": "POST, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, Authorization, X-App-Secret",
    Vary: "Origin"
  };
  if (origin && origin === ALLOWED_ORIGIN) h["Access-Control-Allow-Origin"] = origin;
  return h;
}
function json(request, status, obj) {
  return new Response(JSON.stringify(obj), {
    status,
    headers: { "Content-Type": "application/json", ...corsHeaders(request) }
  });
}

// حد بسيط (best effort) لعدد الإشعارات فالدقيقة لكل مستعمل
const rate = new Map();
function rateLimited(uid) {
  const now = Date.now();
  const arr = (rate.get(uid) || []).filter((t) => now - t < 60000);
  if (arr.length >= 30) {
    rate.set(uid, arr);
    return true;
  }
  arr.push(now);
  rate.set(uid, arr);
  return false;
}

// ---------- الأنواع ----------
async function handleChat(body, caller, idToken, sa) {
  const { threadId, title, message, messageId } = body;
  if (!ID_RE.test(String(threadId || ""))) throw new HttpError(400, "bad_threadId");
  const thread = await fsGet(sa.project_id, `chat_threads/${threadId}`, idToken);
  if (!thread) throw new HttpError(403, "forbidden");
  const uids = listField(thread, "participantUids");
  if (!uids.includes(caller.uid)) throw new HttpError(403, "forbidden");
  const other = uids.find((u) => u !== caller.uid);
  if (!other) throw new HttpError(400, "no_recipient");

  // إلا كان المستقبل كاتم هاد المحادثة، ما كنصيفطوش ليه حتى إشعار
  const settings = await fsGetAsAdmin(sa.project_id, `users/${other}/chat_settings/${threadId}`, sa);
  if (boolField(settings, "muted")) return { status: 200, json: { sent: false, reason: "muted" } };

  const userDoc = await fsGet(sa.project_id, `users/${other}`, idToken);
  const token = strField(userDoc, "fcmToken");
  if (!token) return { status: 200, json: { sent: false, reason: "no_token" } };

  const t = clip(title, 100);
  const data = { title: t, body: clip(message, 300), kind: "chat", threadId, otherUid: caller.uid, otherName: t };
  if (messageId && ID_RE.test(String(messageId))) data.messageId = String(messageId);
  return sendFcm(sa, { token, data, android: { priority: "high" } });
}

// إشعار رسالة فمجموعة: كيتأكد بلي المرسل عضو فالمجموعة، وكيصيفط لبقية الأعضاء اللي عندهم توكن
async function handleGroupChat(body, caller, idToken, sa) {
  const { groupId, title, message } = body;
  if (!ID_RE.test(String(groupId || ""))) throw new HttpError(400, "bad_groupId");
  const group = await fsGet(sa.project_id, `forum_groups/${groupId}`, idToken);
  if (!group) throw new HttpError(403, "forbidden");
  const members = listField(group, "memberUids");
  if (!members.includes(caller.uid)) throw new HttpError(403, "forbidden");

  const groupName = clip(strField(group, "name") || title, 60);
  const senderName = clip(title, 60);
  const preview = clip(message, 200);
  const targets = members.filter((u) => u && u !== caller.uid).slice(0, 60);
  let sent = 0;
  for (const uid of targets) {
    // إلا كان العضو كاتم المجموعة، ما كنصيفطوش ليه (قراية وحدة لكل عضو، ولو فشلت كيمشي الإشعار)
    const prefs = await fsGetAsAdmin(sa.project_id, `users/${uid}/chat_settings/${groupId}`, sa);
    if (boolField(prefs, "muted")) continue;
    const userDoc = await fsGet(sa.project_id, `users/${uid}`, idToken);
    const token = strField(userDoc, "fcmToken");
    if (!token) continue;
    const data = {
      title: groupName,
      body: senderName ? `${senderName}: ${preview}` : preview,
      kind: "group_chat",
      groupId,
      groupName
    };
    const r = await sendFcm(sa, { token, data, android: { priority: "high" } });
    if (r && r.status === 200) sent++;
  }
  return { status: 200, json: { sent } };
}

// إشعار إعجاب/تعليق على منشور: كيتأكد بلي الإعجاب/التعليق كاين فعلا وديال المرسل، والمستقبل هو كاتب المنشور
async function handlePostActivity(body, caller, idToken, sa) {
  const { postId, action, commentId, title, message } = body;
  if (!ID_RE.test(String(postId || ""))) throw new HttpError(400, "bad_postId");
  if (action !== "like" && action !== "comment") throw new HttpError(400, "bad_action");
  const post = await fsGet(sa.project_id, `posts/${postId}`, idToken);
  if (!post) throw new HttpError(403, "forbidden");
  const owner = strField(post, "authorUid");
  if (!owner || owner === caller.uid) return { status: 200, json: { sent: false, reason: "self" } };
  if (action === "like") {
    const like = await fsGet(sa.project_id, `posts/${postId}/likes/${caller.uid}`, idToken);
    if (!like) throw new HttpError(403, "forbidden");
  } else {
    if (!ID_RE.test(String(commentId || ""))) throw new HttpError(400, "bad_commentId");
    const c = await fsGet(sa.project_id, `posts/${postId}/comments/${commentId}`, idToken);
    if (!c || strField(c, "authorUid") !== caller.uid) throw new HttpError(403, "forbidden");
  }
  const userDoc = await fsGet(sa.project_id, `users/${owner}`, idToken);
  const token = strField(userDoc, "fcmToken");
  if (!token) return { status: 200, json: { sent: false, reason: "no_token" } };
  const data = { title: clip(title, 100), body: clip(message, 300), kind: "post_activity", postId };
  return sendFcm(sa, { token, data, android: { priority: "high" } });
}

async function handleFriendRequest(body, caller, idToken, sa) {
  const { toUid, title, message } = body;
  if (!ID_RE.test(String(toUid || ""))) throw new HttpError(400, "bad_toUid");
  // لازم يكون كاين طلب الصداقة ديال هاد المستعمل عند الطرف الآخر (القواعد كتسمح للمرسل يقراه)
  const req = await fsGet(sa.project_id, `users/${toUid}/incoming_requests/${caller.uid}`, idToken);
  if (!req) throw new HttpError(403, "forbidden");
  const userDoc = await fsGet(sa.project_id, `users/${toUid}`, idToken);
  const token = strField(userDoc, "fcmToken");
  if (!token) return { status: 200, json: { sent: false, reason: "no_token" } };
  // data-only (بحال post_activity): التطبيق هو اللي كيبني الإشعار، باش الضغط عليه يحل طلبات الصداقة
  const data = { title: clip(title, 100), body: clip(message, 300), kind: "friend_request" };
  return sendFcm(sa, { token, data, android: { priority: "high" } });
}

async function handleTopic(body, caller, adminUid, sa) {
  if (caller.uid !== adminUid) throw new HttpError(403, "admin_only");
  const { topic, title, message, data } = body;
  if (!topic || !title) throw new HttpError(400, "missing_fields");
  const fcm = { topic };
  if (data && typeof data === "object") {
    fcm.data = { title: clip(title, 100), body: clip(message, 500), ...data };
    fcm.android = { priority: "high" };
  } else {
    fcm.notification = { title: clip(title, 100), body: clip(message, 500) };
  }
  return sendFcm(sa, fcm);
}

// الطريقة القديمة (X-App-Secret): كتبقى مؤقتا للنسخ القديمة من التطبيق
async function handleLegacy(body, sa) {
  const { token, topic, title, message, data } = body;
  if (!token && !topic) throw new HttpError(400, "missing_token_or_topic");
  if (!title) throw new HttpError(400, "missing_title");
  const fcm = {};
  if (token) fcm.token = token;
  if (topic) fcm.topic = topic;
  if (data) {
    fcm.data = { title, body: message || "", ...data };
    fcm.android = { priority: "high" };
  } else {
    fcm.notification = { title, body: message || "" };
  }
  return sendFcm(sa, fcm);
}

// حد رفع الصور: 20 صورة فالساعة لكل مستعمل (best effort)
const uploadRate = new Map();
function uploadLimited(uid) {
  const now = Date.now();
  const arr = (uploadRate.get(uid) || []).filter((t) => now - t < 3600000);
  if (arr.length >= 20) {
    uploadRate.set(uid, arr);
    return true;
  }
  arr.push(now);
  uploadRate.set(uid, arr);
  return false;
}

const MAX_UPLOAD_BYTES = 8 * 1024 * 1024;

// رفع صورة لـ imgbb: التطبيق كيصيفط الصورة + ID token، والمفتاح كيبقى فالـ Worker
async function handleUpload(request, env) {
  try {
    const imgbbKey = env.IMGBB_API_KEY || IMGBB_KEY_IN_CODE;
    if (!imgbbKey) throw new HttpError(500, "upload_not_configured");
    let sa;
    try {
      sa = JSON.parse(env.FIREBASE_SERVICE_ACCOUNT);
    } catch (e) {
      throw new HttpError(500, "bad_service_account_config");
    }
    const auth = request.headers.get("Authorization") || "";
    if (!auth.startsWith("Bearer ")) throw new HttpError(401, "unauthorized");
    const caller = await verifyIdToken(auth.slice(7).trim(), sa.project_id);

    const adminUid = env.ADMIN_UID || ADMIN_UID;
    if (caller.uid !== adminUid && uploadLimited(caller.uid)) return json(request, 429, { error: "rate_limited" });

    const ctype = (request.headers.get("Content-Type") || "").split(";")[0].trim().toLowerCase();
    if (!ctype.startsWith("image/")) throw new HttpError(415, "unsupported_type");
    const declared = parseInt(request.headers.get("Content-Length") || "0", 10);
    if (declared > MAX_UPLOAD_BYTES) throw new HttpError(413, "too_large");
    const buf = await request.arrayBuffer();
    if (buf.byteLength === 0) throw new HttpError(400, "empty_body");
    if (buf.byteLength > MAX_UPLOAD_BYTES) throw new HttpError(413, "too_large");

    const form = new FormData();
    form.append("image", new Blob([buf], { type: ctype }), "upload");
    const res = await fetch("https://api.imgbb.com/1/upload?key=" + encodeURIComponent(imgbbKey), {
      method: "POST",
      body: form
    });
    const out = await res.json().catch(() => null);
    if (!res.ok || !out || !out.success || !out.data || !out.data.url) throw new HttpError(502, "upload_failed");
    return json(request, 200, { url: out.data.url });
  } catch (e) {
    if (e instanceof HttpError) return json(request, e.status, { error: e.message });
    return json(request, 500, { error: "server_error" });
  }
}

// ---------- كتالوج المواد والملفات: JSON واحد فـR2، بلا حتى قراية من التطبيق ----------
// الفكرة: التطبيق كيقرا catalog.json من R2 (كاش Cloudflare)، وFirestore كيبقى غير
// للحسابات والمنتدى والمحادثات. الكتالوج كيتبنى من الـworker بالـservice account
// اللي كاين ديجا، وكيتكتب فـR2 بالـbinding (بلا حتى توكن).
//
// باش ما ناكلوش الكوطا: فكل تشغيل كنقراو غير آخر ملف (1 قراية). إلا كان جديد
// على آخر نسخة، كنعاودو نبنيو الكتالوج كامل (حوالي 1000 قراية). يعني التغيير
// كيبان فأقل من ربع ساعة، والقراءات فالنهار قليلة بزاف.

const CATALOG_KEY = "catalog.json";

function fsValue(v) {
  if (!v || typeof v !== "object") return null;
  if ("stringValue" in v) return v.stringValue;
  if ("booleanValue" in v) return v.booleanValue;
  if ("integerValue" in v) return Number(v.integerValue);
  if ("doubleValue" in v) return Number(v.doubleValue);
  if ("timestampValue" in v) return v.timestampValue;
  if ("nullValue" in v) return null;
  if ("arrayValue" in v) return (v.arrayValue.values || []).map(fsValue);
  if ("mapValue" in v) {
    const out = {};
    const f = v.mapValue.fields || {};
    for (const k of Object.keys(f)) out[k] = fsValue(f[k]);
    return out;
  }
  return null;
}

function fsDoc(doc) {
  const out = { id: (doc.name || "").split("/").pop() };
  const f = doc.fields || {};
  for (const k of Object.keys(f)) out[k] = fsValue(f[k]);
  return out;
}

async function fsFetch(url, token) {
  const res = await fetch(url, { headers: { Authorization: "Bearer " + token } });
  if (!res.ok) throw new HttpError(502, "firestore_" + res.status);
  return res.json();
}

/** كل وثائق مجموعة (بالصفحات) */
async function fsListAll(base, path, token, pageSize) {
  const out = [];
  let pageToken = "";
  do {
    const url = `${base}/${path}?pageSize=${pageSize || 300}${pageToken ? "&pageToken=" + encodeURIComponent(pageToken) : ""}`;
    const json = await fsFetch(url, token);
    (json.documents || []).forEach((d) => out.push(fsDoc(d)));
    pageToken = json.nextPageToken || "";
  } while (pageToken);
  return out;
}

/** كل ملفات كل المواد بضربة وحدة (collection group) */
async function fsAllPdfs(base, token) {
  const out = [];
  let pageToken = "";
  do {
    const body = {
      structuredQuery: {
        from: [{ collectionId: "pdfs", allDescendants: true }],
        limit: 300
      }
    };
    if (pageToken) body.structuredQuery.offset = Number(pageToken);
    const res = await fetch(`${base}:runQuery`, {
      method: "POST",
      headers: { Authorization: "Bearer " + token, "Content-Type": "application/json" },
      body: JSON.stringify(body)
    });
    if (!res.ok) throw new HttpError(502, "firestore_runquery_" + res.status);
    const rows = await res.json();
    const docs = rows.filter((r) => r.document).map((r) => {
      const d = fsDoc(r.document);
      // اسم الوثيقة: projects/x/databases/(default)/documents/subjects/{sid}/pdfs/{pid}
      const parts = (r.document.name || "").split("/");
      d.subjectId = parts[parts.length - 3] || "";
      return d;
    });
    docs.forEach((d) => out.push(d));
    pageToken = docs.length === 300 ? String(out.length) : "";
  } while (pageToken);
  return out;
}

/** آخر ملف تزاد: قراية وحدة، كافية باش نعرفو واش تبدل شي حاجة */
async function newestPdfStamp(base, token) {
  const body = {
    structuredQuery: {
      from: [{ collectionId: "pdfs", allDescendants: true }],
      orderBy: [{ field: { fieldPath: "uploadedAt" }, direction: "DESCENDING" }],
      limit: 1
    }
  };
  const res = await fetch(`${base}:runQuery`, {
    method: "POST",
    headers: { Authorization: "Bearer " + token, "Content-Type": "application/json" },
    body: JSON.stringify(body)
  });
  if (!res.ok) throw new HttpError(502, "firestore_runquery_" + res.status);
  const rows = await res.json();
  const first = rows.find((r) => r.document);
  if (!first) return "0";
  const d = fsDoc(first.document);
  return String(d.uploadedAt || 0);
}

async function buildCatalog(env) {
  const sa = JSON.parse(env.FIREBASE_SERVICE_ACCOUNT);
  const token = await getDatastoreToken(sa);
  const base = `https://firestore.googleapis.com/v1/projects/${sa.project_id}/databases/(default)/documents`;
  const chapters = await fsListAll(base, "chapters", token);
  const subjects = await fsListAll(base, "subjects", token);
  const pdfs = await fsAllPdfs(base, token);
  const stamp = await newestPdfStamp(base, token);
  const doc = {
    version: Date.now(),
    stamp,
    chapters: chapters.map((c) => ({
      id: c.id, section: c.section, name: c.name, orderIndex: c.orderIndex || 0, active: c.active !== false
    })),
    subjects: subjects.map((s) => ({
      id: s.id, name: s.name, section: s.section, chapterId: s.chapterId || "",
      active: s.active !== false, orderIndex: s.orderIndex || 0, iconUrl: s.iconUrl || ""
    })),
    pdfs: pdfs.map((p) => ({
      id: p.id, subjectId: p.subjectId, title: p.title, description: p.description || "",
      storageUrl: p.storageUrl || "", fileSizeKb: p.fileSizeKb || 0,
      isNew: p.isNew === true, uploadedAt: p.uploadedAt || 0,
      linkOnly: p.linkOnly === true, hidden: p.hidden === true
    }))
  };
  await env.BUCKET.put(CATALOG_KEY, JSON.stringify(doc), {
    httpMetadata: { contentType: "application/json; charset=utf-8", cacheControl: "public, max-age=300" }
  });
  return doc;
}

/** كيخدم الكتالوج من R2، وكيبنيو غير إلا كان خاص */
async function handleCatalog(env, force) {
  if (!env.BUCKET) return new Response(JSON.stringify({ error: "no_bucket_binding" }), { status: 500 });
  let cached = null;
  try {
    const obj = await env.BUCKET.get(CATALOG_KEY);
    if (obj) cached = await obj.text();
  } catch (e) {
    cached = null;
  }
  if (cached && !force) {
    return new Response(cached, {
      headers: { "Content-Type": "application/json; charset=utf-8", "Cache-Control": "public, max-age=300" }
    });
  }
  try {
    const doc = await buildCatalog(env);
    return new Response(JSON.stringify(doc), {
      headers: { "Content-Type": "application/json; charset=utf-8", "Cache-Control": "public, max-age=300" }
    });
  } catch (e) {
    if (cached) return new Response(cached, { headers: { "Content-Type": "application/json; charset=utf-8" } });
    return new Response(JSON.stringify({ error: "catalog_failed" }), { status: 500 });
  }
}

/** cron: كيبني الكتالوج غير إلا تبدل شي ملف جديد */
async function cronCatalog(env) {
  if (!env.BUCKET) return;
  try {
    const sa = JSON.parse(env.FIREBASE_SERVICE_ACCOUNT);
    const token = await getDatastoreToken(sa);
    const base = `https://firestore.googleapis.com/v1/projects/${sa.project_id}/databases/(default)/documents`;
    const stamp = await newestPdfStamp(base, token);
    const obj = await env.BUCKET.get(CATALOG_KEY);
    if (obj) {
      const head = JSON.parse(await obj.text());
      if (String(head.stamp || "") === String(stamp)) return;
    }
    await buildCatalog(env);
  } catch (e) {
    console.log("cron_catalog_failed", String(e && e.message || e));
  }
}

/** استقبال غلاف مولّد (PNG/JPEG) وكتابتو فـR2 فنفس مفتاح الملف */
async function handleCoverUpload(request, env) {
  if (!env.BUCKET) return new Response("no_bucket_binding", { status: 500 });
  const secret = env.COVER_SECRET || "";
  if (!secret || request.headers.get("X-Cover-Secret") !== secret) {
    return new Response("unauthorized", { status: 401 });
  }
  const key = new URL(request.url).searchParams.get("key") || "";
  if (!key || key.includes("..") || !key.endsWith(".cover.jpg")) {
    return new Response("bad_key", { status: 400 });
  }
  const bytes = await request.arrayBuffer();
  if (!bytes || bytes.byteLength < 100) return new Response("empty", { status: 400 });
  await env.BUCKET.put(key, bytes, {
    httpMetadata: { contentType: "image/jpeg", cacheControl: "public, max-age=31536000" }
  });
  return new Response(JSON.stringify({ ok: true, key, size: bytes.byteLength }), {
    headers: { "Content-Type": "application/json" }
  });
}

export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: corsHeaders(request) });
    }

    // كتالوج المواد والملفات (GET، مقروء من R2)، واستقبال الأغلفة المولدة (POST)
    const _url = new URL(request.url);
    if (_url.pathname === "/catalog") {
      const secret = env.COVER_SECRET || "";
      const force = !!secret && _url.searchParams.get("refresh") === "1" &&
        request.headers.get("X-Cover-Secret") === secret;
      return handleCatalog(env, force);
    }
    if (_url.pathname === "/cover" && request.method === "POST") return handleCoverUpload(request, env);

    if (request.method !== "POST") return json(request, 405, { error: "method_not_allowed" });

    if (new URL(request.url).pathname === "/upload") return handleUpload(request, env);

    let body;
    try {
      body = await request.json();
    } catch (e) {
      return json(request, 400, { error: "invalid_json" });
    }

    let sa;
    try {
      sa = JSON.parse(env.FIREBASE_SERVICE_ACCOUNT);
    } catch (e) {
      return json(request, 500, { error: "bad_service_account_config" });
    }

    try {
      const auth = request.headers.get("Authorization") || "";
      let result;

      if (auth.startsWith("Bearer ")) {
        const idToken = auth.slice(7).trim();
        const caller = await verifyIdToken(idToken, sa.project_id);
        const adminUid = env.ADMIN_UID || ADMIN_UID;
        if (caller.uid !== adminUid && rateLimited(caller.uid)) return json(request, 429, { error: "rate_limited" });

        if (body.kind === "chat") result = await handleChat(body, caller, idToken, sa);
        else if (body.kind === "post_activity") result = await handlePostActivity(body, caller, idToken, sa);
        else if (body.kind === "friend_request") result = await handleFriendRequest(body, caller, idToken, sa);
        else if (body.kind === "group_chat") result = await handleGroupChat(body, caller, idToken, sa);
        else if (body.topic) result = await handleTopic(body, caller, adminUid, sa);
        else throw new HttpError(400, "unknown_kind");
      } else {
        const secret = request.headers.get("X-App-Secret");
        const legacyOn = env.APP_SECRET && env.LEGACY_OFF !== "true";
        if (!legacyOn || !secret || secret !== env.APP_SECRET) return json(request, 401, { error: "unauthorized" });
        result = await handleLegacy(body, sa);
      }
      return json(request, result.status, result.json);
    } catch (e) {
      if (e instanceof HttpError) return json(request, e.status, { error: e.message });
      return json(request, 500, { error: "server_error" });
    }
  },

  // Cron: كيحدث الكتالوج غير إلا تزاد ولا تبدل شي ملف
  async scheduled(event, env, ctx) {
    ctx.waitUntil(cronCatalog(env));
  }
};
