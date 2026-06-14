#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

BACKUP_DIR="$SCRIPT_DIR/backups/postgres"
POSTGRES_CONTAINER="${POSTGRES_CONTAINER:-todo-postgres}"
POSTGRES_USER="${DB_USERNAME:-postgres}"
DRILL_DB="todo_restore_drill_$(date +%Y%m%d_%H%M%S)"

if ! docker ps --format '{{.Names}}' | grep -qx "$POSTGRES_CONTAINER"; then
  echo "$POSTGRES_CONTAINER is not running"
  exit 1
fi

BACKUP_PATH="${1:-}"
if [ -z "$BACKUP_PATH" ]; then
  BACKUP_PATH="$(ls -t "$BACKUP_DIR"/todo_db_*.backup 2>/dev/null | head -n 1 || true)"
fi
if [ -z "$BACKUP_PATH" ] || [ ! -s "$BACKUP_PATH" ]; then
  echo "Backup file not found. Usage: bash restore-drill.sh [backup-file]"
  exit 1
fi

TMP_BACKUP="/tmp/restore_drill_$(basename "$BACKUP_PATH")"

cleanup() {
  if [ "${KEEP_DRILL_DB:-false}" != "true" ]; then
    docker exec "$POSTGRES_CONTAINER" dropdb -U "$POSTGRES_USER" --if-exists "$DRILL_DB" >/dev/null 2>&1 || true
  fi
  docker exec "$POSTGRES_CONTAINER" rm -f "$TMP_BACKUP" >/dev/null 2>&1 || true
}
trap cleanup EXIT

echo "Restoring backup into temporary database: $DRILL_DB"
docker cp "$BACKUP_PATH" "$POSTGRES_CONTAINER:$TMP_BACKUP"
docker exec "$POSTGRES_CONTAINER" createdb -U "$POSTGRES_USER" "$DRILL_DB"
docker exec "$POSTGRES_CONTAINER" pg_restore -U "$POSTGRES_USER" -d "$DRILL_DB" "$TMP_BACKUP"

echo "Core table counts:"
docker exec "$POSTGRES_CONTAINER" psql -U "$POSTGRES_USER" -d "$DRILL_DB" -Atc "SELECT 'users=' || count(*) || ', max_created_at=' || COALESCE(max(created_at)::text, 'null') FROM users;"
docker exec "$POSTGRES_CONTAINER" psql -U "$POSTGRES_USER" -d "$DRILL_DB" -Atc "SELECT 'tasks=' || count(*) || ', max_created_at=' || COALESCE(max(created_at)::text, 'null') FROM tasks;"
docker exec "$POSTGRES_CONTAINER" psql -U "$POSTGRES_USER" -d "$DRILL_DB" -Atc "SELECT 'audit_logs=' || count(*) || ', max_created_at=' || COALESCE(max(created_at)::text, 'null') FROM audit_logs;"

if [ "${KEEP_DRILL_DB:-false}" = "true" ]; then
  echo "Drill database kept: $DRILL_DB"
else
  echo "Restore drill completed; temporary database will be removed."
fi
