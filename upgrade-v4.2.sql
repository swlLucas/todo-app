-- WeChat Mini Program support (v4.2)
-- 微信小程序账号绑定与消息订阅

CREATE TABLE IF NOT EXISTS user_wechat_bindings (
    id          BIGSERIAL    PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    openid      VARCHAR(128) NOT NULL UNIQUE,
    unionid     VARCHAR(128),
    nickname    VARCHAR(100),
    avatar_url  VARCHAR(500),
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_wechat_bindings_user_id ON user_wechat_bindings (user_id);
CREATE INDEX IF NOT EXISTS idx_wechat_bindings_openid  ON user_wechat_bindings (openid);

CREATE TABLE IF NOT EXISTS user_wechat_subscriptions (
    id          BIGSERIAL    PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    template_id VARCHAR(100) NOT NULL,
    subscribed  BOOLEAN      NOT NULL DEFAULT true,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL,
    UNIQUE(user_id, template_id)
);

CREATE INDEX IF NOT EXISTS idx_wechat_subs_user_id ON user_wechat_subscriptions (user_id);
