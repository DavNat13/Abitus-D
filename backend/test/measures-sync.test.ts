import { randomUUID } from 'node:crypto';
import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { createVerifiedUser, type Tokens } from './support/auth-flow.js';
import { createTestApp, type TestContext, uniqueEmail } from './support/test-app.js';

const T = '2026-12-13T10:00:00Z';

const planned = () => ({
  id: randomUUID(),
  routineId: randomUUID(),
  exerciseId: randomUUID(),
  position: 0,
  groupId: '',
  targetSets: 3,
  targetRepsMin: null,
  targetRepsMax: null,
  targetLoadKg: null,
  targetRpe: null,
  targetRir: null,
  targetDurationS: 30,
  targetDistanceM: null,
  restSeconds: 60,
  notes: '',
  updatedAt: T,
});

describe('sync of measures (migration 027)', () => {
  let ctx: TestContext;
  let user: Tokens;
  beforeAll(async () => {
    ctx = await createTestApp();
    user = await createVerifiedUser(ctx, uniqueEmail('m'));
  });
  afterAll(() => ctx.close());

  const roundTrip = async (row: Record<string, unknown>) => {
    const headers = { authorization: `Bearer ${user.accessToken}` };
    const pushed = await ctx.app.inject({
      method: 'POST',
      url: '/v1/sync/push',
      headers,
      payload: { changes: [{ table: 'routine_exercises', op: 'upsert', row }] },
    });
    expect(pushed.statusCode).toBe(200);
    const pulled = await ctx.app.inject({ method: 'GET', url: '/v1/sync/pull?cursor=0', headers });
    const { changes } = pulled.json<{ changes: { row: Record<string, unknown> }[] }>();
    return changes.find((c) => c.row['id'] === row['id'])?.row;
  };

  it('gives an older client the defaults', async () => {
    expect(await roundTrip(planned())).toMatchObject({
      measures: '',
      loadType: '',
      loadCount: null,
      perSide: false,
      setPlan: '',
    });
  });

  it('keeps the chosen measures, load and set plan', async () => {
    const chosen = {
      measures: 'duration,distance,load',
      loadType: 'kettlebell',
      loadCount: 2,
      perSide: true,
      setPlan: '[{"durationS":30,"loadKg":24}]',
    };
    expect(await roundTrip({ ...planned(), ...chosen })).toMatchObject(chosen);
  });
});
