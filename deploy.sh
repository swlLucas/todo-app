#!/bin/bash
set -e

echo "===== Todo App 部署脚本 ====="
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

BACKUP_DIR="$SCRIPT_DIR/backups/postgres"
BACKUP_TS="$(date +%Y%m%d_%H%M%S)"
BACKUP_FILE="todo_db_${BACKUP_TS}.backup"
POSTGRES_CONTAINER="todo-postgres"
POSTGRES_DB="todo_db"
POSTGRES_USER="${DB_USERNAME:-postgres}"

# 显示版本信息
if git rev-parse --git-dir > /dev/null 2>&1; then
  VERSION=$(git describe --tags --abbrev=0 2>/dev/null || echo "no tags")
  echo "当前版本: $VERSION"
  echo ""
fi

# 检查构建产物是否存在
shopt -s nullglob
backend_jars=(todo-backend/target/todo-backend-*.jar)
shopt -u nullglob
if [ ${#backend_jars[@]} -eq 0 ]; then
  echo "✗ 未找到后端 jar，请先在本地执行："
  echo "    cd todo-backend && mvn clean package -DskipTests"
  exit 1
fi

if [ ! -d todo-vue/dist ]; then
  echo "✗ 未找到前端 dist，请先在本地执行："
  echo "    cd todo-vue && npm run build"
  exit 1
fi

echo "[1/4] 备份生产数据库..."
if ! docker ps --format '{{.Names}}' | grep -qx "$POSTGRES_CONTAINER"; then
  echo "✗ 未找到正在运行的 $POSTGRES_CONTAINER，拒绝部署以避免无备份上线"
  echo "  请先确认线上 PostgreSQL 状态，或手动完成数据库备份后再部署。"
  exit 1
fi
mkdir -p "$BACKUP_DIR"
docker exec "$POSTGRES_CONTAINER" pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -F c -f "/tmp/$BACKUP_FILE"
docker cp "$POSTGRES_CONTAINER:/tmp/$BACKUP_FILE" "$BACKUP_DIR/$BACKUP_FILE"
docker exec "$POSTGRES_CONTAINER" rm -f "/tmp/$BACKUP_FILE"
echo "✓ 数据库备份完成: $BACKUP_DIR/$BACKUP_FILE"

echo "[2/4] 构建后端镜像..."
docker build -t todo-backend:latest ./todo-backend
echo "✓ 后端镜像构建完成"

echo "[3/4] 构建前端镜像..."
docker build -t todo-frontend:latest ./todo-vue
echo "✓ 前端镜像构建完成"

echo "[4/4] 启动所有服务..."
docker compose down --remove-orphans 2>/dev/null || true
docker compose up -d
echo "✓ 服务启动完成"

echo ""
echo "===== 部署完成 ====="
echo "访问地址: http://115.190.233.2:3000"
echo ""
echo "查看日志:  docker compose logs -f"
echo "查看状态:  docker compose ps"
echo "停止服务:  docker compose down"
