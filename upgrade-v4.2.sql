-- upgrade-v4.4.sql: task reminder fields and due reminder index

ALTER TABLE tasks
    ADD COLUMN IF NOT EXISTS remind_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS reminded_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS reminder_enabled BOOLEAN NOT NULL DEFAULT false;

CREATE INDEX IF NOT EXISTS idx_tasks_due_reminders
    ON tasks (remind_at)
    WHERE reminder_enabled = true
      AND reminded_at IS NULL
      AND done = false
      AND deleted = 0;
