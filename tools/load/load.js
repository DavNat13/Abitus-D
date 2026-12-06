// k6 load test (Phase 10): 500 people at once using the app for real: profile, pull, push.
// Run against a LOCAL backend only: k6 run -e BASE=http://127.0.0.1:3000 -e USERS=<file> load.js
// Each virtual user sends its own X-Forwarded-For, like real phones on different networks.
import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE = __ENV.BASE || 'http://127.0.0.1:3000';
const USERS = JSON.parse(open(__ENV.USERS || 'users.json'));

export const options = {
  setupTimeout: '15m',
  scenarios: {
    people: {
      executor: 'ramping-vus',
      stages: [
        { duration: '1m', target: 500 },
        { duration: '2m', target: 500 },
        { duration: '30s', target: 0 },
      ],
    },
  },
  thresholds: { http_req_failed: ['rate<0.01'], http_req_duration: ['p(95)<800'] },
};

const ip = (n, last) => `10.${(n >> 8) & 255}.${n & 255}.${last}`;

/** Signs every user in once, like the app at start; each VU then uses its own account. */
export function setup() {
  return USERS.emails.map((email, i) => {
    const device = { installationId: uuid(), name: 'k6', appVersion: 'load' };
    const body = JSON.stringify({ email, password: USERS.password, device });
    const headers = { 'content-type': 'application/json', 'x-forwarded-for': ip(i + 1, 3) };
    return http.post(`${BASE}/v1/auth/login`, body, { headers }).json('accessToken');
  });
}

function uuid() {
  return 'xxxxxxxx-xxxx-4xxx-8xxx-xxxxxxxxxxxx'.replace(/x/g, () => ((Math.random() * 16) | 0).toString(16));
}

export default function (tokens) {
  const headers = {
    authorization: `Bearer ${tokens[(__VU - 1) % tokens.length]}`,
    'content-type': 'application/json',
    'x-forwarded-for': ip(__VU, 7),
  };
  check(http.get(`${BASE}/v1/me`, { headers }), { me: (r) => r.status === 200 });
  check(http.get(`${BASE}/v1/sync/pull?cursor=0&limit=100`, { headers }), { pull: (r) => r.status === 200 });
  const row = { id: uuid(), name: 'Carga', notes: '', folder: '', colorKey: '', archived: false, updatedAt: new Date().toISOString() };
  const push = http.post(`${BASE}/v1/sync/push`, JSON.stringify({ changes: [{ table: 'routines', op: 'upsert', row }] }), { headers });
  check(push, { push: (r) => r.status === 200 });
  sleep(1 + Math.random() * 2);
}
