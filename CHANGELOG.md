# Changelog

本项目的所有重要变更均记录在此文件中。

格式遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)，
版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)（SemVer）。

## [Unreleased]

### Added

### Changed

### Fixed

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
