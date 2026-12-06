// Entry point for local runs and for Vercel: zero-config Fastify needs this file to import
// fastify itself, so the instance is created here and the modules are added by buildApp.
import Fastify from 'fastify';
import { createDeps } from './app/app-deps.js';
import { appOptions, buildApp } from './app/build-app.js';
import { loadConfig } from './app/config.js';
import { createSmtpSender } from './modules/mail/mail-sender.js';
import { createDatabase } from './shared/database.js';

const config = loadConfig();
const db = createDatabase(config.databaseUrl);
const app = await buildApp(
  createDeps(config, db, createSmtpSender(config.smtp)),
  Fastify(appOptions(config.logLevel)),
);

app.addHook('onClose', async () => {
  await db.destroy();
});

try {
  await app.listen({ port: config.port, host: '0.0.0.0' });
} catch (error) {
  app.log.error(error);
  process.exit(1);
}
