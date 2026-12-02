// Phase 7 (02n): cardio track summaries. Joined into the generic sync by planning-tables.ts.
// The polyline is the simplified route; raw GPS points are never sent to the server.
import { z } from 'zod';
import { sealedSchema } from './sealed.js';

const jsonArray = (max: number) =>
  z
    .string()
    .max(max)
    .refine((s) => {
      try {
        return Array.isArray(JSON.parse(s));
      } catch {
        return false;
      }
    });

export const cardioSchemas = {
  cardio_tracks: z
    .strictObject({
      id: z.uuid(),
      sessionExerciseId: z.uuid(),
      source: z.enum(['gps', 'manual', 'health_connect', 'pool']),
      distanceM: z.number().min(0).max(1_000_000),
      durationS: z.number().int().min(0).max(172_800),
      movingDurationS: z.number().int().min(0).max(172_800),
      avgPaceSPerKm: z.number().min(60).max(36_000).nullable(),
      elevationGainM: z.number().min(0).max(20_000).nullable(),
      elevationLossM: z.number().min(0).max(20_000).nullable(),
      avgHr: z.number().int().min(30).max(250).nullable(),
      maxHr: z.number().int().min(30).max(250).nullable(),
      // Encoded polyline alphabet (ASCII 63 to 126).
      polyline: z
        .string()
        .max(20_000)
        .regex(/^[?-~]*$/),
      pointsCount: z.number().int().min(0).max(10_000),
      splits: jsonArray(8000),
      bestEfforts: jsonArray(2000),
      // Added by migration 020; older clients omit it.
      profile: jsonArray(12000).default('[]'),
      // Added by migration 021: weather samples during the activity.
      weather: jsonArray(4000).default('[]'),
      // Added by migration 022.
      shoeId: z.uuid().nullable().default(null),
      // Added by migration 023.
      steps: z.number().int().min(0).max(500_000).nullable().default(null),
      avgCadenceSpm: z.number().int().min(0).max(300).nullable().default(null),
      // Added by migration 024: pool swimming.
      swimLaps: jsonArray(20000).default('[]'),
      poolLengthM: z.number().min(10).max(100).nullable().default(null),
      equipment: z
        .string()
        .max(100)
        .regex(/^[a-z_,]*$/)
        .default(''),
      // Added by migration 025: seconds in each heart rate zone.
      hrZones: jsonArray(200).default('[]'),
      sealed: sealedSchema(4000),
      updatedAt: z.iso.datetime({ offset: true }),
    })
    .refine((r) => r.movingDurationS <= r.durationS),
  shoes: z.strictObject({
    id: z.uuid(),
    name: z.string().trim().min(1).max(40),
    startDistanceM: z.number().min(0).max(5_000_000),
    retired: z.boolean(),
    updatedAt: z.iso.datetime({ offset: true }),
  }),
} as const;

export const CARDIO_NUMERIC_COLUMNS = [
  'avg_pace_s_per_km',
  'elevation_gain_m',
  'elevation_loss_m',
  'temperature_c',
  'start_distance_m',
  'pool_length_m',
  'wind_mps',
];
