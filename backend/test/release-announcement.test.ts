// A published version is mailed once, only to accounts that want news, and old ones never.
import { sql } from 'kysely';
import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { announce, features, type Release } from '../src/modules/jobs/release-announcement.js';
import { createVerifiedUser } from './support/auth-flow.js';
import { createTestApp, type TestContext, uniqueEmail } from './support/test-app.js';

describe('version notices', () => {
  let ctx: TestContext;
  const wanted = uniqueEmail('news');
  const silent = uniqueEmail('quiet');
  const version = `${String(Date.now() % 900)}.${String(Date.now() % 800)}.1`;
  const release: Release = {
    tag_name: `v${version}`,
    draft: false,
    prerelease: false,
    published_at: new Date().toISOString(),
    body: 'Notas\n- Modo **gimnasio**\n- Objetivos con fecha\ntexto suelto',
  };

  beforeAll(async () => {
    ctx = await createTestApp();
    await createVerifiedUser(ctx, wanted);
    await createVerifiedUser(ctx, silent);
    await sql`update users set mail_news = false where email = ${silent}`.execute(ctx.db);
  });
  afterAll(async () => {
    await sql`delete from email_outbox where template = 'update_available'`.execute(ctx.db);
    await sql`delete from release_announcements where version = ${version}`.execute(ctx.db);
    await ctx.close();
  });

  const queuedFor = async (email: string) => {
    const rows = await sql<{ n: number }>`select count(*)::int as n from email_outbox
      where template = 'update_available' and to_email = ${email}`.execute(ctx.db);
    return rows.rows[0]?.n;
  };

  it('takes the list lines of the release notes', () => {
    expect(features(release.body)).toEqual(['Modo gimnasio', 'Objetivos con fecha']);
  });

  it('mails each version once and respects who does not want news', async () => {
    expect((await announce(ctx.db, release, 'https://example.com/app')).queued).toBeGreaterThan(0);
    expect(await announce(ctx.db, release, 'https://example.com/app')).toEqual({
      queued: 0,
      skipped: 'already_announced',
    });
    expect(await queuedFor(wanted)).toBe(1);
    expect(await queuedFor(silent)).toBe(0);
  });

  it('never announces old releases or drafts', async () => {
    const old = { ...release, tag_name: 'v0.0.1', published_at: '2020-01-01T00:00:00Z' };
    const url = 'https://example.com/app';
    expect((await announce(ctx.db, old, url)).skipped).toBe('too_old');
    expect((await announce(ctx.db, { ...release, draft: true }, url)).skipped).toBe('draft');
  });
});
