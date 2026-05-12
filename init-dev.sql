-- 在生产 MySQL 上创建独立开发库 todo_db_dev
-- 在 Navicat 连到 115.190.233.2 后整段执行即可
-- 与生产库 todo_db 完全隔离，仅共用 MySQL 实例

CREATE DATABASE IF NOT EXISTS todo_db_dev DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE todo_db_dev;

CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    avatar_url  VARCHAR(500),
    role        VARCHAR(20)  NOT NULL DEFAULT 'guest',
    created_at  DATETIME     NOT NULL,
    updated_at  DATETIME     NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tasks (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    text        TEXT         NOT NULL,
    done        TINYINT(1)   NOT NULL DEFAULT 0,
    task_date   DATE,
    anime_id    BIGINT       DEFAULT NULL,
    ice_cream   INT          DEFAULT NULL,
    is_sports   TINYINT(1)   NOT NULL DEFAULT 0,
    calories    INT          DEFAULT NULL,
    duration    INT          DEFAULT NULL COMMENT '任务耗时（分钟）',
    deleted     TINYINT(1)   NOT NULL DEFAULT 0,
    deleted_at  DATETIME,
    created_at  DATETIME     NOT NULL,
    updated_at  DATETIME     NOT NULL,
    INDEX idx_user_date (user_id, task_date),
    INDEX idx_deleted (deleted),
    INDEX idx_anime_id (anime_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS task_images (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id     BIGINT       NOT NULL,
    url         VARCHAR(500) NOT NULL,
    filename    VARCHAR(255),
    size        BIGINT,
    sort_order  INT          NOT NULL DEFAULT 0,
    INDEX idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS task_links (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id     BIGINT       NOT NULL,
    url         VARCHAR(500) NOT NULL,
    title       VARCHAR(200),
    sort_order  INT          NOT NULL DEFAULT 0,
    INDEX idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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

CREATE TABLE IF NOT EXISTS animes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    cover_url   VARCHAR(500),
    site_url    VARCHAR(500),
    weekday     TINYINT,
    current_ep  INT          NOT NULL DEFAULT 0,
    total_ep    INT,
    status      VARCHAR(20)  NOT NULL DEFAULT 'watching',
    remark      VARCHAR(200),
    bgm_subject_id BIGINT    DEFAULT NULL COMMENT 'Bangumi subject ID',
    deleted     TINYINT(1)   NOT NULL DEFAULT 0,
    created_at  DATETIME     NOT NULL,
    updated_at  DATETIME     NOT NULL,
    INDEX idx_user_weekday (user_id, weekday),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'todo_db_dev ready' AS status;
