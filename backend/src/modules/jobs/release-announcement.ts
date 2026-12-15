// Announces a newly published version by mail, once. The GitHub release is the trigger: the same
// one the app checks. The download address is private and comes from the environment.
import { sql } from 'kysely';
import { z } from 'zod';
import type { Db } from '../../shared/database.js';
import { MAIL_PRIORITY } from '../mail/mail-catalog.js';

const LATEST = 'https://api.github.com/repos/DavNat13/Abitus-D/releases/latest';
const TIMEOUT_MS = 8000;
/** Older releases are never announced, so a first deploy does not mail about the past. */
const FRESH_MS = 7 * 86_400_000;
const MAX_FEATURES = 8;
const MAX_LINE = 100;

export const releaseSchema = z.object({
  tag_name: z.string().regex(/^v\d{1,3}\.\d{1,3}\.\d{1,3}$/),
  draft: z.boolean(),
  prerelease: z.boolean(),
  published_at: z.iso.datetime({ offset: true }),
  body: z.string().nullable(),
});
export type Release = z.infer<typeof releaseSchema>;

/** The list lines of the release notes are what the mail shows as new. */
export function features(body: string | null): string[] {
  return (body ?? '')
    .split(/\r?\n/)
    .filter((line) => /^\s*[-*]\s+\S/.test(line))
    .map((line) => line.replace(/^\s*[-*]\s+/, '').replace(/[*`]/g, '').trim().slice(0, MAX_LINE))
    .slice(0, MAX_FEATURES);
}

/** Why nothing was queued, so the job log says it instead of a silent zero. */
export type Skipped = 'draft' | 'too_old' | 'already_announced' | 'no_download_url';

export interface Announced {
  readonly queued: number;
  readonly skipped?: Skipped;
}

export async function latestRelease(): Promise<Release | { readonly failed: string }> {
  const response = await fetch(LATEST, {
    headers: { accept: 'application/vnd.github+json', 'user-agent': 'abitus-d-backend' },
    signal: AbortSignal.timeout(TIMEOUT_MS),
  });
  if (!response.ok) return { failed: `github_${String(response.status)}` };
  const parsed = releaseSchema.safeParse(await response.json());
  return parsed.success ? parsed.data : { failed: 'unexpected_release' };
}

/** Queues one mail per verified account that wants news. */
export async function announce(
  db: Db,
  release: Release,
  downloadUrl: string,
  now: number = Date.now(),
): Promise<Announced> {
  if (release.draft || release.prerelease) return { queued: 0, skipped: 'draft' };
  if (now - Date.parse(release.published_at) > FRESH_MS) return { queued: 0, skipped: 'too_old' };
  const version = release.tag_name.slice(1);
  const payload = JSON.stringify({ version, downloadUrl, features: features(release.body) });
  return db.transaction().execute(async (trx) => {
    const first = await sql`insert into release_announcements (version) values (${version})
      on conflict (version) do nothing returning version`.execute(trx);
    if (first.rows.length === 0) return { queued: 0, skipped: 'already_announced' as const };
    const queued = await sql`insert into email_outbox
        (id, user_id, to_email, template, locale, payload, priority)
      select gen_random_uuid(), id, email, 'update_available',
        case when locale like 'en%' then 'en' else 'es' end, ${payload}::jsonb, ${MAIL_PRIORITY.low}
      from users where email_verified_at is not null and deleted_at is null and mail_news
      returning id`.execute(trx);
    return { queued: queued.rows.length };
  });
}
