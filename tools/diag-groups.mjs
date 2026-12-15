// تشخيص مؤقت: كيطبع أسماء مجموعات المنتدى باش نشوف منين كيجي الكارط الخاوي
import { readFileSync } from 'node:fs';
import { createSign } from 'node:crypto';

const PROJECT = 'etudiants-droit-maroc';
const ROOT = `https://firestore.googleapis.com/v1/projects/${PROJECT}/databases/(default)/documents`;
const sa = JSON.parse(readFileSync(process.env.GOOGLE_APPLICATION_CREDENTIALS, 'utf8'));
const now = Math.floor(Date.now() / 1000);
const header = Buffer.from(JSON.stringify({ alg: 'RS256', typ: 'JWT' })).toString('base64url');
const claims = Buffer.from(JSON.stringify({
  iss: sa.client_email, scope: 'https://www.googleapis.com/auth/datastore',
  aud: 'https://oauth2.googleapis.com/token', exp: now + 3600, iat: now,
})).toString('base64url');
const signer = createSign('RSA-SHA256');
signer.update(`${header}.${claims}`);
const assertion = `${header}.${claims}.${signer.sign(sa.private_key).toString('base64url')}`;
const tokenRes = await fetch('https://oauth2.googleapis.com/token', {
  method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  body: new URLSearchParams({ grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer', assertion }),
});
const token = (await tokenRes.json()).access_token;

const res = await fetch(`${ROOT}/forum_groups?pageSize=100`, { headers: { Authorization: `Bearer ${token}` } });
const body = await res.json();
const docs = body.documents || [];
console.log(`forum_groups: ${docs.length}`);
for (const d of docs) {
  const f = d.fields || {};
  const name = f.name && 'stringValue' in f.name ? f.name.stringValue : undefined;
  const desc = f.description && 'stringValue' in f.description ? f.description.stringValue : undefined;
  console.log(JSON.stringify({
    id: d.name.split('/').pop(),
    name,
    nameLen: name === undefined ? -1 : [...name].length,
    nameCodes: name === undefined ? [] : [...name].map((c) => c.codePointAt(0).toString(16)),
    descLen: desc === undefined ? -1 : desc.length,
    hasCreatedAt: !!f.createdAt,
    members: (f.memberUids && f.memberUids.arrayValue && f.memberUids.arrayValue.values || []).length,
    icon: !!(f.iconUrl && f.iconUrl.stringValue),
    fields: Object.keys(f),
  }));
}
