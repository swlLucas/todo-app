# Changelog

本项目的所有重要变更均记录在此文件中。

格式遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)，
版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)（SemVer）。

## [Unreleased]

## [5.2.0] - 2026-06-21

### Changed
- 下线微信相关功能与废弃客户端入口，删除公众号/小程序/H5 绑定、回调、订阅和提醒链路，保留 auth-server 账号密码主链路。
- 补齐生产可追溯发布治理：`/api/health` 返回 version/commit/tag/buildTime，发布包携带 `RELEASE.txt`，部署默认拒绝脏树和未 tag 产物。
- 合并安全加固与登录页柔化改动，生产部署统一基于已提交、已打 tag 的 `v5.2.0` 产物。

## [5.0.0] - 2026-06-14

### Security
- 文件上传按魔数（magic bytes）校验真实图片类型，落盘扩展名由验证后的 MIME 反推，不再信任客户端 `Content-Type` 和原始文件名，杜绝伪装文件导致的存储型 XSS。
- 上传失败错误信息脱敏，七牛响应体/堆栈仅入日志，对外返回通用文案。
- 限流扩展到上传（30/min）、presign（120/min）、SSE ticket（30/min）。
- 微信回调增加时间戳新鲜度校验（±300s）与 nonce 去重，防止回调重放。
- presign 归属校验改为按 `objectKey` 精确匹配，消除 URL 编码差异误判。
- JWKS 角色映射加白名单（user/admin/guest），过滤脏 role 防越权。

### Changed
- 全站切换 HTTPS：前端 Nginx 终止 TLS（443 + HTTP/2 + HSTS），80 端口仅做 ACME 验证与 301 跳转；CORS、`auth.issuer-uri`、`frontend-base-url` 默认值改为 `https://todo.5vvvl.top`；后端启用 `forward-headers-strategy`。迁移步骤见 `HTTPS_MIGRATION.md`。

## [4.4.6] - 2026-06-05

### Fixed
- 图片不显示根因修复：`application-prod.yml` CORS 白名单加入 `https://5vvvl.top,https://*.5vvvl.top`。此前通过新域名 `todo.5vvvl.top` 访问时，浏览器同源 POST `/files/presign` 携带 Origin header，被 Spring Security 以 `403 Invalid CORS request` 拒绝（curl 不带 Origin 故无法复现），导致 OssImage 回退到失效的旧七牛域名、图片裂开。

### Changed
- `OssImage` presign 失败后按 1s/3s/6s 退避重试（共 3 次），网络抖动或后端短暂重启不再导致永久裂图，可自愈无需刷新。

## [4.4.5] - 2026-06-05

### Fixed
- SSE 实时推送修复：`SseController` 改为优先用 `JwtDecoder` 验证 RS256 token（auth-server 用户），降级保留 HS256 路径（微信登录兼容）；修复前所有 auth-server 用户 SSE 连接持续 401，实时更新完全失效。

## [4.4.4] - 2026-06-05

### Fixed
- 移除 nginx `pv` cookie 闸门，`todo.5vvvl.top` 对所有访客直接可访问，不再重定向到 `5vvvl.top`。

## [4.4.3] - 2026-06-05

### Fixed
- 修复存量图片 URL 使用过期七牛测试域名（`hd-bkt.clouddn.com`）导致 `ERR_CONNECTION_CLOSED` 的问题：`generatePresignedUrl` 从存量 URL 中提取 key，用当前配置域名重建后返回签名链接，兼容任意旧域名。
- `application-prod.yml` 中 `base-url` 字段更正为 `domain`，补充 `presign-expire-seconds`（3600s）。
- `OssConfig` 新增 `presignExpireSeconds` 字段。

## [4.4.2] - 2026-06-05

### Changed
- 文件存储从 AWS S3 SDK 切换到七牛云原生 SDK（qiniu-java-sdk 7.19.0）。
- OSS 配置字段统一为 `app.oss.{access-key,secret-key,bucket,domain,prefix}`，通过环境变量 `OSS_ACCESS_KEY`、`OSS_SECRET_KEY`、`QINIU_BUCKET`、`QINIU_DOMAIN`、`QINIU_PREFIX` 注入。
- bucket 公开读，文件访问改为直接返回 CDN 公开 URL（`https://img.5vvvl.top/…`），移除预签名逻辑。

### Fixed
- nginx pv 闸门重定向地址从 `http://115.190.233.2/` 更正为 `https://5vvvl.top/`。

## [4.4.1] - 2026-05-28

### Fixed
- Route uploaded OSS images through backend `/files/presign` before rendering, so task attachments, user avatars, and anime covers no longer depend on the temporary Qiniu test domain being browser-accessible.
- Extend `/files/presign` ownership checks to allow the current user's task images, avatar image, and non-deleted anime cover images.

