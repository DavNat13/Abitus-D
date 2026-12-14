-- Block B, dated goals (10e): one target per exercise with a start mark and a due date.
-- Values are SI: estimated 1RM in kg, repetitions or seconds, according to the exercise.
-- exercise_id has no foreign key: an own exercise may arrive in the same push as its goal.
-- Reversal: drop table goals.
create table goals (
  id uuid primary key,
  user_id uuid not null references users (id) on delete cascade,
  exercise_id uuid not null,
  target double precision not null check (target > 0 and target <= 100000),
  start_value double precision not null check (start_value >= 0 and start_value <= 100000),
  started_on date not null,
  due_on date not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null,
  deleted_at timestamptz,
  server_seq bigint not null default nextval('sync_seq'),
  check (due_on > started_on and due_on - started_on <= 730)
);
create index goals_user_seq_idx on goals (user_id, server_seq);
create trigger goals_bump_server_seq before update on goals
  for each row execute function bump_server_seq();
