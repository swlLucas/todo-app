-- upgrade-v4.x-combined.sql: 微信绑定表 + app_type 列
CREATE TABLE IF NOT EXISTS user_wechat_bindings (
    id          BIGSERIAL    PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    openid      VARCHAR(128) NOT NULL,
    app_type    VARCHAR(20)  NOT NULL DEFAULT 'miniprogram',
    unionid     VARCHAR(128),
    nickname    VARCHAR(100),
    avatar_url  VARCHAR(500),
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    UNIQUE(openid, app_type)
);
CREATE INDEX IF NOT EXISTS idx_wx_bind_user ON user_wechat_bindings (user_id);
CREATE INDEX IF NOT EXISTS idx_wx_bind_openid ON user_wechat_bindings (openid);

CREATE TABLE IF NOT EXISTS user_wechat_subscriptions (
    id          BIGSERIAL    PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    template_id VARCHAR(100) NOT NULL,
    subscribed  BOOLEAN      NOT NULL DEFAULT true,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    UNIQUE(user_id, template_id)
);
CREATE INDEX IF NOT EXISTS idx_wx_subs_user ON user_wechat_subscriptions (user_id);
