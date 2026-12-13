-- RPE goes from 0 to 10, like RIR.
alter table sets drop constraint sets_rpe_check;
alter table sets add constraint sets_rpe_check check (rpe between 0 and 10);
alter table routine_exercises drop constraint routine_exercises_target_rpe_check;
alter table routine_exercises add constraint routine_exercises_target_rpe_check check (target_rpe between 0 and 10);
