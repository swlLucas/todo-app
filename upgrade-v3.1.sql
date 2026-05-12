-- v3.1 数据库升级脚本
-- 在已有 v3.0 数据库上执行
-- 注意：MySQL 8.0 不支持 ALTER TABLE ADD COLUMN IF NOT EXISTS（MariaDB 才支持）
-- 如果列已存在会报 1060 错误，可忽略

ALTER TABLE tasks ADD COLUMN duration INT DEFAULT NULL COMMENT '任务耗时（分钟）';

SELECT 'v3.1 upgrade done' AS status;
