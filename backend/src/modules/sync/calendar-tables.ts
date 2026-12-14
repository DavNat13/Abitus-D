// The planned days of the calendar: a routine or, since 1.1.0, a running plan session.
import { z } from 'zod';

const isoDate = z.iso.date();
const updatedAt = z.iso.datetime({ offset: true });
// Migration 031. Optional without default: a 1.0 client omits it and must not clear it.
const cardioKey = z
  .string()
  .regex(/^p1\.[0-9a-z.]{1,40}$/)
  .nullable()
  .optional();

export const calendarSchemas = {
  scheduled_workouts: z.strictObject({
    id: z.uuid(),
    date: isoDate,
    routineId: z.uuid().nullable(),
    programDayId: z.uuid().nullable(),
    status: z.enum(['planned', 'done', 'skipped']),
    sessionId: z.uuid().nullable(),
    rescheduledFrom: isoDate.nullable(),
    plannedTime: z
      .string()
      .regex(/^([01][0-9]|2[0-3]):[0-5][0-9]$/)
      .nullable()
      .default(null),
    cardioKey,
    updatedAt,
  }),
} as const;
