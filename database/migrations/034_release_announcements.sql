-- Version notices by mail: each published version is announced once, and each account can stop them.
-- Reversal: drop table release_announcements; alter table users drop column mail_news.
create table release_announcements (
  version text primary key check (char_length(version) <= 20),
  announced_at timestamptz not null default now()
);

alter table users add column mail_news boolean not null default true;
