import { describe, expect, it } from 'vitest';
import { loadConfig } from '../src/app/config.js';

const base = {
  DATABASE_URL: 'postgres://u:p@db.example/abitus',
  JWT_ACCESS_SECRET: 'a'.repeat(48),
  REFRESH_TOKEN_PEPPER: 'b'.repeat(48),
  CODE_PEPPER: 'c'.repeat(48),
  IP_HASH_PEPPER: 'd'.repeat(48),
  JOBS_SECRET: 'e'.repeat(48),
  SMTP_HOST: 'smtp.example',
  SMTP_PORT: '587',
  MAIL_FROM: 'Abitus-D <no-reply@example.com>',
};

describe('database connection in production', () => {
  it('refuses to start without TLS', () => {
    expect(() => loadConfig({ ...base, NODE_ENV: 'production' })).toThrow(/sslmode/);
  });

  it('starts with sslmode=require', () => {
    const url = `${base.DATABASE_URL}?sslmode=require`;
    expect(loadConfig({ ...base, NODE_ENV: 'production', DATABASE_URL: url }).env).toBe('production');
  });
});
