// Phase 9 (02q): export every row of the signed-in user and delete the account for good.
// Table names come from the fixed sync list, never from user input.
import type { FastifyInstance } from 'fastify';
import type { ZodTypeProvider } from 'fastify-type-provider-zod';
import { sql } from 'kysely';
import { z } from 'zod';
import type { AppDeps } from '../../app/app-deps.js';
import { verifyPassword } from '../../shared/crypto/password-hasher.js';
import { AppError } from '../../shared/errors.js';
import { authenticate, requireAuth } from '../auth/authenticate.js';
import { AUTH_LIMITS } from '../auth/auth-limits.js';
import { UserRepository } from '../auth/user.repository.js';
import { PLANNING_TABLES } from '../sync/planning-tables.js';

/** User-owned tables outside the sync list that belong in an export. */
const EXTRA_TABLES = ['user_preferences', 'consents', 'devices'] as const;
const EXERCISE_CHILDREN = ['exercise_translations', 'exercise_muscles', 'exercise_equipment'];
const DEVICE_SAFE = ['id', 'name', 'platform', 'app_version', 'first_seen_at', 'last_seen_at'];

const omit = (row: Record<string, unknown>, key: string) =>
  Object.fromEntries(Object.entries(row).filter(([k]) => k !== key));

const deleteBody = z.strictObject({ password: z.string().min(1).max(256) });

export function registerDataRoutes(server: FastifyInstance, deps: AppDeps): void {
  const app = server.withTypeProvider<ZodTypeProvider>();
  const users = new UserRepository(deps.db);
  const preHandler = authenticate(deps);

  app.get('/v1/me/export', { preHandler }, async (req, reply) => {
    const userId = requireAuth(req).userId;
    const tables: Record<string, unknown[]> = {};
    for (const table of [...PLANNING_TABLES, ...EXTRA_TABLES]) {
      const result = await sql<Record<string, unknown>>`
        select * from ${sql.table(table)} where user_id = ${userId}`.execute(deps.db);
      tables[table] =
        table === 'devices'
          ? result.rows.map((r) => Object.fromEntries(DEVICE_SAFE.map((k) => [k, r[k]])))
          : result.rows.map((r) => omit(r, 'user_id'));
    }
    const own = await sql<Record<string, unknown>>`
      select * from exercises where owner_user_id = ${userId}`.execute(deps.db);
    tables.exercises = own.rows.map((r) => omit(r, 'owner_user_id'));
    for (const child of EXERCISE_CHILDREN) {
      const rows = await sql<Record<string, unknown>>`
        select c.* from ${sql.table(child)} c join exercises e on e.id = c.exercise_id
        where e.owner_user_id = ${userId}`.execute(deps.db);
      tables[child] = rows.rows;
    }
    const user = await users.findById(userId);
    void reply.header('content-disposition', 'attachment; filename="abitus-d-export.json"');
    return { exportedAt: new Date().toISOString(), account: { email: user?.email }, tables };
  });

  app.delete('/v1/me', { preHandler, schema: { body: deleteBody } }, async (req, reply) => {
    const userId = requireAuth(req).userId;
    await deps.limiter.consume(AUTH_LIMITS.changePasswordPerUser, userId);
    const user = await users.findById(userId);
    if (user === undefined || !(await verifyPassword(user.passwordHash, req.body.password))) {
      throw new AppError('AUTH_INVALID_CREDENTIALS');
    }
    // Every user table references users with on delete cascade; codes are kept by email.
    await deps.db.transaction().execute(async (trx) => {
      await trx.deleteFrom('verification_codes').where('email', '=', user.email).execute();
      await trx.deleteFrom('users').where('id', '=', userId).execute();
    });
    // No userId: the user row is gone. The outbox forgets the address once it is sent.
    await deps.outbox.send({
      template: 'account_deleted',
      to: user.email,
      locale: user.locale,
      payload: {},
    });
    return reply.status(204).send();
  });
}