## [4.4.0] — 2026-05-26

### Added
- 运动类型分类：新增 `sport_type` 字段和 `upgrade-v4.5.sql`，任务、模板、复制、导入导出和 CSV 导出均保留运动分类，统计页新增运动类型分布。
- 日历视图年月快速跳转：`CalendarView.vue` 顶部新增年份/月选择器，可直接跳转到指定月份。
- 任务支持 `priority` 优先级和 `sort_order` 手动排序；首页任务卡显示优先级并支持同日期内拖拽排序。
- 任务回收站：删除进入回收站，可恢复；支持手动清空，并由调度器清理 30 天前删除的任务及关联数据。
- 模板每日自动生成调度：每天 00:05 为所有启用用户生成当天适用模板。
- 数据库迁移脚本 `upgrade-v4.4.sql`，补充 `priority`、`sort_order` 及排序/回收站索引。
- 首页 URL 状态同步：`date`、`filter`、`tagId` 会写入路由 query，刷新或分享链接后恢复当前任务视图。
- 首页快捷键：`Ctrl+K` 聚焦搜索、`Ctrl+Enter` 提交任务草稿、`D` 跳回今天。
- 新建任务草稿自动保存到 `localStorage`，刷新后可恢复文本、日期、运动、提醒、优先级、标签和链接草稿。
- `/settings` 用户设置页：支持修改密码、查看微信绑定状态、绑定微信授权 code 和解绑微信。
- 管理后台系统总览与通知广播：新增系统指标接口和面向所有启用用户的 `SYSTEM` 通知广播。

### Changed
- 首页进入时优先读取路由 query 初始化筛选状态，不再固定重置为当天。

### Fixed
- `FileController.presign` 增加任务图片所有权校验，只有当前用户未删除任务下绑定过的图片 URL 才能生成预签名访问地址。
- 任务回收站过期/手动清空时同步清理子任务、图片、链接和标签关联，避免长期孤儿数据。
- 冰淇淋换算分钟数统一为 `AppConstants.MINUTES_PER_ICECREAM`，移除多个 Service 内重复常量。

## [4.3.2] — 2026-05-20

### Changed
- 以 iPhone 14（390px）为目标优化移动端布局：导航、任务输入、任务卡片、番剧、统计和通知页面在窄屏下减少横向溢出与按钮拥挤。
- `AGENTS.md` / `CLAUDE.md` 同步移动端适配约定，明确 iPhone 14 作为当前手机端验证基准。

## [4.3.1] — 2026-05-19

### Changed
- 部署脚本上线前自动备份生产库，备份失败或生产 PostgreSQL 容器未运行时中止部署。
- `AGENTS.md` / `CLAUDE.md` 补充线上数据恢复事故记录、部署备份规则和生产库防护要求。

### Fixed
- 修复番剧列表前端读取 `/api/animes` 响应结构时未解包 `groups` 导致页面空白的问题。

## [4.3.0] — 2026-05-16

### Added
- 邮件服务 `MailService` — 基于 `spring-boot-starter-mail`，发送 HTML 格式密码重置邮件（兼容 163/QQ/Gmail SMTP）
- `app.mail.enabled` 开关：`false`（默认）保持开发模式行为，`true` 时通过 SMTP 发送邮件
- `.env` / `.env.example` 新增 `MAIL_ENABLED / MAIL_HOST / MAIL_PORT / MAIL_USERNAME / MAIL_PASSWORD / MAIL_FROM / MAIL_FROM_NAME` 配置项
- `AdminDto` 抽离 — Admin 相关请求/响应 DTO 从 `AdminController` 内部类提升为独立 DTO 文件
- `TaskDto.TaskStats` record — 任务统计数据从 `TaskService` 内部类迁出，加入 DTO 体系便于 SpringDoc 暴露

### Changed
- `spring-dotenv` 依赖（v4.0.0）+ `spring-boot-maven-plugin` 配置 `workingDirectory` 为项目根目录，`mvn spring-boot:run` 无需手动 `export` 环境变量
- `AuthService.forgotPassword()`：生产环境（`MAIL_ENABLED=true`）调用 `MailService` 发送邮件，响应不再返回 `resetUrl`；开发环境保持原有行为（链接写日志 + 响应返回）
- **`TaskService` 拆分** — 582 行的服务类按职责拆为 `TaskQueryService`（list/get/stats/search 等只读查询）+ `TaskMutationService`（create/update/toggle/delete/bulk 等写操作），降低单文件复杂度
- **Controller 改用强类型 DTO** — `FileController.presign` / `AnimeController` / `AuthController` / `NotificationController` 等接口的 `Map<String, ?>` 响应改为具名 DTO/record，去除 `@Hidden` 兜底，前端生成的 SDK 直接受益
- 测试同步重写：新增 `TaskQueryServiceTest`（13 用例）+ `TaskMutationServiceTest`（32 用例），更新 `TaskControllerTest` 双 mock；全量 135 用例通过

