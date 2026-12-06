// Creates verified load-test users against a LOCAL backend (Phase 10). Codes are read from
// Mailpit, so no mail leaves the machine. Never point this at production.
// Usage: node tools/load/create-users.mjs <count> <out.json> [baseUrl] [mailpitUrl]
import { randomUUID } from 'node:crypto';
import { writeFileSync } from 'node:fs';

const [count = '30', out = 'tokens.json', base = 'http://127.0.0.1:3000', mailpit = 'http://127.0.0.1:8025'] =
  process.argv.slice(2);
if (!/^http:\/\/(127\.0\.0\.1|localhost)/.test(base)) throw new Error('local backends only');
const PASSWORD = `Carga-${randomUUID()}`;
const post = (path, body, ip) =>
  fetch(`${base}${path}`, {
    method: 'POST',
    headers: { 'content-type': 'application/json', 'x-forwarded-for': ip },
    body: JSON.stringify(body),
  });

async function codeFor(email) {
  for (let attempt = 0; attempt < 20; attempt += 1) {
    const r = await fetch(`${mailpit}/api/v1/search?query=${encodeURIComponent(`to:${email}`)}`);
    const hit = (await r.json()).messages?.[0];
    const code = hit?.Snippet?.match(/\b\d{6}\b/)?.[0];
    if (code) return code;
    await new Promise((done) => setTimeout(done, 250));
  }
  throw new Error(`no code for ${email}`);
}

const emails = [];
for (let i = 0; i < Number(count); i += 1) {
  const email = `carga.${Date.now()}.${i}@gmail.com`;
  const ip = `10.9.${Math.floor(i / 250)}.${(i % 250) + 1}`;
  const reg = await post('/v1/auth/register', {
    email, password: PASSWORD, locale: 'es', ageConfirmed: true, termsVersion: '2026-11', privacyVersion: '2026-12',
  }, ip);
  if (reg.status !== 202) throw new Error(`register ${reg.status} ${await reg.text()}`);
  const device = { installationId: randomUUID(), name: 'k6', appVersion: 'load' };
  const ver = await post('/v1/auth/verify-email', { email, code: await codeFor(email), device }, ip);
  if (ver.status !== 200) throw new Error(`verify ${ver.status} ${await ver.text()}`);
  emails.push(email);
}
// Emails and the shared password; load.js signs every user in at start (tokens expire fast).
writeFileSync(out, JSON.stringify({ password: PASSWORD, emails }));
console.log(`${emails.length} users ready`);
