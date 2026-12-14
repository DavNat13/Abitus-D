-- 030 - Training days of a routine, a bit mask with Monday in bit 0 (19j).
-- Reversal: drop the column.
alter table routines
  add column weekdays smallint not null default 0 check (weekdays between 0 and 127);
