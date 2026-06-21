# Spec：微信功能整体移除 + 删除废弃客户端

> 交付方 Claude → 执行方 Codex。状态：**已完成**。适用仓库：`toDo`（含工作区 `wxp_toDo`/`gzh_toDo` 目录删除）。
> 范围：后端微信代码/配置/DB、前端 todo-vue H5 微信 UI、两个废弃客户端目录、文档。涉及不可逆 DB 迁移与目录删除，按下文风险提示执行。

## 背景

公众号（MP）、`wxp_toDo` 小程序、`todo-vue` H5 微信入口三个客户端全部废弃，后端微信端点零消费方，整体移除微信功能。

- **保留不动**：`JwtUtil` / `JwtAuthFilter` / `issueTokens` / `SecurityConfig` legacy filter 链——本地账号密码链路依赖，与微信无关。
- **不做**：guest 降级 / 新角色（无微信登录则无测试用户）。
- 微信自动建号的僵尸用户（D1）按 **软禁用**（`enabled=false`，可逆）处理。

---

## §0 删除废弃客户端目录

```
d:\ClaudeCodeProject\wxp_toDo\      # 223M uni-app 小程序，不在 git 下 → 删前先 tar 归档到备份目录再 rm -rf
d:\ClaudeCodeProject\gzh_toDo\      # 2KB 空壳，直接删
```

> `wxp_toDo` 无 git 历史，删除不可恢复；若日后可能参考其小程序实现，先 `tar czf <备份目录>/wxp_toDo_archive.tar.gz wxp_toDo` 再删。

## §1 后端整文件删除（9 个）

```
controller/WechatCallbackController.java
service/WechatApiService.java
service/WechatCallbackService.java
dto/WechatDto.java
dto/WechatMpDto.java
entity/UserWechatBinding.java
entity/UserWechatSubscription.java
mapper/UserWechatBindingMapper.java
mapper/UserWechatSubscriptionMapper.java
```

## §2 后端编辑

- **AuthController.java**：删 `WechatDto`/`WechatMpDto` import；删全部 5 个微信端点（`wechat-login`/`wechat-mp-login`/`wechat-bind`/`wechat-unbind`/`wechat/binding-status`，第 77–111 行）。
- **AuthService.java**：删 import（`WechatDto`/`WechatMpDto`/`UserWechatBinding`/`UserWechatBindingMapper`）、字段（`wechatBindingMapper`/`wechatApiService`）、方法（`loginByWechat`/`loginByWechatMp`/`loginByWechatOpenid`/`bindWechat`/`unbindWechat`/`getBindingStatus`，271–448）。**保留** `issueTokens`/`register`/`login`/`refresh`/`logout`/密码方法/`requireLocalPasswordEnabled`。
- **ReminderConsumer.java**：删微信 import/字段（7–14、38–44）、第 60 行 `sendMpTemplateMessage(msg)` 调用及 `sendMpTemplateMessage`/`sendReminderToUser`/`reminderDateText`/`reminderContentText`（71–129）。**保留** `consume` 主体（通知保存 + SSE + `markReminderSent`）与 `safeTaskText`。
- **SecurityConfig.java**：permitAll 删 `/auth/wechat-login`、`/auth/wechat-mp-login`（58–59）、`/wechat/callback` GET/POST（61–63）。

## §3 配置

- **docker-compose.yml**：删 4 个 `WX_*`（83–86），含 `WX_MP_TOKEN` 的 `:?required`。
- **application.yml**：删整个 `wechat:` 块（112–118）。
- **application-prod.yml**：删整个 `wechat:` 块（95–97）。
- **.env / .env.example**：删 `WX_*` 段。

## §4 DB 迁移 `upgrade-v5.2-drop-wechat.sql`

> 顺序不可调：僵尸识别依赖 `user_wechat_bindings`，禁用必须先于 DROP。**执行前 emergency backup。**

```sql
-- 1) 软禁用微信自动建号的僵尸用户（三条件同时满足，排除"正式用户后来绑微信"——那类有 email）
UPDATE users
SET enabled = false
WHERE (enabled IS NULL OR enabled = true)
  AND email IS NULL
  AND username LIKE 'wx\_%'
  AND id IN (SELECT user_id FROM user_wechat_bindings);

-- 2) 删微信表
DROP TABLE IF EXISTS user_wechat_subscriptions;
DROP TABLE IF EXISTS user_wechat_bindings;
```

**schema.sql**：删 `user_wechat_bindings`、`user_wechat_subscriptions` 两张表 DDL + 索引（194–220）。

**prod 执行前先跑只读盘点核对命中行**：

```sql
SELECT id, username, role, enabled FROM users
WHERE email IS NULL AND username LIKE 'wx\_%'
  AND id IN (SELECT user_id FROM user_wechat_bindings) ORDER BY id;
```

> 软禁用即时生效：`UserAccessGuard.canAccess` 每请求校验 `enabled`，`enabled=false` 立刻拒访（即便持未过期 token）；`login` 亦对 disabled 抛错。误判可一句 `UPDATE ... SET enabled=true` 回滚。`audit_logs`/`invite_codes` 无外键，不受影响；僵尸账号任务保留但因无法登录而不可达。

## §5 前端 todo-vue（H5 微信全删）

