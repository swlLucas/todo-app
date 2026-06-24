#!/bin/bash
set -euo pipefail

echo "===== Todo App deploy ====="
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

PACKAGE_RELEASE_DIR="${1:-$SCRIPT_DIR/release}"
BACKUP_DIR="$SCRIPT_DIR/backups/postgres"
RELEASES_DIR="$SCRIPT_DIR/releases"
CURRENT_LINK="$SCRIPT_DIR/current"
BACKUP_TS="$(date +%Y%m%d_%H%M%S)"
BACKUP_FILE="todo_db_${BACKUP_TS}.backup"
SNAPSHOT_FILE="todo_db_${BACKUP_TS}_snapshot.txt"
POSTGRES_CONTAINER="todo-postgres"
POSTGRES_DB="todo_db"
POSTGRES_USER="${DB_USERNAME:-postgres}"
RELEASE_FILE="$SCRIPT_DIR/RELEASE.txt"

read_release_value() {
  local key="$1"
  grep -E "^${key}=" "$RELEASE_FILE" | head -n 1 | cut -d= -f2- | tr -d '\r'
}

require_file() {
  local path="$1"
  if [ ! -f "$path" ]; then
    echo "Required file is missing: $path"
    exit 1
  fi
}

require_dir() {
  local path="$1"
  if [ ! -d "$path" ]; then
    echo "Required directory is missing: $path"
    exit 1
  fi
}

if [ ! -f "$RELEASE_FILE" ]; then
  echo "RELEASE.txt is required. Deployment refused."
  exit 1
fi

VERSION="$(read_release_value version)"
COMMIT="$(read_release_value commit)"
TAG="$(read_release_value tag)"
BUILD_TIME="$(read_release_value buildTime)"
DIRTY="$(read_release_value dirty)"
PACKAGER_VERIFIED="$(read_release_value commitVerifiedByPackager)"

if [ -z "$VERSION" ] || [ -z "$COMMIT" ] || [ -z "$TAG" ] || [ "$PACKAGER_VERIFIED" != "true" ]; then
  echo "Invalid RELEASE.txt. Required keys: version, commit, tag, commitVerifiedByPackager=true."
  exit 1
fi

if git rev-parse --git-dir >/dev/null 2>&1; then
  git cat-file -e "${COMMIT}^{commit}" || {
    echo "Release commit is not present in this git checkout: $COMMIT"
    exit 1
  }
else
  echo "/usr/todo is not a git workspace; trusting packager verification marker."
fi

require_file "$PACKAGE_RELEASE_DIR/backend/app.jar"
require_dir "$PACKAGE_RELEASE_DIR/frontend/dist"
require_file "$PACKAGE_RELEASE_DIR/frontend/dist/index.html"
require_file "$PACKAGE_RELEASE_DIR/frontend/nginx/default.conf"
require_file "$SCRIPT_DIR/docker-compose.yml"
require_file "$SCRIPT_DIR/create-auth-db.sh"
require_file "$SCRIPT_DIR/db/init/schema.sql"

echo "Release version: $VERSION"
echo "Release commit:  $COMMIT"
echo "Release tag:     $TAG"
echo "Build time:      $BUILD_TIME"
echo "Dirty package:   $DIRTY"
echo ""

echo "[1/4] Backing up production database..."
if ! docker ps --format '{{.Names}}' | grep -qx "$POSTGRES_CONTAINER"; then
  echo "$POSTGRES_CONTAINER is not running. Deployment is refused because no production backup can be made."
  exit 1
fi

mkdir -p "$BACKUP_DIR"
{
  echo "snapshot_at=$(date -Iseconds)"
  docker exec "$POSTGRES_CONTAINER" psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Atc "SELECT 'users=' || count(*) || ', max_created_at=' || COALESCE(max(created_at)::text, 'null') FROM users;"
  docker exec "$POSTGRES_CONTAINER" psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Atc "SELECT 'tasks=' || count(*) || ', max_created_at=' || COALESCE(max(created_at)::text, 'null') FROM tasks;"
  docker exec "$POSTGRES_CONTAINER" psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Atc "SELECT 'audit_logs=' || count(*) || ', max_created_at=' || COALESCE(max(created_at)::text, 'null') FROM audit_logs;"
} > "$BACKUP_DIR/$SNAPSHOT_FILE"
cat "$BACKUP_DIR/$SNAPSHOT_FILE"

docker exec "$POSTGRES_CONTAINER" pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -F c -f "/tmp/$BACKUP_FILE"
docker cp "$POSTGRES_CONTAINER:/tmp/$BACKUP_FILE" "$BACKUP_DIR/$BACKUP_FILE"
if [ ! -s "$BACKUP_DIR/$BACKUP_FILE" ]; then
  echo "Database backup file is empty: $BACKUP_DIR/$BACKUP_FILE"
  exit 1
fi
docker cp "$BACKUP_DIR/$BACKUP_FILE" "$POSTGRES_CONTAINER:/tmp/verify_$BACKUP_FILE"
docker exec "$POSTGRES_CONTAINER" pg_restore --list "/tmp/verify_$BACKUP_FILE" >/dev/null
docker exec "$POSTGRES_CONTAINER" rm -f "/tmp/verify_$BACKUP_FILE"
docker exec "$POSTGRES_CONTAINER" rm -f "/tmp/$BACKUP_FILE"
echo "Database backup completed: $BACKUP_DIR/$BACKUP_FILE"
echo "Production snapshot saved: $BACKUP_DIR/$SNAPSHOT_FILE"

echo "[2/4] Installing release files..."
SAFE_TAG="$(printf '%s' "$TAG" | tr -c 'A-Za-z0-9._-' '-')"
RELEASE_NAME="${SAFE_TAG}-${BACKUP_TS}"
TARGET_RELEASE="$RELEASES_DIR/$RELEASE_NAME"

mkdir -p "$RELEASES_DIR"
rm -rf "$TARGET_RELEASE"
mkdir -p "$TARGET_RELEASE"
cp -a "$PACKAGE_RELEASE_DIR/." "$TARGET_RELEASE/"
cp "$RELEASE_FILE" "$TARGET_RELEASE/RELEASE.txt"

ln -sfn "$TARGET_RELEASE" "$CURRENT_LINK"
echo "Current release: $TARGET_RELEASE"

echo "[3/4] Starting runtime containers..."
docker compose up -d --no-deps --force-recreate backend frontend
echo "Runtime containers recreated"

echo "[4/4] Production verification skipped by project rule."

echo ""
echo "===== Deployment completed ====="
echo "URL: https://todo.5vvvl.top"
echo "Release: version=$VERSION commit=$COMMIT tag=$TAG"
echo ""
echo "Logs:     docker compose logs -f backend frontend"
echo "Status:   docker compose ps"
echo "Rollback: ln -sfn $RELEASES_DIR/<previous-release> current && docker compose up -d --no-deps --force-recreate backend frontend"
