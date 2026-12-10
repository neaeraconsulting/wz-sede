#!/usr/bin/env bash
set -euo pipefail

# The Postgres entrypoint runs this only when initializing an empty data volume.
psql --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" \
  --set ON_ERROR_STOP=1 --single-transaction \
  --file /opt/conadmin-init/schema.sql \
  --file /opt/conadmin-init/seed.sql \
  --file /opt/conadmin-init/sync-sequences.sql
