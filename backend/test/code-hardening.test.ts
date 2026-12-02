import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { newDevice, post, register } from './support/auth-flow.js';
import { createTestApp, type TestContext, uniqueEmail } from './support/test-app.js';

describe('verification codes resist takeover and parallel guessing', () => {
  let ctx: TestContext;
  beforeAll(async () => {
    ctx = await createTestApp();
  });
  afterAll(() => ctx.close());

  it('a second registration of a pending email voids the first code', async () => {
    const email = uniqueEmail('victim');
    await register(ctx, email);
    const victimCode = ctx.mailer.lastCode(email);
    await register(ctx, email, 'Attacker-Owns-2026!');
    const res = await post(ctx, '/v1/auth/verify-email', {
      email,
      code: victimCode,
      device: newDevice(),
    });
    expect(res.statusCode).toBe(400);
    const login = await post(ctx, '/v1/auth/login', {
      email,
      password: 'Attacker-Owns-2026!',
      device: newDevice(),
    });
    expect(login.statusCode).not.toBe(200);
  });

  it('parallel wrong guesses never exceed five attempts', async () => {
    const email = uniqueEmail('guess');
    await register(ctx, email);
    const real = ctx.mailer.lastCode(email);
    const wrong = real === '000000' ? '111111' : '000000';
    await Promise.all(
      Array.from({ length: 12 }, () =>
        post(ctx, '/v1/auth/verify-email', { email, code: wrong, device: newDevice() }),
      ),
    );
    const res = await post(ctx, '/v1/auth/verify-email', { email, code: real, device: newDevice() });
    expect(res.statusCode).toBe(400);
    expect(res.json<{ code: string }>().code).toBe('AUTH_CODE_EXPIRED');
  });
});