### Fixed
- `FileController.presign` 旧 `Map.of("url", null)` 在 null 入参时 NPE 的"已知限制"消失（record 合法承载 null）

## [4.2.1] — 2026-05-15

### Added
- 前后端版本号可见 — Masthead 显示前端 `v4.2.1`，hover 展示后端版本（来自 `/api/health.data.version`）
- 后端 `/health` 响应新增 `version` 字段，由 spring-boot-maven-plugin 的 `build-info` 目标自动写入 `META-INF/build-info.properties`
- 前端构建期通过 `vite.config.ts` 的 `define` 注入 `__APP_VERSION__`，与 `package.json#version` 同步
- 同步前端 `package.json#version`，与后端 `pom.xml` 保持一致

### Changed
- `deploy.ps1` 改进：
  - 非交互模式下 `Read-Host` 自动默认通过（不再卡 NonInteractive 报错）
  - tag 已存在时跳过 release commit + retag，避免重复
  - CHANGELOG 检查改看最近 10 个 commit + 工作区，覆盖"先 commit 再部署"的情形
- `CLAUDE.md` 校正：健康检查正确入口为 `http://115.190.233.2:3000/api/health`（经前端 nginx 反代；后端 8080 未暴露宿主机）

### Fixed
- `SseController` 在 token 无效时改抛 `UnauthorizedException`，让 GlobalExceptionHandler 返回 401；之前抛 `IllegalArgumentException` 会以 5xx 全栈错误污染日志

## [4.2.0] — 2026-05-15

### Added
- 任务级定时提醒 — `Task` 新增 `remindAt` / `remindedAt` / `reminderEnabled` 字段
- 提醒调度 — `ReminderScheduler` 每分钟扫描到期任务，`ReminderMessage` 支持 `DAILY` / `TASK` 双模式
- `TaskMapper.selectDueReminderTasks` 查询 + 部分索引 `idx_tasks_due_reminders`
- `schema.sql` 补全 `user_wechat_bindings` 表 DDL（v4.1 遗留）
- `AGENTS.md` — Codex 协作上下文文档，与 `CLAUDE.md` 同步双写约定
- 数据库迁移脚本 `upgrade-v4.2.sql`

### Changed
- 任务卡片 / 输入框 UI 大幅重构（`TaskItem.vue`、`TaskCompose.vue`、`Masthead.vue`、`App.vue`、`global.css`）
- 前端类型与 SDK 重新生成（`openapi.json` + `api/generated/*`），覆盖 reminder 新字段
- `CLAUDE.md` 顶部新增 "协作约定" 段，约束 Codex / Claude Code 双侧文档同步

### Fixed
- 密码重置链接不再硬编码 `localhost:5173` — `AuthService` 改读 `app.frontend-base-url`（dev 默认 `localhost:5173`，prod 默认 `http://115.190.233.2:3000`）
- 通知类型大小写错位 — `NotificationView` 改用大写 key 与后端 `TASK_REMINDER` / `TASK_COMPLETED` / `SYSTEM` / `BULK_ACTION` 枚举对齐

## [4.1.0] — 2026-05-11

### Added
- 公众号 OAuth 登录 — `POST /auth/wechat-mp-login`，通过微信网页授权 code 换取 JWT
- 微信消息回调 — `WechatCallbackController`，支持服务器签名验证、关注回复、关键词查询
- 模板消息推送 — `ReminderConsumer` 接入公众号模板消息，已绑定用户收到每日任务提醒
- 用户多平台绑定 — `user_wechat_bindings.app_type` 字段区分 `miniprogram` / `mp`
- 登录页微信按钮 — `LoginView.vue` 新增绿色「微信一键登录」按钮 + OAuth 回调处理
- 移动端快捷入口 — 手机端底部新增模板/标签/备份/番剧/统计按钮栏

### Fixed
- 日历 500 错误 — `CalendarView.loadMonth()` 月末日期改用 `new Date().getDate()` 计算
- Swagger UI 报错 — `main.ts` 添加 `Object.hasOwn` polyfill（微信旧版 Chromium 兼容）
- Masthead 图标不可见 — Bootstrap Icons 替换为内联 SVG（微信 WebView 不加载外部字体文件）
- Masthead 移动端溢出 — 640px 以下改为横向滚动
- TaskItem 信息溢出 — 640px 以下文字与元数据垂直堆叠

### Changed
- 提取 `loginByWechatOpenid()` 为共用方法，被小程序和公众号登录复用
- 升级 `user_wechat_bindings` 表结构（`upgrade-v4.3.sql`）

[4.1.0]: https://github.com/user/todo/compare/v4.1.0...HEAD
