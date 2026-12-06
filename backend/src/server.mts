// Entry point for local runs and for Vercel. It is .mts so Vercel runs it as an ES module, and it
// imports fastify itself (needed by zero-config detection); buildApp adds the modules.
import Fastify from 'fastify';
import { createDeps } from './app/app-deps.js';
import { appOptions, buildApp } from './app/build-app.js';
import { loadConfig } from './app/config.js';
import { createSmtpSender } from './modules/mail/mail-sender.js';
import { createDatabase } from './shared/database.js';

const config = loadConfig();
const db = createDatabase(config.databaseUrl, config.dbPoolMax);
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
