import { randomUUID } from 'node:crypto';
import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { createVerifiedUser, type Tokens } from './support/auth-flow.js';
import { createTestApp, type TestContext, uniqueEmail } from './support/test-app.js';
import type { PushResult } from '../src/modules/sync/sync.service.js';

interface PullResult {
  changes: { table: string; row: Record<string, unknown> }[];
}

describe('phase 6b sync: tags, assessments and pauses', () => {
  let ctx: TestContext;
  let user: Tokens;
  beforeAll(async () => {
    ctx = await createTestApp();
    user = await createVerifiedUser(ctx, uniqueEmail('assess'));
  });
  afterAll(() => ctx.close());

  const auth = () => ({ authorization: `Bearer ${user.accessToken}` });
  const push = (table: string, row: object) =>
    ctx.app.inject({
      method: 'POST',
      url: '/v1/sync/push',
      headers: auth(),
      payload: { changes: [{ table, op: 'upsert', row }] },
    });
  const pull = async (table: string, id: string) => {
    const res = await ctx.app.inject({
      method: 'GET',
      url: '/v1/sync/pull?cursor=0',
      headers: auth(),
    });
    return res.json<PullResult>().changes.find((c) => c.table === table && c.row.id === id)?.row;
  };
  const updatedAt = '2026-11-30T08:00:00.000Z';

  it('round trips an assessment with JSON results in SI units', async () => {
    const a = {
      id: randomUUID(),
      assessedOn: '2026-11-30',
      results: '{"plank_s":95,"weight_kg":77.4}',
      note: '',
      updatedAt,
    };
    expect((await push('assessments', a)).json<PushResult>().accepted).toContain(a.id);
    expect(await pull('assessments', a.id)).toMatchObject(a);
  });

  it('rejects results that are not a JSON object', async () => {
    for (const results of ['[1,2]', 'not json', '"text"']) {
      const bad = { id: randomUUID(), assessedOn: '2026-11-30', results, note: '', updatedAt };
      expect((await push('assessments', bad)).statusCode).toBe(400);
    }
  });

  it('round trips a training pause', async () => {
    const p = {
      id: randomUUID(),
      startsOn: '2026-12-20',
      endsOn: '2026-12-27',
      reason: 'Viaje',
      updatedAt,
    };
    expect((await push('training_pauses', p)).json<PushResult>().accepted).toContain(p.id);
    expect(await pull('training_pauses', p.id)).toMatchObject(p);
  });

  it('round trips a dated goal and rejects a target that is not positive', async () => {
    const g = {
      id: randomUUID(),
      exerciseId: randomUUID(),
      target: 100,
      startValue: 82.5,
      startedOn: '2026-11-30',
      dueOn: '2027-02-22',
      updatedAt,
    };
    expect((await push('goals', g)).json<PushResult>().accepted).toContain(g.id);
    expect(await pull('goals', g.id)).toMatchObject(g);
    expect((await push('goals', { ...g, id: randomUUID(), target: 0 })).statusCode).toBe(400);
    const late = { ...g, id: randomUUID(), dueOn: g.startedOn };
    expect((await push('goals', late)).statusCode).toBe(400);
  });

  it('keeps session tags and defaults them for older clients', async () => {
    const base = {
      routineId: null,
      scheduledWorkoutId: null,
      title: 'Full body A',
      startedAt: '2026-11-30T18:00:00.000Z',
      endedAt: '2026-11-30T19:00:00.000Z',
      notes: '',
      sessionRpe: null,
      sleepQuality: null,
      energy: null,
      bodyweightKg: null,
      updatedAt,
    };
    const tagged = { ...base, id: randomUUID(), tags: 'gimnasio,mañana' };
    const old = { ...base, id: randomUUID() };
    expect((await push('workout_sessions', tagged)).statusCode).toBe(200);
    expect((await push('workout_sessions', old)).statusCode).toBe(200);
    expect(await pull('workout_sessions', tagged.id)).toMatchObject({ tags: 'gimnasio,mañana' });
    expect(await pull('workout_sessions', old.id)).toMatchObject({ tags: '' });
  });
});
