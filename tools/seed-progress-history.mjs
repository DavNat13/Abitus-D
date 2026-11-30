// Seeds about two years of finished sessions for the local test account, so the app pulls them
// on sync and Progress can be measured with real volume (18b item 9). Deterministic: the same
// history every run, removed first. Dev database only; never point it at a shared database.
// Usage: node --env-file=.env tools/seed-progress-history.mjs [--clear]
import { createRequire } from 'node:module';
import { randomUUID } from 'node:crypto';

const require = createRequire(new URL('../database/package.json', import.meta.url));
const pg = require('pg');

const MARK = 'seed-progress-history';
const DAYS = 730;
const SESSIONS = 300;
const DAY_MS = 86_400_000;
const SETS = 3;
// Real exercises of the catalog: start and end of a steady, plausible progression.
const PLAN = {
  barbell_back_squat: { kind: 'load', from: 60, to: 120, reps: 5 },
  barbell_bench_press: { kind: 'load', from: 40, to: 85, reps: 5 },
  conventional_deadlift: { kind: 'load', from: 80, to: 150, reps: 5 },
  pull_up: { kind: 'reps', from: 4, to: 12 },
  plank: { kind: 'time', from: 30, to: 120 },
};
const DAY_A = ['barbell_back_squat', 'barbell_bench_press', 'pull_up'];
const DAY_B = ['conventional_deadlift', 'barbell_bench_press', 'plank'];

const email = process.env.DEV_TEST_ACCOUNT_EMAIL;
if (!process.env.DATABASE_URL || !email) throw new Error('DATABASE_URL and DEV_TEST_ACCOUNT_EMAIL are required');
const client = new pg.Client({ connectionString: process.env.DATABASE_URL });
await client.connect();
try {
  await client.query('begin');
  const user = (await client.query('select id from users where email = $1', [email])).rows[0];
  if (!user) throw new Error('Test account not found');
  // Soft delete of earlier seeded rows, so clients receive tombstones on the next pull.
  const old = (await client.query('select id from workout_sessions where user_id = $1 and notes = $2 and deleted_at is null', [user.id, MARK])).rows.map((r) => r.id);
  if (old.length > 0) {
    await client.query('update workout_sessions set deleted_at = now(), updated_at = now() where id = any($1)', [old]);
    await client.query('update session_exercises set deleted_at = now(), updated_at = now() where session_id = any($1)', [old]);
    await client.query(`update sets set deleted_at = now(), updated_at = now()
      where session_exercise_id in (select id from session_exercises where session_id = any($1))`, [old]);
  }
  if (!process.argv.includes('--clear')) await seed(user.id);
  await client.query('commit');
  console.log(`seed-progress-history: removed ${old.length} sessions${process.argv.includes('--clear') ? '' : `, added ${SESSIONS}`}`);
} catch (error) {
  await client.query('rollback');
  throw error;
} finally {
  await client.end();
}

async function seed(userId) {
  const slugs = Object.keys(PLAN);
  const ids = Object.fromEntries((await client.query('select slug, id from exercises where slug = any($1)', [slugs])).rows.map((r) => [r.slug, r.id]));
  for (const slug of slugs) if (!ids[slug]) throw new Error(`Exercise missing: ${slug}`);
  const start = Date.now() - DAYS * DAY_MS;
  for (let i = 0; i < SESSIONS; i += 1) {
    const t = i / (SESSIONS - 1);
    const startedAt = new Date(start + Math.round(t * (DAYS - 1)) * DAY_MS + 18 * 3_600_000);
    const endedAt = new Date(startedAt.getTime() + 55 * 60_000);
    const sessionId = randomUUID();
    await client.query(`insert into workout_sessions (id, user_id, title, started_at, ended_at, notes, session_rpe, updated_at)
      values ($1, $2, $3, $4, $5, $6, $7, now())`, [sessionId, userId, i % 2 === 0 ? 'Full body A' : 'Full body B', startedAt, endedAt, MARK, 7 + (i % 3) / 2]);
    const day = i % 2 === 0 ? DAY_A : DAY_B;
    for (const [position, slug] of day.entries()) {
      const exerciseId = ids[slug];
      const sessionExerciseId = randomUUID();
      await client.query(`insert into session_exercises (id, user_id, session_id, exercise_id, position, updated_at)
        values ($1, $2, $3, $4, $5, now())`, [sessionExerciseId, userId, sessionId, exerciseId, position]);
      for (let s = 0; s < SETS; s += 1) {
        const { reps, load, seconds } = values(PLAN[slug], t, i, s);
        const at = new Date(startedAt.getTime() + (position * SETS + s + 1) * 4 * 60_000);
        await client.query(`insert into sets (id, user_id, session_exercise_id, exercise_id, performed_at, set_index, reps, load_kg, duration_s, completed_at, updated_at)
          values ($1, $2, $3, $4, $5, $6, $7, $8, $9, $5, now())`, [randomUUID(), userId, sessionExerciseId, exerciseId, at, s, reps, load, seconds]);
      }
    }
  }
}

/** Steady progression with a small, repeatable wobble; loads rounded to 2.5 kg plates. */
function values(plan, t, session, set) {
  const wobble = [0, -1, 1, 0, -2][(session + set) % 5];
  const raw = plan.from + (plan.to - plan.from) * t;
  if (plan.kind === 'load') return { reps: plan.reps, load: Math.max(20, Math.round((raw + wobble * 2.5) / 2.5) * 2.5), seconds: null };
  if (plan.kind === 'reps') return { reps: Math.max(1, Math.round(raw) + Math.sign(wobble)), load: null, seconds: null };
  return { reps: null, load: null, seconds: Math.max(10, Math.round(raw / 5) * 5 + wobble * 5) };
}
