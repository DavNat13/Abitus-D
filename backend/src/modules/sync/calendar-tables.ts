// The planned days of the calendar: a routine or, since 1.1.0, a running plan session.
import { z } from 'zod';

const isoDate = z.iso.date();
const updatedAt = z.iso.datetime({ offset: true });
// Migration 031. The app never clears a plan key, so null means "I do not have it" (a 1.0 client,
// or a phone that pulled the day before upgrading) and must not erase the stored one.
const cardioKey = z
  .string()
  .regex(/^p1\.[0-9a-z.]{1,40}$/)
  .nullable()
  .optional()
  .transform((key) => key ?? undefined);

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
