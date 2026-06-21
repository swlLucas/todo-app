#!/bin/bash
set -euo pipefail

echo "===== Todo App deploy ====="
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

BACKUP_DIR="$SCRIPT_DIR/backups/postgres"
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

echo "Release version: $VERSION"
echo "Release commit:  $COMMIT"
echo "Release tag:     $TAG"
echo "Build time:      $BUILD_TIME"
echo "Dirty package:   $DIRTY"
echo ""

shopt -s nullglob
backend_jars=(todo-backend/target/todo-backend-*.jar)
shopt -u nullglob
if [ ${#backend_jars[@]} -eq 0 ]; then
  echo "Backend jar not found. Build it first:"
  echo "  cd todo-backend && mvn clean package -DskipTests"
  exit 1
fi

if [ ! -d todo-vue/dist ]; then
  echo "Frontend dist not found. Build it first:"
  echo "  cd todo-vue && npm run build"
  exit 1
fi

echo "[1/5] Backing up production database..."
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

echo "[2/5] Building backend image..."
docker build -t todo-backend:latest ./todo-backend
echo "Backend image built"

echo "[3/5] Building frontend image..."
docker build -t todo-frontend:latest ./todo-vue
echo "Frontend image built"

echo "[4/5] Starting services..."
docker compose down --remove-orphans 2>/dev/null || true
docker compose up -d
echo "Services started"

echo "[5/5] Verifying local health metadata..."
for i in $(seq 1 30); do
  if HEALTH="$(curl -fsS http://127.0.0.1:3000/api/health 2>/dev/null)"; then
    break
  fi
  sleep 2
done

if [ -z "${HEALTH:-}" ]; then
  echo "Health check did not respond after deployment."
  exit 1
fi

echo "$HEALTH" | grep -q "\"version\":\"$VERSION\"" || {
  echo "Health version mismatch. Expected $VERSION"
  echo "$HEALTH"
  exit 1
}
echo "$HEALTH" | grep -q "\"commit\":\"$COMMIT\"" || {
  echo "Health commit mismatch. Expected $COMMIT"
  echo "$HEALTH"
  exit 1
}
echo "$HEALTH" | grep -q "\"tag\":\"$TAG\"" || {
  echo "Health tag mismatch. Expected $TAG"
  echo "$HEALTH"
  exit 1
}

echo ""
echo "===== Deployment completed ====="
echo "URL: https://todo.5vvvl.top"
echo "Release: version=$VERSION commit=$COMMIT tag=$TAG"
echo ""
echo "Logs:    docker compose logs -f"
echo "Status:  docker compose ps"
echo "Stop:    docker compose down"
