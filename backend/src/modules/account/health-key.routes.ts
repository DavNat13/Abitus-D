// Phase 9 (02q): wrapped health data key. The app derives a key from the password (PBKDF2),
// wraps its random data key with it and stores only the wrapped value here. The server never
// sees the data key; it checks the password before storing so a typo cannot lock the data.
import type { FastifyInstance } from 'fastify';
import type { ZodTypeProvider } from 'fastify-type-provider-zod';
import { z } from 'zod';
import type { AppDeps } from '../../app/app-deps.js';
import { writeAudit } from '../../shared/audit-log.js';
import { verifyPassword } from '../../shared/crypto/password-hasher.js';
import { AppError } from '../../shared/errors.js';
import { authenticate, requireAuth } from '../auth/authenticate.js';
import { AUTH_LIMITS } from '../auth/auth-limits.js';
import { passwordSchema } from '../auth/auth.schemas.js';
import { UserRepository } from '../auth/user.repository.js';

const base64 = (min: number, max: number) =>
  z
    .string()
    .min(min)
    .max(max)
    .regex(/^[A-Za-z0-9+/]+={0,2}$/);

const keyBody = z.strictObject({
  password: passwordSchema,
  salt: base64(16, 64),
  wrapped: base64(40, 200),
});

const keyResponse = z.object({ salt: z.string().nullable(), wrapped: z.string().nullable() });

export function registerHealthKeyRoutes(server: FastifyInstance, deps: AppDeps): void {
  const app = server.withTypeProvider<ZodTypeProvider>();
  const users = new UserRepository(deps.db);
  const preHandler = authenticate(deps);

  app.get(
    '/v1/me/health-key',
    { preHandler, schema: { response: { 200: keyResponse } } },
    async (req) => {
      const row = await deps.db
        .selectFrom('user_health_keys')
        .select(['salt', 'wrapped'])
        .where('user_id', '=', requireAuth(req).userId)
        .executeTakeFirst();
      return { salt: row?.salt ?? null, wrapped: row?.wrapped ?? null };
    },
  );

  app.put('/v1/me/health-key', { preHandler, schema: { body: keyBody } }, async (req, reply) => {
    const { userId, deviceId } = requireAuth(req);
    await deps.limiter.consume(AUTH_LIMITS.changePasswordPerUser, userId);
    const user = await users.findById(userId);
    if (user === undefined || !(await verifyPassword(user.passwordHash, req.body.password))) {
      throw new AppError('AUTH_INVALID_CREDENTIALS');
    }
    const { salt, wrapped } = req.body;
    await deps.db
      .insertInto('user_health_keys')
      .values({ user_id: userId, salt, wrapped })
      .onConflict((oc) => oc.column('user_id').doUpdateSet({ salt, wrapped, updated_at: new Date() }))
      .execute();
    await writeAudit(deps.db, { userId, event: 'health_key_saved', deviceId });
    return reply.status(204).send();
  });
}
