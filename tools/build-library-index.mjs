#!/usr/bin/env node
/**
 * build-library-index.mjs
 *
 * كيبني فهرس المكتبة (الفصول + المواد + ملفات PDF) من Firestore ويكتبو فـ
 * docs/library/index.json و docs/library/version.json، باش يخدم كملف ثابت
 * (GitHub Pages) والتطبيق يقراه من الهاتف بلا حتى قراية فـ Firestore.
 *
 * لوحة الأدمن ما كتتبدلش: هاد السكريبت هو اللي كيشوف التبديلات:
 *  - كل تشغيل: كيقارن عدد الوثائق (chapters / subjects / pdfs) مع العدد اللي
 *    تسجل فآخر بناء. العد كيتدار بـ count aggregation: كيتحسب بحال قراية وحدة
 *    لكل 1000 وثيقة، يعني ~3 قرايات فالتشغيل.
 *  - إلا تبدل العدد (زيد ولا تحيد ملف/مادة) → كيبني الفهرس كامل.
 *  - كل 6 سوايع: بناء إجباري، باش التعديلات اللي ما كتبدلش العدد (عنوان،
 *    رابط، إخفاء) تتاخد حتى هي.
 *
 * الاستعمال: node tools/build-library-index.mjs [--force]
 */

import { readFileSync, writeFileSync, mkdirSync, existsSync } from 'node:fs';
import { createHash, createSign } from 'node:crypto';
import { dirname, join } from 'node:path';

const PROJECT = 'etudiants-droit-maroc';
const API_KEY = 'AIzaSyD5T8BnOHZTTJ_R1I_2MxHzaiS74N-C6Ck';
const ROOT = `https://firestore.googleapis.com/v1/projects/${PROJECT}/databases/(default)/documents`;
const OUT_DIR = process.env.INDEX_OUT_DIR || 'docs/library';
const INDEX_PATH = join(OUT_DIR, 'index.json');
const VERSION_PATH = join(OUT_DIR, 'version.json');

/** بناء إجباري كل 6 سوايع (شبكة أمان للتعديلات اللي ما كتبدلش العدد) */
const FULL_REBUILD_AFTER_MS = 6 * 60 * 60 * 1000;

const FORCE = process.argv.includes('--force');

const log = (...args) => console.log(...args);

class QuotaError extends Error {}

/**
 * المصادقة: إلا كان service account (فـ GitHub Actions) كنستعملوه، حيت هو اللي
 * كيقدر يقرا حتى المجموعات اللي ما عندهاش صلاحية قراءة عمومية (بحال parcours)
 * وكيدير count على collection group (ملفات PDF كاملين).
 * بلا service account كنرجعو للمفتاح العمومي (قراية عادية فقط).
 */
let cachedToken = null;
let tokenExpiresAt = 0;
let serviceAccountWarned = false;

function serviceAccount() {
  try {
    const path = process.env.GOOGLE_APPLICATION_CREDENTIALS;
    if (path && existsSync(path)) return JSON.parse(readFileSync(path, 'utf8'));
    const raw = process.env.FIREBASE_SERVICE_ACCOUNT_JSON;
    if (raw) return JSON.parse(raw);
  } catch (e) {
    if (!serviceAccountWarned) {
      serviceAccountWarned = true;
      log('warning: could not parse the service account:', e.message);
    }
  }
  return null;
}

async function accessToken() {
  const sa = serviceAccount();
  if (!sa || !sa.client_email || !sa.private_key) return null;
  const now = Math.floor(Date.now() / 1000);
  if (cachedToken && now < tokenExpiresAt - 60) return cachedToken;

  const header = Buffer.from(JSON.stringify({ alg: 'RS256', typ: 'JWT' })).toString('base64url');
  const claims = Buffer.from(JSON.stringify({
    iss: sa.client_email,
    scope: 'https://www.googleapis.com/auth/datastore',
    aud: 'https://oauth2.googleapis.com/token',
    exp: now + 3600,
    iat: now,
  })).toString('base64url');
  const signer = createSign('RSA-SHA256');
  signer.update(`${header}.${claims}`);
  const assertion = `${header}.${claims}.${signer.sign(sa.private_key).toString('base64url')}`;

  const res = await fetch('https://oauth2.googleapis.com/token', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({
      grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer',
      assertion,
    }),
  });
  if (!res.ok) {
    throw new Error(`service account auth failed: HTTP ${res.status} ${await res.text().catch(() => '')}`.trim());
  }
  const body = await res.json();
  cachedToken = body.access_token;
  tokenExpiresAt = now + Number(body.expires_in || 3600);
  return cachedToken;
}

