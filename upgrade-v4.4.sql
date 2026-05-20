-- v4.4 P1 improvements: task priority, manual ordering, and trash purge support.

ALTER TABLE tasks
    ADD COLUMN IF NOT EXISTS priority VARCHAR(20) NOT NULL DEFAULT 'medium';

ALTER TABLE tasks
    ADD COLUMN IF NOT EXISTS sort_order INT NOT NULL DEFAULT 0;

CREATE INDEX IF NOT EXISTS idx_tasks_order
    ON tasks (user_id, task_date DESC, sort_order ASC)
    WHERE deleted = 0;

CREATE INDEX IF NOT EXISTS idx_tasks_trash
    ON tasks (deleted_at)
    WHERE deleted = 1;
