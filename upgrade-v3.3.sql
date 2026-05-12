-- v3.3 升级脚本
-- 在已有 v3.2 数据库上执行（todo_db 和 todo_db_dev 都要跑一次）

-- 番剧增强：Bangumi subject id
ALTER TABLE animes ADD COLUMN bgm_subject_id BIGINT DEFAULT NULL COMMENT 'Bangumi subject ID';

-- 用户体验：标签 + 任务-标签关联
CREATE TABLE IF NOT EXISTS tags (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    name        VARCHAR(50)  NOT NULL,
    color       VARCHAR(20)  NOT NULL DEFAULT 'gray',
    created_at  DATETIME     NOT NULL,
    updated_at  DATETIME     NOT NULL,
    UNIQUE KEY uk_user_name (user_id, name),
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS task_tags (
    task_id     BIGINT       NOT NULL,
    tag_id      BIGINT       NOT NULL,
    PRIMARY KEY (task_id, tag_id),
    INDEX idx_tag (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'v3.3 upgrade done' AS status;
