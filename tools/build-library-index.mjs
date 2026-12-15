#!/usr/bin/env node
/**
 * build-library-index.mjs
 *
 * كيبني فهرس المكتبة (الفصول + المواد + ملفات PDF) من Firestore ويكتبو فـ
 * docs/library/index.json و docs/library/version.json، باش يخدم كملف ثابت
 * (GitHub Pages) والتطبيق يقراه من الهاتف بلا حتى قراية فـ Firestore.
 *
 * - القراية من Firestore كتستعمل المفتاح العمومي، حيت الفصول/المواد/الملفات
 *   مقروءة للجميع فقواعد الأمان (allow read: if true).
 * - كيتبنى غير إلا تبدلات النسخة (app_config/index_version اللي كتكتبو لوحة الأدمن)
 *   ولا إلا دازت 24 ساعة على آخر بناء (شبكة أمان).
 * - النسخة (v) هي بصمة المحتوى: كتتبدل غير إلا تبدل شي حاجة فالمكتبة،
 *   باش التطبيق ما يعاودش ينزل الفهرس كل نهار.
 *
 * الاستعمال: node tools/build-library-index.mjs [--force]
 */

import { readFileSync, writeFileSync, mkdirSync, existsSync } from 'node:fs';
import { createHash } from 'node:crypto';
import { dirname, join } from 'node:path';

const PROJECT = 'etudiants-droit-maroc';
const API_KEY = 'AIzaSyD5T8BnOHZTTJ_R1I_2MxHzaiS74N-C6Ck';
const ROOT = `https://firestore.googleapis.com/v1/projects/${PROJECT}/databases/(default)/documents`;
const OUT_DIR = process.env.INDEX_OUT_DIR || 'docs/library';
const INDEX_PATH = join(OUT_DIR, 'index.json');
const VERSION_PATH = join(OUT_DIR, 'version.json');
const REBUILD_AFTER_MS = 24 * 60 * 60 * 1000;
const FORCE = process.argv.includes('--force');

function log(...args) { console.log(...args); }

class QuotaError extends Error {}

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

async function getJson(url) {
  const res = await fetch(url);
  if (res.status === 429) throw new QuotaError('Firestore quota exceeded (429)');
  if (!res.ok) throw new Error(`HTTP ${res.status} ${res.statusText} for ${url}`);
  return res.json();
}

/** كيقرا كامل collection (بالصفحات) */
async function listCollection(path) {
  const out = [];
  let pageToken = '';
  for (let page = 0; page < 50; page++) {
    const url = `${ROOT}/${path}?key=${API_KEY}&pageSize=300${pageToken ? `&pageToken=${encodeURIComponent(pageToken)}` : ''}`;
    const body = await getJson(url);
    for (const doc of body.documents || []) out.push(decodeDoc(doc));
    pageToken = body.nextPageToken || '';
    if (!pageToken) break;
  }
  return out;
}

async function getDoc(path) {
  const res = await fetch(`${ROOT}/${path}?key=${API_KEY}`);
  if (res.status === 429) throw new QuotaError('Firestore quota exceeded (429)');
  if (res.status === 404) return null;
  if (!res.ok) throw new Error(`HTTP ${res.status} for ${path}`);
  return decodeDoc(await res.json());
}

function readPrevious() {
  if (!existsSync(VERSION_PATH) || !existsSync(INDEX_PATH)) return null;
  try {
    const version = JSON.parse(readFileSync(VERSION_PATH, 'utf8'));
    const index = JSON.parse(readFileSync(INDEX_PATH, 'utf8'));
    return { version, index };
  } catch (e) {
    return null;
  }
}

async function main() {
  const previous = readPrevious();
  let marker = 0;
  try {
    const doc = await getDoc('app_config/index_version');
    marker = Number(doc?.v || 0);
  } catch (e) {
    if (e instanceof QuotaError) throw e;
    log('warning: could not read app_config/index_version:', e.message);
  }

  const previousMarker = Number(previous?.version?.sourceV || 0);
  const previousBuiltAt = Number(previous?.version?.builtAt || 0);
  const stale = !previous || Date.now() - previousBuiltAt > REBUILD_AFTER_MS;

  if (!FORCE && !stale && marker === previousMarker) {
    log(`skip: no change (marker ${marker}, built ${new Date(previousBuiltAt).toISOString()})`);
    return;
  }
  log(`rebuild: marker=${marker} previousMarker=${previousMarker} stale=${stale} force=${FORCE}`);

  const chaptersRaw = await listCollection('chapters');
  const subjectsRaw = await listCollection('subjects');
  const chapters = chaptersRaw
    .filter((c) => c.active !== false)
    .map((c) => ({ id: c.id, section: c.section || '', name: c.name || '', order: Number(c.orderIndex || 0) }))
    .sort((a, b) => a.order - b.order || a.id.localeCompare(b.id));

  const activeSubjects = subjectsRaw.filter((s) => s.active !== false);
  const subjects = activeSubjects
    .map((s) => ({
      id: s.id,
      name: s.name || '',
      section: s.section || s.category || '',
      chapterId: s.chapterId || '',
      icon: s.iconUrl || '',
      order: Number(s.orderIndex || 0),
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

  const content = { chapters, subjects, pdfs };
  const payload = JSON.stringify(content);
  const v = parseInt(createHash('sha256').update(payload).digest('hex').slice(0, 12), 16);
  const builtAt = Date.now();
  const counts = { chapters: chapters.length, subjects: subjects.length, pdfs: pdfCount };

  mkdirSync(dirname(INDEX_PATH), { recursive: true });
  writeFileSync(INDEX_PATH, JSON.stringify({ v, builtAt, counts, ...content }));
  writeFileSync(VERSION_PATH, JSON.stringify({ v, sourceV: marker, builtAt, counts }));

  log(`built v=${v} chapters=${counts.chapters} subjects=${counts.subjects} pdfs=${counts.pdfs} bytes=${payload.length}`);
}

main().catch((e) => {
  if (e instanceof QuotaError) {
    log('skip: Firestore quota exceeded today, will retry on the next run');
    process.exit(0);
  }
  console.error('error:', e.message);
  process.exit(1);
});
