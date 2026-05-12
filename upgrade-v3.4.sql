-- v3.4 升级脚本
-- 在已有 v3.3 数据库上执行（todo_db 和 todo_db_dev 都要跑一次）

CREATE TABLE IF NOT EXISTS task_templates (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT        NOT NULL,
    name             VARCHAR(100)  NOT NULL,
    text             VARCHAR(500)  NOT NULL,
    is_sports        TINYINT(1)    NOT NULL DEFAULT 0,
    calories         INT,
    duration         INT,
    recurrence_type  VARCHAR(20)   NOT NULL DEFAULT 'daily',
    weekdays         VARCHAR(50),
    day_of_month     INT,
    created_at       DATETIME      NOT NULL,
    updated_at       DATETIME      NOT NULL,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'v3.4 upgrade done' AS status;
