import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { isAllowedEmail } from '../src/modules/auth/email-domain.js';
import { register } from './support/auth-flow.js';
import { createTestApp, type TestContext } from './support/test-app.js';

describe('only Google mail addresses can register', () => {
  let ctx: TestContext;
  beforeAll(async () => {
    ctx = await createTestApp();
  });
  afterAll(() => ctx.close());

  it('accepts gmail and googlemail and rejects look-alikes', () => {
    expect(isAllowedEmail('ana@gmail.com')).toBe(true);
    expect(isAllowedEmail('ana@googlemail.com')).toBe(true);
    expect(isAllowedEmail('ana@gmail.com.evil.io')).toBe(false);
    expect(isAllowedEmail('ana@notgmail.com')).toBe(false);
    expect(isAllowedEmail('gmail.com')).toBe(false);
  });

  it('rejects registration with another domain and sends no mail', async () => {
    const before = ctx.mailer.sent.length;
    const res = await register(ctx, 'ana@outlook.com');
    expect(res.statusCode).toBe(400);
    expect(res.json<{ code: string }>().code).toBe('AUTH_EMAIL_DOMAIN');
    expect(ctx.mailer.sent.length).toBe(before);
  });
});