/** fetch مع توكن إلا كان متوفر */
async function fsFetch(url, init = {}) {
  const token = await accessToken();
  const headers = { ...(init.headers || {}) };
  if (token) headers.Authorization = `Bearer ${token}`;
  return fetch(url, { ...init, headers });
}

function decodeValue(v) {
  if (!v || typeof v !== 'object') return undefined;
  if ('stringValue' in v) return v.stringValue;
  if ('booleanValue' in v) return v.booleanValue;
  if ('integerValue' in v) return Number(v.integerValue);
  if ('doubleValue' in v) return v.doubleValue;
  if ('timestampValue' in v) return Date.parse(v.timestampValue);
  if ('nullValue' in v) return null;
  if ('referenceValue' in v) return v.referenceValue;
  if ('arrayValue' in v) return (v.arrayValue.values || []).map(decodeValue);
  if ('mapValue' in v) {
    const out = {};
    for (const [k, val] of Object.entries(v.mapValue.fields || {})) out[k] = decodeValue(val);
    return out;
  }
  return undefined;
}

function decodeDoc(doc) {
  const data = {};
  for (const [k, val] of Object.entries(doc.fields || {})) data[k] = decodeValue(val);
  data.id = doc.name.split('/').pop();
  return data;
}

async function checkResponse(res, what) {
  if (res.status === 429) throw new QuotaError(`Firestore quota exceeded (429) on ${what}`);
  if (!res.ok) throw new Error(`HTTP ${res.status} ${res.statusText} on ${what}`);
}

/** كيقرا كامل collection (بالصفحات) */
async function listCollection(path) {
  const out = [];
  let pageToken = '';
  for (let page = 0; page < 50; page++) {
    const url = `${ROOT}/${path}?key=${API_KEY}&pageSize=300${pageToken ? `&pageToken=${encodeURIComponent(pageToken)}` : ''}`;
    const res = await fsFetch(url);
    await checkResponse(res, path);
    const body = await res.json();
    for (const doc of body.documents || []) out.push(decodeDoc(doc));
    pageToken = body.nextPageToken || '';
    if (!pageToken) break;
  }
  return out;
}

