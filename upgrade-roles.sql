-- 升级：users 表添加 role 字段
ALTER TABLE users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'guest';

-- 将指定用户设为管理员（按需修改用户名）
-- UPDATE users SET role = 'admin' WHERE username = 'admin';
