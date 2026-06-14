-- v5.1 security hardening: owned file records and safer relationship constraints.

CREATE TABLE IF NOT EXISTS file_objects (
    id           BIGSERIAL    PRIMARY KEY,
    user_id      BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    object_key   VARCHAR(500) NOT NULL,
    url          VARCHAR(500) NOT NULL,
    filename     VARCHAR(200),
    size         BIGINT,
    content_type VARCHAR(100),
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_file_objects_url ON file_objects (url);
CREATE INDEX IF NOT EXISTS idx_file_objects_user_id ON file_objects (user_id);

INSERT INTO file_objects (user_id, object_key, url, filename, size, content_type, created_at)
SELECT DISTINCT ON (i.url)
       t.user_id,
       COALESCE(substring(i.url from '(todo/uploads/.*)$'), substring(i.url from '(uploads/.*)$')) AS object_key,
       i.url,
       i.filename,
       i.size,
       NULL,
       CURRENT_TIMESTAMP
FROM task_images i
INNER JOIN tasks t ON t.id = i.task_id
WHERE i.url IS NOT NULL
  AND (i.url LIKE '%/todo/uploads/%' OR i.url LIKE '%/uploads/%')
  AND COALESCE(substring(i.url from '(todo/uploads/.*)$'), substring(i.url from '(uploads/.*)$')) IS NOT NULL
ON CONFLICT (url) DO NOTHING;

INSERT INTO file_objects (user_id, object_key, url, filename, size, content_type, created_at)
SELECT DISTINCT ON (avatar_url)
       id,
       COALESCE(substring(avatar_url from '(todo/uploads/.*)$'), substring(avatar_url from '(uploads/.*)$')) AS object_key,
       avatar_url,
       NULL,
       NULL,
       NULL,
       CURRENT_TIMESTAMP
FROM users
WHERE avatar_url IS NOT NULL
  AND (avatar_url LIKE '%/todo/uploads/%' OR avatar_url LIKE '%/uploads/%')
  AND COALESCE(substring(avatar_url from '(todo/uploads/.*)$'), substring(avatar_url from '(uploads/.*)$')) IS NOT NULL
ON CONFLICT (url) DO NOTHING;

INSERT INTO file_objects (user_id, object_key, url, filename, size, content_type, created_at)
SELECT DISTINCT ON (cover_url)
       user_id,
       COALESCE(substring(cover_url from '(todo/uploads/.*)$'), substring(cover_url from '(uploads/.*)$')) AS object_key,
       cover_url,
       NULL,
       NULL,
       NULL,
       CURRENT_TIMESTAMP
FROM animes
WHERE cover_url IS NOT NULL
  AND deleted = 0
  AND (cover_url LIKE '%/todo/uploads/%' OR cover_url LIKE '%/uploads/%')
  AND COALESCE(substring(cover_url from '(todo/uploads/.*)$'), substring(cover_url from '(uploads/.*)$')) IS NOT NULL
ON CONFLICT (url) DO NOTHING;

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
