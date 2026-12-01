import { randomUUID } from 'node:crypto';
import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { createVerifiedUser, type Tokens } from './support/auth-flow.js';
import { createTestApp, type TestContext, uniqueEmail } from './support/test-app.js';
import type { PushResult } from '../src/modules/sync/sync.service.js';

interface PullResult {
  changes: { table: string; row: Record<string, unknown> }[];
}

describe('phase 7 sync: cardio tracks and session conditions', () => {
  let ctx: TestContext;
  let user: Tokens;
  let other: Tokens;
  beforeAll(async () => {
    ctx = await createTestApp();
    user = await createVerifiedUser(ctx, uniqueEmail('cardio'));
    other = await createVerifiedUser(ctx, uniqueEmail('cardio2'));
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
    avgCadenceSpm: 172,
    weather: '[{"t":0,"c":17,"h":83,"w":0.6,"k":0},{"t":900,"c":18.2,"h":80,"w":1.1,"k":1}]',
    updatedAt,
  });

  it('round trips a track with numbers, polyline and JSON arrays', async () => {
    const t = track();
    expect((await push('cardio_tracks', t)).json<PushResult>().accepted).toContain(t.id);
    expect(await pull('cardio_tracks', t.id)).toMatchObject(t);
  });

  it('rejects bad polylines, JSON that is not an array and moving time over total', async () => {
    const bad = [
      { ...track(), polyline: 'abc def' },
      { ...track(), splits: '{"m":1}' },
      { ...track(), bestEfforts: 'nope' },
      { ...track(), source: 'satellite' },
      { ...track(), movingDurationS: 2000 },
      { ...track(), profile: '{}' },
      { ...track(), weather: 'x' },
    ];
    for (const row of bad) expect((await push('cardio_tracks', row)).statusCode).toBe(400);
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

  it('never exposes a track to another user', async () => {
    const t = track();
    await push('cardio_tracks', t);
    expect(await pull('cardio_tracks', t.id, other)).toBeUndefined();
  });

  it('keeps session conditions and result, defaulting them for older clients', async () => {
    const base = {
      routineId: null,
      scheduledWorkoutId: null,
      title: 'Partido',
      startedAt: '2026-12-01T18:00:00.000Z',
      endedAt: '2026-12-01T19:30:00.000Z',
      notes: '',
      sessionRpe: 7,
      sleepQuality: null,
      energy: null,
      bodyweightKg: null,
      updatedAt,
    };
    const full = {
      ...base,
      id: randomUUID(),
      temperatureC: 24.5,
      humidityPct: 60,
      altitudeM: 520,
      result: '3-1',
      windMps: 3.5,
      weatherCode: 2,
    };
    const old = { ...base, id: randomUUID() };
    expect((await push('workout_sessions', full)).statusCode).toBe(200);
    expect((await push('workout_sessions', old)).statusCode).toBe(200);
    expect(await pull('workout_sessions', full.id)).toMatchObject({
      temperatureC: 24.5,
      humidityPct: 60,
      altitudeM: 520,
      result: '3-1',
      windMps: 3.5,
      weatherCode: 2,
    });
    expect(await pull('workout_sessions', old.id)).toMatchObject({
      temperatureC: null,
      result: '',
    });
  });
});
