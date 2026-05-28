-- ============================================================================
-- v5.0 — 接入独立 auth-server (RS256 + JWKS)
-- 在 todo_db / todo_db_dev 执行；前置：auth/migration/01_merge_users.sql 已完成
-- 本脚本不删 users 表（WeChat OAuth 仍会写它）；只补 mapping 表 + 注释列。
-- ============================================================================

-- 1) 平移映射（todo 的 user.id 与 auth.ac_user.id 一致；mapping 仅作 1:1 记录）
CREATE TABLE IF NOT EXISTS auth_user_id_mapping (
    old_user_id   BIGINT PRIMARY KEY,
    auth_user_id  BIGINT NOT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO auth_user_id_mapping (old_user_id, auth_user_id)
SELECT id, id FROM users
ON CONFLICT DO NOTHING;

-- 2) users 表保留为 WeChat 绑定与 username/avatar 的本地 projection
--    新增 auth_user_id 显式列（= id），便于未来从 id 解耦
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS auth_user_id BIGINT;

UPDATE users SET auth_user_id = id WHERE auth_user_id IS NULL;

ALTER TABLE users
    ALTER COLUMN auth_user_id SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS idx_users_auth_user_id ON users(auth_user_id);

-- 3) password 列保留但放宽 NOT NULL（auth-server 接管常规登录后，纯 WeChat 用户不再有本地密码）
ALTER TABLE users ALTER COLUMN password DROP NOT NULL;

-- 4) 邀请码表保留（暂未迁移到 auth-server），后续 P1 再下线
