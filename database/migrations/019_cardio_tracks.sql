-- Phase 7 (02n): GPS and manual cardio summaries, plus session conditions noted by hand.
-- One track per session exercise. The route is simplified (Douglas-Peucker) and stored as an
-- encoded polyline; raw points never leave the device. Splits and best efforts are small JSON
-- arrays in SI units (m, s), computed on the device when the activity ends.
-- Reversal: drop cardio_tracks; alter table workout_sessions drop column temperature_c,
-- drop column humidity_pct, drop column altitude_m, drop column result.
alter table workout_sessions
  add column temperature_c numeric(4, 1) check (temperature_c between -50 and 60),
  add column humidity_pct smallint check (humidity_pct between 0 and 100),
  add column altitude_m smallint check (altitude_m between -500 and 9000),
  add column result text not null default '' check (char_length(result) <= 40);

create table cardio_tracks (
  id uuid primary key,
  user_id uuid not null references users (id) on delete cascade,
  session_exercise_id uuid not null,
  source text not null check (source in ('gps', 'manual', 'health_connect')),
  distance_m numeric(9, 1) not null check (distance_m between 0 and 1000000),
  duration_s integer not null check (duration_s between 0 and 172800),
  moving_duration_s integer not null check (moving_duration_s between 0 and 172800),
  avg_pace_s_per_km numeric(7, 1) check (avg_pace_s_per_km between 60 and 36000),
  elevation_gain_m numeric(6, 1) check (elevation_gain_m between 0 and 20000),
  elevation_loss_m numeric(6, 1) check (elevation_loss_m between 0 and 20000),
  avg_hr smallint check (avg_hr between 30 and 250),
  max_hr smallint check (max_hr between 30 and 250),
  polyline text not null default '' check (char_length(polyline) <= 20000),
  points_count integer not null default 0 check (points_count between 0 and 10000),
  splits text not null default '[]' check (char_length(splits) <= 8000),
  best_efforts text not null default '[]' check (char_length(best_efforts) <= 2000),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null,
  deleted_at timestamptz,
  server_seq bigint not null default nextval('sync_seq'),
  check (moving_duration_s <= duration_s)
);
create index cardio_tracks_user_seq_idx on cardio_tracks (user_id, server_seq);
create trigger cardio_tracks_bump_server_seq before update on cardio_tracks
  for each row execute function bump_server_seq();
