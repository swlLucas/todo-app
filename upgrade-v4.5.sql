-- v4.5 sports category support.

ALTER TABLE tasks
    ADD COLUMN IF NOT EXISTS sport_type VARCHAR(30);

ALTER TABLE task_templates
    ADD COLUMN IF NOT EXISTS sport_type VARCHAR(30);
