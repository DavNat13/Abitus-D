#!/usr/bin/env bash
# Encrypted logical backup of the Abitus-D database (Phase 10).
# Needs: DATABASE_URL (direct connection, not the pooler), BACKUP_PASSPHRASE, pg_dump and gpg.
# Output: abitus-d-<UTC date>.dump.gpg in the folder given as $1 (default: current folder).
# pg_dump custom format, encrypted with gpg AES-256 (integrity checked on decrypt).
set -euo pipefail
: "${DATABASE_URL:?DATABASE_URL is required}"
: "${BACKUP_PASSPHRASE:?BACKUP_PASSPHRASE is required}"
out_dir="${1:-.}"
file="$out_dir/abitus-d-$(date -u +%Y-%m-%dT%H%MZ).dump.gpg"
pg_dump --format=custom --no-owner --no-privileges "$DATABASE_URL" \
  | gpg --batch --yes --symmetric --cipher-algo AES256 --s2k-digest-algo SHA512 \
      --s2k-count 65011712 --passphrase-fd 3 --output "$file" 3<<<"$BACKUP_PASSPHRASE"
echo "$file"
