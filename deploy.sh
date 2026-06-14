#!/bin/bash
set -e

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

if git rev-parse --git-dir >/dev/null 2>&1; then
  VERSION=$(git describe --tags --abbrev=0 2>/dev/null || echo "no tags")
  echo "Current version: $VERSION"
  echo ""
fi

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
if command -v pg_restore >/dev/null 2>&1; then
  pg_restore --list "$BACKUP_DIR/$BACKUP_FILE" >/dev/null
else
  docker cp "$BACKUP_DIR/$BACKUP_FILE" "$POSTGRES_CONTAINER:/tmp/verify_$BACKUP_FILE"
  docker exec "$POSTGRES_CONTAINER" pg_restore --list "/tmp/verify_$BACKUP_FILE" >/dev/null
  docker exec "$POSTGRES_CONTAINER" rm -f "/tmp/verify_$BACKUP_FILE"
fi
docker exec "$POSTGRES_CONTAINER" rm -f "/tmp/$BACKUP_FILE"
echo "Database backup completed: $BACKUP_DIR/$BACKUP_FILE"
echo "Production snapshot saved: $BACKUP_DIR/$SNAPSHOT_FILE"

echo "[2/4] Building backend image..."
docker build -t todo-backend:latest ./todo-backend
echo "Backend image built"

echo "[3/4] Building frontend image..."
docker build -t todo-frontend:latest ./todo-vue
echo "Frontend image built"

echo "[4/4] Starting services..."
docker compose down --remove-orphans 2>/dev/null || true
docker compose up -d
echo "Services started"

echo ""
echo "===== Deployment completed ====="
echo "URL: https://todo.5vvvl.top"
echo ""
echo "Logs:    docker compose logs -f"
echo "Status:  docker compose ps"
echo "Stop:    docker compose down"
