// Conservative title/label cleaning for the library data.
// Dry-run by default. Pass --apply to write.
import { createSign } from 'node:crypto';

const PROJECT = 'etudiants-droit-maroc';
const BASE = `https://firestore.googleapis.com/v1/projects/${PROJECT}/databases/(default)/documents`;
const APPLY = process.argv.includes('--apply');

const log = (...a) => console.log(...a);

function serviceAccount() {
  const raw = process.env.FIREBASE_SERVICE_ACCOUNT_JSON;
  if (raw) return JSON.parse(raw);
  return null;
}

let cachedToken = null, tokenExpiresAt = 0;
async function accessToken() {
  const sa = serviceAccount();
  if (!sa) throw new Error('no service account in FIREBASE_SERVICE_ACCOUNT_JSON');
  const now = Math.floor(Date.now() / 1000);
  if (cachedToken && now < tokenExpiresAt - 60) return cachedToken;
  const header = Buffer.from(JSON.stringify({ alg: 'RS256', typ: 'JWT' })).toString('base64url');
  const claims = Buffer.from(JSON.stringify({
    iss: sa.client_email,
    scope: 'https://www.googleapis.com/auth/datastore',
    aud: 'https://oauth2.googleapis.com/token',
    exp: now + 3600, iat: now,
  })).toString('base64url');
  const signer = createSign('RSA-SHA256');
  signer.update(`${header}.${claims}`);
  const assertion = `${header}.${claims}.${signer.sign(sa.private_key).toString('base64url')}`;
  const res = await fetch('https://oauth2.googleapis.com/token', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({ grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer', assertion }),
  });
  if (!res.ok) throw new Error(`auth failed: HTTP ${res.status} ${await res.text().catch(() => '')}`);
  const body = await res.json();
  cachedToken = body.access_token;
  tokenExpiresAt = now + Number(body.expires_in || 3600);
  return cachedToken;
}

async function fsFetch(url, init = {}) {
  const token = await accessToken();
  return fetch(url, { ...init, headers: { ...(init.headers || {}), Authorization: `Bearer ${token}` } });
}

function decodeValue(v) {
  if (!v || typeof v !== 'object') return undefined;
  if ('stringValue' in v) return v.stringValue;
  if ('booleanValue' in v) return v.booleanValue;
  if ('integerValue' in v) return Number(v.integerValue);
  if ('timestampValue' in v) return Date.parse(v.timestampValue);
  if ('arrayValue' in v) return (v.arrayValue.values || []).map(decodeValue);
  if ('mapValue' in v) { const o = {}; for (const [k, x] of Object.entries(v.mapValue.fields || {})) o[k] = decodeValue(x); return o; }
  return undefined;
}
function decodeDoc(doc) {
  const d = {};
  for (const [k, v] of Object.entries(doc.fields || {})) d[k] = decodeValue(v);
  d.__name = doc.name;
  d.id = doc.name.split('/').pop();
  return d;
}
async function listCollection(path) {
  const out = []; let token = '';
  do {
    const url = `${BASE}/${path}?pageSize=300${token ? `&pageToken=${token}` : ''}`;
    const res = await fsFetch(url);
    if (!res.ok) throw new Error(`HTTP ${res.status} listing ${path}: ${await res.text().catch(() => '')}`);
    const body = await res.json();
    for (const doc of body.documents || []) out.push(decodeDoc(doc));
    token = body.nextPageToken || '';
  } while (token);
  return out;
}

function decodeEntities(s) {
  return s
    .replace(/&#x([0-9a-fA-F]+);/g, (_, h) => String.fromCodePoint(parseInt(h, 16)))
    .replace(/&#(\d+);/g, (_, d) => String.fromCodePoint(parseInt(d, 10)))
    .replace(/&quot;/g, '"').replace(/&#39;/g, "'").replace(/&lt;/g, '<').replace(/&gt;/g, '>')
    .replace(/&amp;/g, '&');
}

/** returns the cleaned string, or null when nothing clearly needed changing */
export function cleanTitle(raw) {
  if (typeof raw !== 'string' || !raw.trim()) return null;
  let s = raw;
  s = decodeEntities(s);
  s = s.replace(/\s*\.(pdf|PDF|docx?|DOCX?|pptx?)\s*$/, '');   // file extension
  s = s.replace(/\s*-\s*\d{10,}\s*$/, '');                      // upload timestamp suffix
  s = s.replace(/_+/g, ' ');                                    // filename underscores
  s = s.replace(/\s+/g, ' ');
  s = s.replace(/[\s.\-…]+$/, '');                              // trailing dots / dashes / ellipsis
  s = s.replace(/([\u0600-\u06FF])(\d{1,3}\.\d)/g, '$1 $2');     // missing space before a law number
  s = s.replace(/\s+/g, ' ').trim();
  if (!s || s === raw) return null;
  return s;
}

const nameFix = (name) => {
  if (typeof name !== 'string') return null;
  const m = name.match(/^الفصل\s*:?\s*S\s*(\d+)\s*$/i);
  if (!m) return null;
  return `الفصل ${Number(m[1])}`;
};

async function patch(path, fields, mask) {
  const body = { fields };
  const q = mask.map((m) => `updateMask.fieldPaths=${m}`).join('&');
  const res = await fsFetch(`${BASE}/${path}?${q}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  if (!res.ok) throw new Error(`PATCH ${path} -> HTTP ${res.status} ${await res.text().catch(() => '')}`);
}

const main = async () => {
  log(`mode: ${APPLY ? 'APPLY' : 'DRY-RUN'}`);

  // ---- A. videoChapters names
  const vc = await listCollection('videoChapters');
  log(`videoChapters: ${vc.length} documents`);
  let vcChanged = 0;
  for (const d of vc) {
    const next = nameFix(d.name);
    if (!next) continue;
    vcChanged++;
    log(`  ${d.id}: ${JSON.stringify(d.name)} -> ${JSON.stringify(next)}`);
    if (APPLY) await patch(`videoChapters/${d.id}`, { name: { stringValue: next } }, ['name']);
  }
  log(`videoChapters changed: ${vcChanged}`);

  // ---- B. pdf titles under subjects/*/pdfs
  const subjects = await listCollection('subjects');
  log(`subjects: ${subjects.length}`);
  let total = 0, changed = 0;
  const changes = [];
  for (const s of subjects) {
    let pdfs = [];
    try { pdfs = await listCollection(`subjects/${s.id}/pdfs`); } catch (e) { log(`  skip ${s.id}: ${e.message}`); continue; }
    for (const p of pdfs) {
      total++;
      const next = cleanTitle(p.title);
      if (!next) continue;
      changed++;
      changes.push({ subject: s.id, id: p.id, from: p.title, to: next });
    }
  }
  for (const c of changes) log(`  ${c.subject}/${c.id}: ${JSON.stringify(c.from)} -> ${JSON.stringify(c.to)}`);
  log(`pdfs scanned: ${total}, titles changed: ${changed}`);
  if (APPLY) {
    for (const c of changes) await patch(`subjects/${c.subject}/pdfs/${c.id}`, { title: { stringValue: c.to } }, ['title']);
    log(`applied ${changes.length} title updates`);
  }
};
main().catch((e) => { console.error('FAILED', e.message); process.exit(1); });
