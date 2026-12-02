-- Phase 7b (02p): pool swimming. Laps as a small JSON array (seconds, stroke key and whether it
-- was rest), the pool length in meters (25, 50, 22.86 for 25 yd, or the user's) and the equipment
-- used, as comma separated keys (pull_buoy, paddles, fins, kickboard).
-- Reversal: alter table cardio_tracks drop column swim_laps, drop column pool_length_m,
-- drop column equipment.
alter table cardio_tracks
  add column swim_laps text not null default '[]' check (char_length(swim_laps) <= 20000),
  add column pool_length_m numeric(5, 2) check (pool_length_m between 10 and 100),
  add column equipment text not null default '' check (char_length(equipment) <= 100);

alter table cardio_tracks drop constraint cardio_tracks_source_check;
alter table cardio_tracks
  add constraint cardio_tracks_source_check check (source in ('gps', 'manual', 'health_connect', 'pool'));
