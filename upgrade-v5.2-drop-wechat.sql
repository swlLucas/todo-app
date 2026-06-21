-- v5.2: remove retired WeChat integration.
-- Run an emergency backup before applying in production.

-- Soft-disable WeChat auto-created zombie users before dropping the binding table.
UPDATE users
SET enabled = false
WHERE (enabled IS NULL OR enabled = true)
  AND email IS NULL
  AND username LIKE 'wx\_%'
  AND id IN (SELECT user_id FROM user_wechat_bindings);

DROP TABLE IF EXISTS user_wechat_subscriptions;
DROP TABLE IF EXISTS user_wechat_bindings;
