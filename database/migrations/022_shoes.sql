-- Phase 7c (02o): running shoes and their distance. Each cardio track may point to a shoe; the
-- shoe distance is its starting distance plus the tracks that use it (computed, not stored).
-- Reversal: alter table cardio_tracks drop column shoe_id; drop table shoes.
create table shoes (
  id uuid primary key,
  user_id uuid not null references users (id) on delete cascade,
  name text not null check (char_length(name) between 1 and 40),
  start_distance_m numeric(9, 1) not null default 0 check (start_distance_m between 0 and 5000000),
  retired boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null,
  deleted_at timestamptz,
  server_seq bigint not null default nextval('sync_seq')
);
create index shoes_user_seq_idx on shoes (user_id, server_seq);
create trigger shoes_bump_server_seq before update on shoes
  for each row execute function bump_server_seq();

alter table cardio_tracks add column shoe_id uuid;
