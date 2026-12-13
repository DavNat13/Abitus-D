-- 029 - Superset and AMRAP groups, and the personalization of an exercise inside a routine (19h).
-- Reversal: drop both tables and the two added columns.
alter table routine_exercises
  add column custom_name text not null default '' check (char_length(custom_name) <= 80),
  add column technique text not null default '' check (char_length(technique) <= 1000);

create table routine_groups (
  id uuid primary key,
  user_id uuid not null references users (id) on delete cascade,
  routine_id uuid not null,
  code text not null check (char_length(code) <= 40),
  kind text not null check (kind in ('superset', 'amrap')),
  rounds smallint check (rounds between 1 and 100),
  time_cap_s integer check (time_cap_s between 0 and 86400),
  rest_s integer check (rest_s between 0 and 3600),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null,
  deleted_at timestamptz,
  server_seq bigint not null default nextval('sync_seq')
);
create index routine_groups_user_seq_idx on routine_groups (user_id, server_seq);
create trigger routine_groups_bump_server_seq before update on routine_groups
  for each row execute function bump_server_seq();

create table session_groups (
  id uuid primary key,
  user_id uuid not null references users (id) on delete cascade,
  session_id uuid not null,
  code text not null check (char_length(code) <= 40),
  kind text not null check (kind in ('superset', 'amrap')),
  rounds smallint check (rounds between 1 and 100),
  time_cap_s integer check (time_cap_s between 0 and 86400),
  rest_s integer check (rest_s between 0 and 3600),
  rounds_done smallint not null default 0 check (rounds_done between 0 and 1000),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null,
  deleted_at timestamptz,
  server_seq bigint not null default nextval('sync_seq')
);
create index session_groups_user_seq_idx on session_groups (user_id, server_seq);
create trigger session_groups_bump_server_seq before update on session_groups
  for each row execute function bump_server_seq();