- **LoginView.vue**：微信按钮块（40–60）、`isWeChat`/`wxAppId`（214）、`handleWechatLogin`/OAuth 回调（366–385）、`.wx-*` 样式（806+）。
- **SettingsView.vue**：微信绑定状态/绑定/解绑 UI。
- **api/auth.ts**：`loginByWechatMp`/`wechatBindingStatus`/`bindWechat`/`unbindWechat`（49–59）、`WechatBindingStatus` 类型 import。
- **http.ts**（96）、**stores/auth.ts**（30–56 `loginByWechatMp`）、**types/index.ts** 微信类型。
- **api/generated/\* + openapi.json**：不手改，后端改完跑 `OpenApiGenerator` → `npm run gen-api` 重生。
- **main.ts** 的 `Object.hasOwn` polyfill **保留**（通用）。

## §6 文档

**CLAUDE.md + AGENTS.md 一起改**：删"微信公众号集成"整节、技术栈/项目结构里的微信条目与 `wxp_toDo`/`gzh_toDo` 引用、`WX_*` 变量说明、功能概览首段的微信描述。

## 验证

1. `cd todo-backend && mvn clean package`（编译 + 测试过；删 AuthControllerTest 微信用例及对已删 bean 的 `@MockitoBean`，其余 Controller test 同清）。
2. `OpenApiGenerator` → `cd ../todo-vue && npm run gen-api && npx vue-tsc --noEmit`。
3. `npm run build` 通过。
4. 起服务：本地账号密码登录（dev）、`/auth/me`、任务 CRUD、提醒（站内通知 + SSE）正常；所有 `/auth/wechat*`、`/wechat/callback` 返回 404。
5. `grep -riE "wechat|微信|miniprogram|UserWechat" todo-backend/src todo-vue/src`（排除 generated）为空。
6. 迁移后 `SELECT count(*) FROM users WHERE enabled=false AND username LIKE 'wx\_%'` 等于盘点数；两张微信表已不存在；`wxp_toDo`/`gzh_toDo` 目录已删（或归档后删）。

---

## 附录：D1 硬删 purge 版（备选，未采用）

如改为彻底清除僵尸用户及其数据（不可逆，且会留 OSS 孤儿对象），用以下迁移**替换** §4，并配套 OSS 对象清理；当前交付**采用软禁用版**，本附录仅备查。

```sql
BEGIN;
CREATE TEMP TABLE _zombie_uids ON COMMIT DROP AS
SELECT id FROM users
WHERE email IS NULL AND username LIKE 'wx\_%'
  AND id IN (SELECT user_id FROM user_wechat_bindings);

DELETE FROM task_tags   WHERE task_id IN (SELECT id FROM tasks WHERE user_id IN (SELECT id FROM _zombie_uids));
DELETE FROM task_tags   WHERE tag_id  IN (SELECT id FROM tags  WHERE user_id IN (SELECT id FROM _zombie_uids));
DELETE FROM task_images WHERE task_id IN (SELECT id FROM tasks WHERE user_id IN (SELECT id FROM _zombie_uids));
DELETE FROM task_links  WHERE task_id IN (SELECT id FROM tasks WHERE user_id IN (SELECT id FROM _zombie_uids));
DELETE FROM sub_tasks   WHERE task_id IN (SELECT id FROM tasks WHERE user_id IN (SELECT id FROM _zombie_uids));
DELETE FROM notifications  WHERE user_id IN (SELECT id FROM _zombie_uids);
DELETE FROM tasks          WHERE user_id IN (SELECT id FROM _zombie_uids);
DELETE FROM tags           WHERE user_id IN (SELECT id FROM _zombie_uids);
DELETE FROM task_templates WHERE user_id IN (SELECT id FROM _zombie_uids);
DELETE FROM animes         WHERE user_id IN (SELECT id FROM _zombie_uids);
DELETE FROM file_objects   WHERE user_id IN (SELECT id FROM _zombie_uids);
UPDATE audit_logs SET user_id = NULL WHERE user_id IN (SELECT id FROM _zombie_uids);
DELETE FROM users WHERE id IN (SELECT id FROM _zombie_uids);
DROP TABLE IF EXISTS user_wechat_subscriptions;
DROP TABLE IF EXISTS user_wechat_bindings;
COMMIT;
```

> OSS 孤儿：删 `file_objects` 行不会删七牛/OSS 桶内实际对象，purge 前须先导出 `object_key` 交 OSS 批量删除；否则留孤儿靠生命周期规则兜底。

---

## 第 1 轮 review（Claude，通过）

逐节核实际落地，§0–§6 全部吻合。唯一偏离 **SecurityConfig**：未按 §2 删除微信 permitAll，而是保留全部退役路由的 permitAll + 注释，使其返回 **404**。

- **判定：采纳偏离，非缺陷。** 本 spec 内部存在矛盾——§2 要求删 matcher，但验证 §4 要求这些路径返回 404。删 matcher 会落到 `anyRequest().authenticated()` 返回 401（端点已不存在却提示需登录，语义错误）。Codex 保留 permitAll → Spring Security 放行 → 无 handler → 404，正确满足验证目标，且 404 是已退役端点的诚实响应。
- **轻量提示（不阻塞）**：退役路径保留 permitAll 属潜在脚枪——若未来在同路径挂新 controller 会被静默公开；已有注释标注，可接受。

其余：迁移文件逐字一致（软禁用先于 DROP）、schema 两表 DDL 已删、generated/openapi 已 `gen-api` 重生（微信引用归零）、全仓 java/ts/vue/yml 无残留微信引用、文档仅留版本历史/迁移 changelog 行（应留）。`mvn package`/`vue-tsc` 由执行方 Codex 在其侧 build + 部署 + 生产验证，本侧按结构无残留（无悬空 `wechatApiService` 依赖）采信。
