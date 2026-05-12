-- ============================================================
-- upgrade-v3.8.sql — 全文搜索基础设施
-- 功能：
--   1. 启用 pg_trgm 扩展（模糊搜索 + 索引加速）
--   2. 添加 search_vector tsvector 列（全文搜索向量）
--   3. 添加 GIN 索引（search_vector  + text 三元组）
--   4. 创建自动更新 trigger（INSERT / UPDATE text 时同步）
--   5. 回填已有数据的 search_vector
-- ============================================================

-- 1. 启用 pg_trgm 扩展（需要 PostgreSQL 9.6+，通常已内置）
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- 2. 添加 search_vector 列
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS search_vector tsvector;

-- 3. 创建索引
--    3a. GIN 索引用于全文搜索（tsvector @@ tsquery）
CREATE INDEX IF NOT EXISTS idx_tasks_search_vector
    ON tasks USING gin (search_vector);

--    3b. GIN 三元组索引用于快速 ILIKE（%keyword%）
CREATE INDEX IF NOT EXISTS idx_tasks_text_trgm
    ON tasks USING gin (text gin_trgm_ops);

-- 4. 创建 trigger 函数：自动维护 search_vector
--    使用 simple 配置（按空格/标点分词，不做词干化），
--    配合 ILIKE + trigram 索引覆盖中文搜索场景
CREATE OR REPLACE FUNCTION tasks_search_vector_update()
RETURNS trigger AS $$
BEGIN
    NEW.search_vector := to_tsvector('simple', COALESCE(NEW.text, ''));
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 5. 绑定 trigger：INSERT 或 UPDATE text 时触发
DROP TRIGGER IF EXISTS trg_tasks_search_vector ON tasks;
CREATE TRIGGER trg_tasks_search_vector
    BEFORE INSERT OR UPDATE OF text ON tasks
    FOR EACH ROW
    EXECUTE FUNCTION tasks_search_vector_update();

-- 6. 回填：为所有已存在的任务生成 search_vector
UPDATE tasks
SET search_vector = to_tsvector('simple', COALESCE(text, ''))
WHERE search_vector IS NULL;

-- 完成
