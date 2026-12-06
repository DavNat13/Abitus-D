// Vercel function (Phase 10): every request is rewritten here (vercel.json) and handed to the
// Fastify app compiled by `npm run build`, the pattern Fastify documents for serverless hosts.
// Local runs keep using src/server.mts with app.listen.
import Fastify from 'fastify';
import { createDeps } from '../dist/app/app-deps.js';
import { appOptions, buildApp } from '../dist/app/build-app.js';
import { loadConfig } from '../dist/app/config.js';
import { createSmtpSender } from '../dist/modules/mail/mail-sender.js';
import { createDatabase } from '../dist/shared/database.js';

const config = loadConfig();
const app = await buildApp(
  createDeps(config, createDatabase(config.databaseUrl, config.dbPoolMax), createSmtpSender(config.smtp)),
  Fastify(appOptions(config.logLevel)),
);
await app.ready();

export default function handler(request, response) {
  app.server.emit('request', request, response);
}
