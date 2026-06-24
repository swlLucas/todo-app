-- v5.3: per-user random pick pool.

CREATE TABLE IF NOT EXISTS random_pick_items (
    id         BIGSERIAL    PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    code       VARCHAR(50)  NOT NULL,
    picked     BOOLEAN      NOT NULL DEFAULT false,
    created_at TIMESTAMP    NOT NULL,
    updated_at TIMESTAMP    NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_random_pick_items_user_code
    ON random_pick_items (user_id, code);

CREATE INDEX IF NOT EXISTS idx_random_pick_items_user_picked
    ON random_pick_items (user_id, picked);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_random_pick_items_user') THEN
        ALTER TABLE random_pick_items ADD CONSTRAINT fk_random_pick_items_user
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT VALID;
    END IF;
END $$;
