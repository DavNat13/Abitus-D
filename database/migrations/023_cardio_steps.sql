-- Phase 7c (02o): steps and average cadence from the phone step counter during GPS activities.
-- Reversal: alter table cardio_tracks drop column steps, drop column avg_cadence_spm.
alter table cardio_tracks
  add column steps integer check (steps between 0 and 500000),
  add column avg_cadence_spm smallint check (avg_cadence_spm between 0 and 300);
