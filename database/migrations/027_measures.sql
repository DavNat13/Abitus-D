-- 027 - Measures, load type, sides and per-set objectives chosen by the athlete (19h).
-- Every column has a default, so older clients keep working.
-- Reversal: drop the added columns from routine_exercises, session_exercises and sets.
alter table routine_exercises
  add column measures text not null default '' check (char_length(measures) <= 120),
  add column load_type text not null default '' check (char_length(load_type) <= 20),
  add column load_count smallint check (load_count between 1 and 2),
  add column per_side boolean not null default false,
  add column set_plan text not null default '' check (char_length(set_plan) <= 12000);

alter table session_exercises
  add column measures text not null default '' check (char_length(measures) <= 120),
  add column load_type text not null default '' check (char_length(load_type) <= 20),
  add column load_count smallint check (load_count between 1 and 2),
  add column per_side boolean not null default false;

alter table sets
  add column height_m numeric(5, 2) check (height_m between 0 and 20),
  add column calories integer check (calories between 0 and 100000),
  add column speed_mps numeric(5, 2) check (speed_mps between 0 and 100),
  add column pace_s_per_km integer check (pace_s_per_km between 0 and 36000),
  add column incline_pct numeric(5, 2) check (incline_pct between -50 and 100);
