-- Phase 7 (02n): compact activity profile for the pace and elevation charts, and the weather
-- at the start of the activity (Open-Meteo, CC BY 4.0). Wind in m/s; weather_code is WMO 4677.
-- Reversal: alter table cardio_tracks drop column profile; alter table workout_sessions
-- drop column wind_mps, drop column weather_code.
alter table cardio_tracks
  add column profile text not null default '[]' check (char_length(profile) <= 12000);

alter table workout_sessions
  add column wind_mps numeric(4, 1) check (wind_mps between 0 and 100),
  add column weather_code smallint check (weather_code between 0 and 99);
