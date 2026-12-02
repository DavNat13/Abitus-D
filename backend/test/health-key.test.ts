import { randomUUID } from 'node:crypto';
import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { createVerifiedUser, STRONG_PASSWORD, type Tokens } from './support/auth-flow.js';
import { createTestApp, type TestContext, uniqueEmail } from './support/test-app.js';

describe('phase 9: end-to-end encrypted health data', () => {
  let ctx: TestContext;
  let user: Tokens;
  let other: Tokens;
  beforeAll(async () => {
    ctx = await createTestApp();
    user = await createVerifiedUser(ctx, uniqueEmail('hk'));
    other = await createVerifiedUser(ctx, uniqueEmail('hk2'));
  });
  afterAll(() => ctx.close());

  const headers = (t: Tokens) => ({ authorization: `Bearer ${t.accessToken}` });
  const key = { salt: 'c2FsdHNhbHRzYWx0c2FsdA==', wrapped: 'A'.repeat(80) };

  it('stores the wrapped key only with the right password and never mixes users', async () => {
    const empty = await ctx.app.inject({ method: 'GET', url: '/v1/me/health-key', headers: headers(user) });
    expect(empty.json()).toEqual({ salt: null, wrapped: null });
    const wrong = await ctx.app.inject({
      method: 'PUT',
      url: '/v1/me/health-key',
      headers: headers(user),
      payload: { ...key, password: 'Wrong-Password-1!' },
    });
    expect(wrong.statusCode).toBe(401);
    const ok = await ctx.app.inject({
      method: 'PUT',
      url: '/v1/me/health-key',
      headers: headers(user),
      payload: { ...key, password: STRONG_PASSWORD },
    });
    expect(ok.statusCode).toBe(204);
    const mine = await ctx.app.inject({ method: 'GET', url: '/v1/me/health-key', headers: headers(user) });
    expect(mine.json()).toEqual(key);
    const theirs = await ctx.app.inject({ method: 'GET', url: '/v1/me/health-key', headers: headers(other) });
    expect(theirs.json()).toEqual({ salt: null, wrapped: null });
  });

  it('syncs a sealed measurement and rejects text that is not base64', async () => {
    const row = {
      id: randomUUID(),
      measuredOn: '2026-12-02',
      weightKg: null,
      waistM: null,
      chestM: null,
      hipM: null,
      armM: null,
      thighM: null,
      note: '',
      sealed: 'q83vEjRWeJA=',
      updatedAt: '2026-12-02T08:00:00.000Z',
    };
    const push = (sealed: string) =>
      ctx.app.inject({
        method: 'POST',
        url: '/v1/sync/push',
        headers: headers(user),
        payload: { changes: [{ table: 'body_measurements', op: 'upsert', row: { ...row, sealed } }] },
      });
    expect((await push(row.sealed)).statusCode).toBe(200);
    expect((await push("x' or 1=1")).statusCode).toBe(400);
    const pull = await ctx.app.inject({ method: 'GET', url: '/v1/sync/pull', headers: headers(user) });
    expect(pull.body).toContain(row.sealed);
  });
});
