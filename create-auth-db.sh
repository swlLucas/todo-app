#!/bin/bash
# 在 postgres 容器初始化时创建 auth_db（仅首次启动时执行）
set -e
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
  SELECT 'CREATE DATABASE auth_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'auth_db')\gexec
EOSQL
