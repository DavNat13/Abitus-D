-- Phase 9 (02q): end-to-end encryption of health data. The app encrypts health fields with a
-- random data key (AES-256-GCM) and sends only the ciphertext in `sealed`; the server cannot
-- read it. The data key travels wrapped with a key derived from the password (PBKDF2), so the
-- user's other devices can open it. The server never sees the data key in clear.
-- Reversal: drop table user_health_keys; alter table body_measurements, cardio_tracks and
-- athlete_profiles drop column sealed.
create table user_health_keys (
  user_id uuid primary key references users (id) on delete cascade,
  salt text not null check (char_length(salt) between 16 and 64),
  wrapped text not null check (char_length(wrapped) between 40 and 200),
  updated_at timestamptz not null default now()
);

alter table body_measurements add column sealed text check (char_length(sealed) <= 4000);
alter table cardio_tracks add column sealed text check (char_length(sealed) <= 4000);
alter table athlete_profiles add column sealed text check (char_length(sealed) <= 8000);
