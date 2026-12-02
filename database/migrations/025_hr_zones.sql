-- Phase 7b (02p): heart rate zones of an activity imported from Health Connect, as seconds per
-- zone (5 zones by percent of maximum heart rate). Raw heart rate samples are never stored.
-- Reversal: alter table cardio_tracks drop column hr_zones.
alter table cardio_tracks
  add column hr_zones text not null default '[]' check (char_length(hr_zones) <= 200);
