#!/bin/bash
set -e

echo "===== Todo App 部署脚本 ====="
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

# 显示版本信息
if git rev-parse --git-dir > /dev/null 2>&1; then
  VERSION=$(git describe --tags --abbrev=0 2>/dev/null || echo "no tags")
  echo "当前版本: $VERSION"
  echo ""
fi

# 检查构建产物是否存在
if [ ! -f todo-backend/target/todo-backend-*.jar ]; then
  echo "✗ 未找到后端 jar，请先在本地执行："
  echo "    cd todo-backend && mvn clean package -DskipTests"
  exit 1
fi

if [ ! -d todo-vue/dist ]; then
  echo "✗ 未找到前端 dist，请先在本地执行："
  echo "    cd todo-vue && npm run build"
  exit 1
fi

echo "[1/3] 构建后端镜像..."
docker build -t todo-backend:latest ./todo-backend
echo "✓ 后端镜像构建完成"

echo "[2/3] 构建前端镜像..."
docker build -t todo-frontend:latest ./todo-vue
echo "✓ 前端镜像构建完成"

echo "[3/3] 启动所有服务..."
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
