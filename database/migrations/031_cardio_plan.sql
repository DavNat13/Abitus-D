-- 031 - A planned day can be a running plan session (1.1.0). The key rebuilds its steps.
-- Reversal: drop the column.
alter table scheduled_workouts
  add column cardio_key text check (cardio_key is null or length(cardio_key) <= 48);
