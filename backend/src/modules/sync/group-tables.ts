// Superset and AMRAP groups (19h). Joined into the generic sync by planning-tables.ts.
import { z } from 'zod';

const updatedAt = z.iso.datetime({ offset: true });
const optionalInt = (min: number, max: number) => z.number().int().min(min).max(max).nullable();

const group = {
  id: z.uuid(),
  code: z.string().max(40),
  kind: z.enum(['superset', 'amrap']),
  rounds: optionalInt(1, 100),
  timeCapS: optionalInt(0, 86400),
  restS: optionalInt(0, 3600),
  updatedAt,
};

export const groupSchemas = {
  routine_groups: z.strictObject({ ...group, routineId: z.uuid() }),
  session_groups: z.strictObject({
    ...group,
    sessionId: z.uuid(),
    roundsDone: z.number().int().min(0).max(1000),
  }),
} as const;
