import { randomUUID } from 'node:crypto';
import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { createVerifiedUser, type Tokens } from './support/auth-flow.js';
import { createTestApp, type TestContext, uniqueEmail } from './support/test-app.js';
import type { PushResult } from '../src/modules/sync/sync.service.js';

interface PullResult {
  changes: { table: string; row: Record<string, unknown> }[];
}

describe('phase 7c and 7b sync: shoes and pool swims', () => {
  let ctx: TestContext;
  let user: Tokens;
  beforeAll(async () => {
    ctx = await createTestApp();
    user = await createVerifiedUser(ctx, uniqueEmail('cardio-extra'));
  });
  afterAll(() => ctx.close());

  const auth = (t: Tokens) => ({ authorization: `Bearer ${t.accessToken}` });
  const push = (table: string, row: object, t = user) =>
    ctx.app.inject({
      method: 'POST',
      url: '/v1/sync/push',
      headers: auth(t),
      payload: { changes: [{ table, op: 'upsert', row }] },
    });
  const pull = async (table: string, id: string, t = user) => {
    const res = await ctx.app.inject({
      method: 'GET',
      url: '/v1/sync/pull?cursor=0',
      headers: auth(t),
    });
    return res.json<PullResult>().changes.find((c) => c.table === table && c.row.id === id)?.row;
  };
  const updatedAt = '2026-12-01T08:00:00.000Z';
  const track = () => ({
    id: randomUUID(),
    sessionExerciseId: randomUUID(),
    source: 'gps',
    distanceM: 5012.4,
    durationS: 1680,
    movingDurationS: 1620,
    avgPaceSPerKm: 323.2,
    elevationGainM: 42.5,
    elevationLossM: 40,
    avgHr: null,
    maxHr: null,
    polyline: '_p~iF~ps|U_ulLnnqC_mqNvxq`@',
    pointsCount: 3,
    splits: '[{"m":1000,"s":318}]',
    bestEfforts: '[{"m":1000,"s":301},{"m":5000,"s":1610}]',
    profile: '[{"m":0,"s":0,"a":550},{"m":100,"s":31.5,"a":551.2}]',
    steps: 4800,
    swimLaps: '[]',
    poolLengthM: null,
    equipment: '',
    avgCadenceSpm: 172,
    weather: '[{"t":0,"c":17,"h":83,"w":0.6,"k":0},{"t":900,"c":18.2,"h":80,"w":1.1,"k":1}]',
    updatedAt,
  });

  it('round trips a shoe and a track that uses it', async () => {
    const shoe = {
      id: randomUUID(),
      name: 'Pegasus',
      startDistanceM: 120000,
      retired: false,
      updatedAt,
    };
    expect((await push('shoes', shoe)).json<PushResult>().accepted).toContain(shoe.id);
    expect(await pull('shoes', shoe.id)).toMatchObject(shoe);
    const t = { ...track(), shoeId: shoe.id };
    await push('cardio_tracks', t);
    expect(await pull('cardio_tracks', t.id)).toMatchObject({ shoeId: shoe.id });
  });

  it('round trips a pool swim with laps, pool length and equipment', async () => {
    const t = {
      ...track(),
      source: 'pool',
      polyline: '',
      pointsCount: 0,
      swimLaps: '[{"s":32.5,"k":"freestyle"},{"s":34.1,"k":"freestyle"}]',
      poolLengthM: 25,
      equipment: 'pull_buoy,fins',
      avgHr: 142,
      maxHr: 171,
      hrZones: '[60,300,900,420,30]',
    };
    expect((await push('cardio_tracks', t)).json<PushResult>().accepted).toContain(t.id);
    expect(await pull('cardio_tracks', t.id)).toMatchObject(t);
    expect((await push('cardio_tracks', { ...track(), equipment: 'Fins!' })).statusCode).toBe(400);
  });
});
