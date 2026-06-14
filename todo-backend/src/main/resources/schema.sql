-- PostgreSQL 初始建表（首次部署执行）
-- 需先在 PostgreSQL 中手动创建数据库：
--   CREATE DATABASE todo_db;
--   CREATE DATABASE todo_db_dev;

-- 全文搜索：启用 pg_trgm 扩展（支持 ILIKE 走 GIN 索引）
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE IF NOT EXISTS users (
    id         BIGSERIAL    PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    email      VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(100) NOT NULL,
    avatar_url VARCHAR(200),
    role       VARCHAR(20)  NOT NULL DEFAULT 'user',
    enabled    BOOLEAN      NOT NULL DEFAULT true,
    created_at TIMESTAMP    NOT NULL,
    updated_at TIMESTAMP    NOT NULL
);

CREATE TABLE IF NOT EXISTS tasks (
    id         BIGSERIAL    PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    text       VARCHAR(500) NOT NULL,
    done       BOOLEAN      NOT NULL DEFAULT false,
    task_date  DATE,
    anime_id   BIGINT,
    is_sports  BOOLEAN      NOT NULL DEFAULT false,
    sport_type VARCHAR(30),
    calories   INT,
    duration   INT,
    ice_cream  INT,
    priority   VARCHAR(20)  NOT NULL DEFAULT 'medium',
    sort_order INT          NOT NULL DEFAULT 0,
    remind_at  TIMESTAMP,
    reminded_at TIMESTAMP,
    reminder_enabled BOOLEAN NOT NULL DEFAULT false,
    deleted    SMALLINT     NOT NULL DEFAULT 0,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP    NOT NULL,
    updated_at TIMESTAMP    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_tasks_user_id   ON tasks (user_id);
CREATE INDEX IF NOT EXISTS idx_tasks_user_done ON tasks (user_id, done);
CREATE INDEX IF NOT EXISTS idx_tasks_deleted   ON tasks (deleted);
-- 部分索引：只索引未删除数据，体积小、查询更快
CREATE INDEX IF NOT EXISTS idx_tasks_active    ON tasks (user_id, task_date DESC) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_tasks_order     ON tasks (user_id, task_date DESC, sort_order ASC) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_tasks_due_reminders ON tasks (remind_at) WHERE reminder_enabled = true AND reminded_at IS NULL AND done = false AND deleted = 0;
-- GIN 索引：支持 ILIKE 全文搜索走索引（pg_trgm）
CREATE INDEX IF NOT EXISTS idx_tasks_text_trgm ON tasks USING GIN (text gin_trgm_ops);

CREATE TABLE IF NOT EXISTS task_images (
    id         BIGSERIAL    PRIMARY KEY,
    task_id    BIGINT       NOT NULL,
    url        VARCHAR(500) NOT NULL,
    filename   VARCHAR(200),
    size       BIGINT,
    sort_order INT          DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_task_images_task_id ON task_images (task_id);

CREATE TABLE IF NOT EXISTS task_links (
    id         BIGSERIAL    PRIMARY KEY,
    task_id    BIGINT       NOT NULL,
    url        VARCHAR(500) NOT NULL,
    title      VARCHAR(200),
    sort_order INT          DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_task_links_task_id ON task_links (task_id);

CREATE TABLE IF NOT EXISTS file_objects (
    id           BIGSERIAL    PRIMARY KEY,
    user_id      BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    object_key   VARCHAR(500) NOT NULL,
    url          VARCHAR(500) NOT NULL,
    filename     VARCHAR(200),
    size         BIGINT,
    content_type VARCHAR(100),
    created_at   TIMESTAMP    NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_file_objects_url ON file_objects (url);
CREATE INDEX IF NOT EXISTS idx_file_objects_user_id ON file_objects (user_id);

CREATE TABLE IF NOT EXISTS sub_tasks (
    id         BIGSERIAL    PRIMARY KEY,
    task_id    BIGINT       NOT NULL,
    text       VARCHAR(300) NOT NULL,
    done       BOOLEAN      NOT NULL DEFAULT false,
    sort_order INT          DEFAULT 0,
    created_at TIMESTAMP    NOT NULL,
    updated_at TIMESTAMP    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_sub_tasks_task_id ON sub_tasks (task_id);

CREATE TABLE IF NOT EXISTS tags (
    id         BIGSERIAL    PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    name       VARCHAR(50)  NOT NULL,
    color      VARCHAR(20)  NOT NULL DEFAULT '#6c757d',
    created_at TIMESTAMP    NOT NULL,
    updated_at TIMESTAMP    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_tags_user_id ON tags (user_id);

CREATE TABLE IF NOT EXISTS task_tags (
    task_id BIGINT NOT NULL,
    tag_id  BIGINT NOT NULL,
    PRIMARY KEY (task_id, tag_id)
);

CREATE TABLE IF NOT EXISTS task_templates (
    id              BIGSERIAL     PRIMARY KEY,
    user_id         BIGINT        NOT NULL,
    name            VARCHAR(100)  NOT NULL,
    text            VARCHAR(500)  NOT NULL,
    is_sports       BOOLEAN       NOT NULL DEFAULT false,
    sport_type      VARCHAR(30),
    calories        INT,
    duration        INT,
    recurrence_type VARCHAR(20)   NOT NULL DEFAULT 'daily',
    weekdays        VARCHAR(50),
    day_of_month    INT,
    created_at      TIMESTAMP     NOT NULL,
    updated_at      TIMESTAMP     NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_task_templates_user_id ON task_templates (user_id);

CREATE TABLE IF NOT EXISTS animes (
    id              BIGSERIAL     PRIMARY KEY,
    user_id         BIGINT        NOT NULL,
    name            VARCHAR(200)  NOT NULL,
    cover_url       VARCHAR(500),
    site_url        VARCHAR(500),
    weekday         INT,
    current_ep      INT           DEFAULT 0,
    total_ep        INT,
    status          VARCHAR(20)   NOT NULL DEFAULT 'plan',
    remark          VARCHAR(1000),
    bgm_subject_id  BIGINT,
    deleted         SMALLINT      NOT NULL DEFAULT 0,
    created_at      TIMESTAMP     NOT NULL,
    updated_at      TIMESTAMP     NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_animes_user_id ON animes (user_id);

CREATE TABLE IF NOT EXISTS invite_codes (
    id         BIGSERIAL    PRIMARY KEY,
    code       VARCHAR(50)  NOT NULL UNIQUE,
    created_by BIGINT       NOT NULL,
    used_by    BIGINT,
    used_at    TIMESTAMP,
    expires_at TIMESTAMP,
    created_at TIMESTAMP    NOT NULL,
    updated_at TIMESTAMP    NOT NULL
);

CREATE TABLE IF NOT EXISTS notifications (
    id         BIGSERIAL    PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    type       VARCHAR(50)  NOT NULL,
    title      VARCHAR(200) NOT NULL,
    content    VARCHAR(500),
    task_id    BIGINT,
    is_read    BOOLEAN      NOT NULL DEFAULT false,
    created_at TIMESTAMP    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_notifications_user_id ON notifications (user_id, is_read);

CREATE TABLE IF NOT EXISTS audit_logs (
    id          BIGSERIAL     PRIMARY KEY,
    user_id     BIGINT,
    username    VARCHAR(50),
    action      VARCHAR(100)  NOT NULL,
    target_type VARCHAR(50),
    target_id   BIGINT,
    detail      VARCHAR(500),
    ip          VARCHAR(50),
    created_at  TIMESTAMP     NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_audit_logs_user_id    ON audit_logs (user_id);
CREATE INDEX IF NOT EXISTS idx_audit_logs_created_at ON audit_logs (created_at DESC);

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

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_tasks_user') THEN
        ALTER TABLE tasks ADD CONSTRAINT fk_tasks_user
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_task_images_task') THEN
        ALTER TABLE task_images ADD CONSTRAINT fk_task_images_task
            FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_task_links_task') THEN
        ALTER TABLE task_links ADD CONSTRAINT fk_task_links_task
            FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_sub_tasks_task') THEN
        ALTER TABLE sub_tasks ADD CONSTRAINT fk_sub_tasks_task
            FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_tags_user') THEN
        ALTER TABLE tags ADD CONSTRAINT fk_tags_user
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_task_tags_task') THEN
        ALTER TABLE task_tags ADD CONSTRAINT fk_task_tags_task
            FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_task_tags_tag') THEN
        ALTER TABLE task_tags ADD CONSTRAINT fk_task_tags_tag
            FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_task_templates_user') THEN
        ALTER TABLE task_templates ADD CONSTRAINT fk_task_templates_user
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_animes_user') THEN
        ALTER TABLE animes ADD CONSTRAINT fk_animes_user
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_notifications_user') THEN
        ALTER TABLE notifications ADD CONSTRAINT fk_notifications_user
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_notifications_task') THEN
        ALTER TABLE notifications ADD CONSTRAINT fk_notifications_task
            FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE SET NULL NOT VALID;
    END IF;
END $$;