/** عدد الوثائق بـ count aggregation (رخيص: ~قراية وحدة لكل 1000 وثيقة) */
async function countDocuments(collectionId, allDescendants = false) {
  const body = {
    structuredAggregationQuery: {
      structuredQuery: { from: [{ collectionId, allDescendants }] },
      aggregations: [{ alias: 'n', count: {} }],
    },
  };
  const res = await fsFetch(`${ROOT}:runAggregationQuery?key=${API_KEY}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  await checkResponse(res, `count(${collectionId})`);
  const rows = await res.json();
  for (const row of Array.isArray(rows) ? rows : [rows]) {
    const field = row && row.result && row.result.aggregateFields && row.result.aggregateFields.n;
    if (field) return Number(field.integerValue ?? field.doubleValue ?? 0);
  }
  throw new Error(`no count in response for ${collectionId}`);
}

async function countAll() {
  const [chapters, subjects, parcours, pdfs] = await Promise.all([
    countDocuments('chapters'),
    countDocuments('subjects'),
    countDocuments('parcours'),
    countDocuments('pdfs', true),
  ]);
  return { chapters, subjects, parcours, pdfs };
}

function readPrevious() {
  if (!existsSync(VERSION_PATH) || !existsSync(INDEX_PATH)) return null;
  try {
    return {
      version: JSON.parse(readFileSync(VERSION_PATH, 'utf8')),
      index: JSON.parse(readFileSync(INDEX_PATH, 'utf8')),
    };
  } catch (e) {
    return null;
  }
}

async function build() {
  const chaptersRaw = await listCollection('chapters');
  const subjectsRaw = await listCollection('subjects');
  // الوحدات (parcours): ممكن المجموعة ما تكونش موجودة بعد - كترجع لائحة خاوية
  let parcoursRaw = [];
  try {
    parcoursRaw = await listCollection('parcours');
  } catch (e) {
    if (e instanceof QuotaError) throw e;
    log('warning: could not read the parcours collection:', e.message);
  }

  const chapters = chaptersRaw
    .filter((c) => c.active !== false)
    .map((c) => ({ id: c.id, section: c.section || '', name: c.name || '', order: Number(c.orderIndex || 0) }))
    .sort((a, b) => a.order - b.order || a.id.localeCompare(b.id));

  const parcours = parcoursRaw
    .map((p) => ({
      id: p.id,
      name: p.name || '',
      section: p.section || '',
      chapterId: p.chapterId || '',
      orderIndex: Number(p.orderIndex || 0),
      lang: p.lang || 'ar',
      active: p.active !== false,
    }))
    .sort((a, b) => a.orderIndex - b.orderIndex || a.id.localeCompare(b.id));

  const activeSubjects = subjectsRaw.filter((s) => s.active !== false);
  const subjects = activeSubjects
    .map((s) => ({
      id: s.id,
      name: s.name || '',
      section: s.section || s.category || '',
      chapterId: s.chapterId || '',
      icon: s.iconUrl || '',
      order: Number(s.orderIndex || 0),
      // الوحدات اللي كتنتامي ليها المادة: فارغة إلا ماكانتش (فهرس قديم)
      parcoursIds: Array.isArray(s.parcoursIds) ? s.parcoursIds.filter((x) => typeof x === 'string' && x) : [],
    }))
    .sort((a, b) => a.order - b.order || a.id.localeCompare(b.id));

  const pdfs = {};
  let pdfCount = 0;
  for (const subject of activeSubjects) {
    const list = await listCollection(`subjects/${subject.id}/pdfs`);
    const kept = list
      .filter((p) => p.hidden !== true)
      .map((p) => ({
        id: p.id,
        title: p.title || '',
        url: p.storageUrl || '',
        cover: p.coverImageUrl || '',
        desc: p.description || '',
        kb: Number(p.fileSizeKb || 0),
        new: p.isNew === true,
        at: Number(p.uploadedAt || 0),
        link: p.linkOnly === true,
      }));
    if (kept.length) {
      pdfs[subject.id] = kept;
      pdfCount += kept.length;
    }
  }

  let rawCounts = null;
  try {
    rawCounts = await countAll();
  } catch (e) {
    if (e instanceof QuotaError) throw e;
    log('warning: could not count documents after build:', e.message);
  }

  const content = { chapters, subjects, parcours, pdfs };
  const payload = JSON.stringify(content);
  const v = parseInt(createHash('sha256').update(payload).digest('hex').slice(0, 12), 16);
  const builtAt = Date.now();
  const counts = { chapters: chapters.length, subjects: subjects.length, parcours: parcours.length, pdfs: pdfCount };

  mkdirSync(dirname(INDEX_PATH), { recursive: true });
  writeFileSync(INDEX_PATH, JSON.stringify({ v, builtAt, counts, ...content }));
  writeFileSync(VERSION_PATH, JSON.stringify({ v, builtAt, counts, rawCounts }));

  log(`built v=${v} chapters=${counts.chapters} subjects=${counts.subjects} parcours=${counts.parcours} pdfs=${counts.pdfs} bytes=${payload.length}`);
}

async function main() {
  const previous = readPrevious();
  let reason = '';

  if (FORCE) {
    reason = 'force';
  } else if (!previous) {
    reason = 'no index yet';
  } else if (Date.now() - Number(previous.version.builtAt || 0) > FULL_REBUILD_AFTER_MS) {
    reason = 'scheduled full rebuild';
  } else {
    let current;
    try {
      current = await countAll();
    } catch (e) {
      if (e instanceof QuotaError) throw e;
      log(`skip: could not check for changes (${e.message}); the scheduled rebuild will catch up`);
      return;
    }
    const before = previous.version.rawCounts || {};
    if (
      current.chapters !== (before.chapters || 0) ||
      current.subjects !== (before.subjects || 0) ||
      current.parcours !== (before.parcours || 0) ||
      current.pdfs !== (before.pdfs || 0)
    ) {
      reason = `counts changed ${JSON.stringify(before)} -> ${JSON.stringify(current)}`;
    } else {
      log('skip: no change');
      return;
    }
  }

  log(`rebuild: ${reason}`);
  await build();
}

main().catch((e) => {
  if (e instanceof QuotaError) {
    log('skip: Firestore quota exceeded today, will retry on the next run');
    process.exit(0);
  }
  console.error('error:', e.message);
  process.exit(1);
});
