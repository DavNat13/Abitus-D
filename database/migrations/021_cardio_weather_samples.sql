-- Phase 7 (02n): weather samples during the activity (Open-Meteo every 15 minutes, at the start
-- and at the end). Small JSON array: seconds from the start, temperature (C), humidity (%),
-- wind (m/s) and WMO weather code.
-- Reversal: alter table cardio_tracks drop column weather.
alter table cardio_tracks
  add column weather text not null default '[]' check (char_length(weather) <= 4000);
