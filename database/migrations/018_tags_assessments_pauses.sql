-- Phase 6b (02l): session tags, periodic assessments and training pauses for the tolerant streak.
-- Tags are short words separated by commas, kept in the session row so they sync with it.
-- Assessment results are a small JSON object of test results in SI units (kg, m, s).
-- Reversal: drop training_pauses; drop assessments; alter table workout_sessions drop column tags.
alter table workout_sessions add column tags text not null default ''
  check (char_length(tags) <= 200);

create table assessments (
  id uuid primary key,
  user_id uuid not null references users (id) on delete cascade,
  assessed_on date not null,
  results text not null default '{}' check (char_length(results) <= 4000),
  note text not null default '' check (char_length(note) <= 200),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null,
  deleted_at timestamptz,
  server_seq bigint not null default nextval('sync_seq')
);
create index assessments_user_seq_idx on assessments (user_id, server_seq);
create trigger assessments_bump_server_seq before update on assessments
  for each row execute function bump_server_seq();

create table training_pauses (
  id uuid primary key,
  user_id uuid not null references users (id) on delete cascade,
  starts_on date not null,
  ends_on date not null,
  reason text not null default '' check (char_length(reason) <= 80),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null,
  deleted_at timestamptz,
  server_seq bigint not null default nextval('sync_seq'),
  check (ends_on >= starts_on and ends_on - starts_on <= 90)
);
create index training_pauses_user_seq_idx on training_pauses (user_id, server_seq);
create trigger training_pauses_bump_server_seq before update on training_pauses
  for each row execute function bump_server_seq();
