import { z } from 'zod';
import { sealedSchema } from './sealed.js';

const meters = (min: number, max: number) => z.number().min(min).max(max).nullable();

export const progressSchemas = {
  body_measurements: z.strictObject({
    id: z.uuid(),
    measuredOn: z.iso.date(),
    weightKg: z.number().min(20).max(500).nullable(),
    waistM: meters(0.3, 2.5),
    chestM: meters(0.3, 2.5),
    hipM: meters(0.3, 2.5),
    armM: meters(0.1, 1),
    thighM: meters(0.2, 1.5),
    note: z.string().max(200),
    sealed: sealedSchema(4000),
    updatedAt: z.iso.datetime({ offset: true }),
  }),
  // Phase 6b: periodic assessments (results as a small JSON object) and training pauses.
  assessments: z.strictObject({
    id: z.uuid(),
    assessedOn: z.iso.date(),
    results: z
      .string()
      .max(4000)
      .refine((s) => {
        try {
          const v: unknown = JSON.parse(s);
          return typeof v === 'object' && v !== null && !Array.isArray(v);
        } catch {
          return false;
        }
      }),
    note: z.string().max(200),
    updatedAt: z.iso.datetime({ offset: true }),
  }),
  // The order of the two dates is enforced by the database check constraint.
  training_pauses: z.strictObject({
    id: z.uuid(),
    startsOn: z.iso.date(),
    endsOn: z.iso.date(),
    reason: z.string().max(80),
    updatedAt: z.iso.datetime({ offset: true }),
  }),
  // Dated goals; the order of the two dates is enforced by the database check constraint.
  goals: z.strictObject({
    id: z.uuid(),
    exerciseId: z.uuid(),
    target: z.number().gt(0).max(100_000),
    startValue: z.number().min(0).max(100_000),
    startedOn: z.iso.date(),
    dueOn: z.iso.date(),
    updatedAt: z.iso.datetime({ offset: true }),
  })
    .refine((g) => {
      const days = (Date.parse(g.dueOn) - Date.parse(g.startedOn)) / 86_400_000;
      return days > 0 && days <= 730;
    }),
} as const;

export const PROGRESS_NUMERIC_COLUMNS = [
  'weight_kg',
  'waist_m',
  'chest_m',
  'hip_m',
  'arm_m',
  'thigh_m',
];
