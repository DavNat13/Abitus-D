import { z } from 'zod';

/**
 * Health fields encrypted on the device (AES-256-GCM, base64). The server stores the text and
 * never decrypts it; it only checks the shape and the size (migration 026).
 */
export const sealedSchema = (max: number) =>
  z
    .string()
    .max(max)
    .regex(/^[A-Za-z0-9+/]+={0,2}$/)
    .nullable()
    .default(null);
