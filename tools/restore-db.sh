#!/usr/bin/env bash
# Restores a backup made by export-db.sh into TARGET_URL (Phase 10).
# Needs: TARGET_URL, BACKUP_PASSPHRASE, pg_restore and gpg. Replaces existing objects.
# Use an empty database or a Neon branch first; never point it at production without a reason.
set -euo pipefail
: "${TARGET_URL:?TARGET_URL is required}"
: "${BACKUP_PASSPHRASE:?BACKUP_PASSPHRASE is required}"
file="${1:?usage: restore-db.sh <backup.dump.gpg>}"
gpg --batch --quiet --decrypt --passphrase-fd 3 "$file" 3<<<"$BACKUP_PASSPHRASE" \
  | pg_restore --clean --if-exists --no-owner --no-privileges --dbname "$TARGET_URL"
echo "restored $file"
