-- v3.5 升级脚本
-- 在已有 v3.4 数据库上执行（todo_db 和 todo_db_dev 都要跑一次）

-- 1. 禁用账户：users 表添加 enabled 字段（若已存在会报 1060 错误，忽略即可）
ALTER TABLE users ADD COLUMN enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '账户是否启用';

-- 2. 邀请码表
CREATE TABLE IF NOT EXISTS invite_codes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(32)  NOT NULL UNIQUE,
    created_by  BIGINT       NOT NULL COMMENT '创建者 user_id',
    used_by     BIGINT       COMMENT '使用者 user_id',
    expires_at  DATETIME     COMMENT '过期时间（NULL=永不过期）',
    used_at     DATETIME     COMMENT '使用时间',
    created_at  DATETIME     NOT NULL,
    INDEX idx_code (code),
    INDEX idx_created_by (created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 审计日志表
CREATE TABLE IF NOT EXISTS audit_logs (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT       COMMENT '操作者 user_id（登录失败时可为空）',
    username     VARCHAR(50)  COMMENT '操作者用户名快照',
    action       VARCHAR(50)  NOT NULL COMMENT '操作类型，如 LOGIN / REGISTER / TASK_CREATE',
    entity_type  VARCHAR(50)  COMMENT '操作对象类型，如 TASK / USER',
    entity_id    BIGINT       COMMENT '操作对象 ID',
    detail       TEXT         COMMENT 'JSON 格式附加信息',
    ip           VARCHAR(45)  COMMENT '客户端 IP',
    created_at   DATETIME     NOT NULL,
    INDEX idx_user_id   (user_id),
    INDEX idx_action    (action),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'v3.5 upgrade done' AS status;
