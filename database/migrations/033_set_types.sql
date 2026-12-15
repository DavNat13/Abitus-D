-- Block B, set types of 10e: cluster, negative and isometric. Only widens the accepted values,
-- so earlier app versions keep syncing.
-- Reversal: restore the previous list after changing those rows to 'normal'.
alter table sets drop constraint sets_set_type_check;
alter table sets add constraint sets_set_type_check check (set_type in
  ('normal', 'warmup', 'drop', 'amrap', 'failure', 'rest_pause', 'cluster', 'negative', 'isometric'));
