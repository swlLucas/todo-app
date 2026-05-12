-- upgrade-v4.3.sql: WeChat Official Account (公众号) 支持
-- 为 user_wechat_bindings 增加 app_type 字段，区分小程序和公众号绑定

ALTER TABLE user_wechat_bindings
    ADD COLUMN IF NOT EXISTS app_type VARCHAR(20) DEFAULT 'miniprogram';

COMMENT ON COLUMN user_wechat_bindings.app_type IS '绑定来源：miniprogram（小程序）、mp（公众号）';

-- 重建 unique index（如果存在旧的 openid 唯一约束，需先删除）
-- CREATE UNIQUE INDEX IF NOT EXISTS idx_wechat_bindings_openid_type ON user_wechat_bindings (openid, app_type);
