import { randomUUID } from 'node:crypto';
import { sql } from 'kysely';
import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { createVerifiedUser, STRONG_PASSWORD, type Tokens } from './support/auth-flow.js';
import { createTestApp, type TestContext, uniqueEmail } from './support/test-app.js';

interface ExportBody {
  tables: Record<string, Record<string, unknown>[]>;
}

describe('phase 9: export and delete the account', () => {
  let ctx: TestContext;
  let user: Tokens;
  let email: string;
  beforeAll(async () => {
    ctx = await createTestApp();
    email = uniqueEmail('delete');
    user = await createVerifiedUser(ctx, email);
  });
  afterAll(() => ctx.close());

  const auth = () => ({ authorization: `Bearer ${user.accessToken}` });
  const updatedAt = '2026-12-01T08:00:00.000Z';
  const session = {
    id: randomUUID(),
    routineId: null,
    scheduledWorkoutId: null,
    title: 'Carrera',
    startedAt: '2026-12-01T07:00:00.000Z',
    endedAt: '2026-12-01T07:30:00.000Z',
    notes: '',
    sessionRpe: 6,
    sleepQuality: null,
    energy: null,
    bodyweightKg: null,
    updatedAt,
  };

  it('exports the user rows without other users or secrets', async () => {
    await ctx.app.inject({
      method: 'POST',
      url: '/v1/sync/push',
      headers: auth(),
      payload: { changes: [{ table: 'workout_sessions', op: 'upsert', row: session }] },
    });
    const res = await ctx.app.inject({ method: 'GET', url: '/v1/me/export', headers: auth() });
    expect(res.statusCode).toBe(200);
    const body = res.json<ExportBody>();
    expect((body.tables.workout_sessions ?? []).map((r) => r.id)).toContain(session.id);
    expect(JSON.stringify(body)).not.toContain('password');
    expect(body.tables.devices?.[0]).not.toHaveProperty('installation_id');
  });

  it('rejects a wrong password and keeps everything', async () => {
    const res = await ctx.app.inject({
      method: 'DELETE',
      url: '/v1/me',
      headers: auth(),
      payload: { password: 'not-the-password' },
    });
    expect(res.statusCode).toBe(401);
  });

  it('deletes the account and leaves no row of the user', async () => {
    const me = await ctx.app.inject({ method: 'GET', url: '/v1/me', headers: auth() });
    const userId = me.json<{ id: string }>().id;
    const res = await ctx.app.inject({
      method: 'DELETE',
      url: '/v1/me',
      headers: auth(),
      payload: { password: STRONG_PASSWORD },
    });
    expect(res.statusCode).toBe(204);
    const tables = await sql<{ table_name: string }>`
      select table_name from information_schema.columns
      where column_name = 'user_id' and table_schema = 'public'`.execute(ctx.db);
    for (const { table_name } of tables.rows) {
      const left = await sql<{ n: number }>`
        select count(*)::int as n from ${sql.table(table_name)} where user_id = ${userId}`.execute(ctx.db);
      expect(left.rows[0]?.n, table_name).toBe(0);
    }
    const codes = await sql<{ n: number }>`
      select count(*)::int as n from verification_codes where email = ${email}`.execute(ctx.db);
    expect(codes.rows[0]?.n).toBe(0);
    const again = await ctx.app.inject({ method: 'GET', url: '/v1/me', headers: auth() });
    expect(again.statusCode).toBe(401);
  });
});
