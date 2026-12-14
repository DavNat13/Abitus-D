import { randomUUID } from 'node:crypto';
import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { createVerifiedUser, type Tokens } from './support/auth-flow.js';
import { createTestApp, type TestContext, uniqueEmail } from './support/test-app.js';

describe('sync of running plan days', () => {
  let ctx: TestContext;
  let user: Tokens;
  beforeAll(async () => {
    ctx = await createTestApp();
    user = await createVerifiedUser(ctx, uniqueEmail('plan'));
  });
  afterAll(() => ctx.close());

  const headers = () => ({ authorization: `Bearer ${user.accessToken}` });
  const push = (row: object) =>
    ctx.app.inject({
      method: 'POST',
      url: '/v1/sync/push',
      headers: headers(),
      payload: { changes: [{ table: 'scheduled_workouts', op: 'upsert', row }] },
    });
  const stored = async (id: string) =>
    (await ctx.app.inject({ method: 'GET', url: '/v1/sync/pull?cursor=0', headers: headers() }))
      .json<{ changes: { row: Record<string, unknown> }[] }>()
      .changes.find((c) => c.row.id === id)?.row;
  const day = (id: string, updatedAt: string, extra: object) => ({
    id,
    date: '2026-12-20',
    routineId: null,
    programDayId: null,
    status: 'planned',
    sessionId: null,
    rescheduledFrom: null,
    updatedAt,
    ...extra,
  });

  it('keeps the plan key when a 1.0 client, which omits it, updates the day', async () => {
    const id = randomUUID();
    await push(day(id, '2026-11-22T10:00:00Z', { cardioKey: 'p1.5.f.0.3.n.0.0' }));
    await push(day(id, '2026-11-22T11:00:00Z', {}));
    expect(await stored(id)).toMatchObject({ cardioKey: 'p1.5.f.0.3.n.0.0' });
  });

  it('keeps the plan key when an upgraded phone that never received it sends null', async () => {
    const id = randomUUID();
    await push(day(id, '2026-11-22T10:00:00Z', { cardioKey: 'p1.5.f.0.3.n.0.0' }));
    await push(day(id, '2026-11-22T11:00:00Z', { cardioKey: null }));
    expect(await stored(id)).toMatchObject({ cardioKey: 'p1.5.f.0.3.n.0.0' });
  });

  it('rejects a key that is not a plan session', async () => {
    const id = randomUUID();
    await push(day(id, '2026-11-22T10:00:00Z', { cardioKey: "x'; drop table" }));
    expect(await stored(id)).toBeUndefined();
  });
});
