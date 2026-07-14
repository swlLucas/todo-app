# Todo App v4.4.0 — AGENTS.md

## 项目概览

功能完整的 Todo 应用，支持任务管理、番茄钟（冰淇淋）、关联番剧追踪、运动记录（卡路里/时长）、文件上传（OSS）、标签系统、子任务、模板、随机番号池、数据导入导出、管理后台、SSE 实时推送、审计日志、RabbitMQ 异步消息、SSE 通知、密码重置、全文搜索、OpenAPI 文档（SpringDoc + Swagger UI）、前端 TypeScript 类型自动生成。

## 协作约定

- 本项目会与 Claude Code 同步开发；每次更新项目代码、配置、数据库迁移、部署流程或重要开发约定时，必须同步更新 `AGENTS.md` 和 `CLAUDE.md`，确保两侧上下文保持一致。
- Codex 配置位于 `C:\Users\17826\.codex\`，默认使用 `gpt-5.5` 模型；Codex 和 Claude Code 通过 git 共享代码，通过各自的 `AGENTS.md` / `CLAUDE.md` 共享项目上下文。
- **2026-06-25 起的新规则**：修改代码后默认不执行本地测试、不执行生产环境验证；完成代码变更后直接按发布流程部署到生产环境。只有用户明确要求测试/验证时，才运行 `mvn test`、`npm run build`、`curl /api/health` 等测试或验证命令。

## 技术栈

### 后端 (todo-backend)
| 组件 | 技术 |
|------|------|
| 语言 | Java 17 |
| 框架 | Spring Boot 3.4.4 |
| ORM | MyBatis-Plus 3.5.7 |
| API 文档 | SpringDoc OpenAPI 2.8.6 |
| 数据库 | PostgreSQL 16 |
| 缓存 | Redis 7 (Lettuce + 连接池) |
| 消息队列 | RabbitMQ |
| 认证 | 独立 auth-server RS256/JWKS + Spring Security；legacy HS256 JWT 兼容 |
| 文件存储 | S3 协议兼容（七牛云/MinIO/OSS） |
| 构建 | Maven |

### 前端 (todo-vue)
| 组件 | 技术 |
|------|------|
| 语言 | TypeScript |
| 框架 | Vue 3 + Composition API |
| 状态管理 | Pinia |
| 路由 | Vue Router |
| UI | Bootstrap 5 + Bootstrap Icons |
| API 文档 | Swagger UI (swagger-ui-dist) |
| API 客户端 | @hey-api/client-fetch + @hey-api/openapi-ts（类型自动生成） |
| 构建 | Vite |

### 部署
- Docker + docker-compose
- 时区固定为 `Asia/Shanghai`
- 服务器地址：**115.190.233.2**
- 前端访问：https://todo.5vvvl.top
- API 地址：https://todo.5vvvl.top/api（经前端 nginx 反代到后端容器；后端 8080 端口未映射到宿主机）
- 健康检查：https://todo.5vvvl.top/api/health
- SSH/管理：通过服务器 IP `115.190.233.2` 连接

#### 部署拓扑实况（2026-06-14 上线 v5.0.0 时确认，务必先读）
- **TLS 边缘是宿主机 nginx，不是容器**：宿主 nginx 在 443 用共享证书 `/etc/letsencrypt/live/5vvvl-subs/` 终止 TLS，反代到 `127.0.0.1:3000` 的 `todo-frontend`。容器端口绑定为 `127.0.0.1:3000:80`，**不要让容器去抢 80/443、暴露公网 3000 或在容器内放证书**。同机宿主 nginx 还服务 admin/sgs/note/manga 等子域。
- **`todo-auth-server` 被 4 个 app 共用**：todo、note-reader、sgs-shanhetu 都校验它签发 token 的 `iss`。改 issuer 必须 **lockstep 同改同重启**，漏一个那个 app 立即 401，且会触发各 app 全站重新登录。
  - issuer 配置位置：auth-server `/usr/auth-server/auth-server.env`（docker compose，`docker compose up -d --force-recreate` 生效）；note-reader `/usr/noteReader/shared/note-reader.env`（宿主 systemd `note-reader-backend`，:8081）；sgs `/usr/sgs-shanhetu/shared/sgs-shanhetu.env`（宿主 systemd `sgs-shanhetu-backend`，:8082）；todo 走 compose `AUTH_ISSUER_URI`。键名统一 `AUTH_ISSUER_URI`。
  - 当前 issuer = `https://todo.5vvvl.top/auth-server`（v5.0.0 起）。`auth-admin`(5177)、`translate-*` 无 auth env，不涉及。
  - 完整切换/回滚步骤见 `HTTPS_MIGRATION.md`。
- **`deploy.sh` 备份校验必须用容器内 pg_restore**：宿主机 pg_restore 版本比容器 postgres(pg16)旧，直接 `pg_restore --list` 报 `unsupported version (1.15)` 会误中止部署（已修复为始终 `docker exec` 容器内 pg_restore）。
- **`deploy.ps1` 的 scp 在 Windows 本机可能失败**（`0 file(s) copied`）；可改用 git-bash `scp` 上传 tarball 后远端 `tar + ./deploy.sh`。另外 `$ErrorActionPreference='Stop'` 下不要对 `npm run build` 加 `2>&1`，vite 的 stderr 警告会被当成终止错误。

---

## 项目结构

```
todo-v4.1/
├── AGENTS.md                          # 本文件
├── DEV_NOTES.md                       # 开发经验日志
├── deploy.sh                          # 一键构建+部署脚本
├── docker-compose.yml                 # 编排 postgres/redis/rabbitmq/backend/frontend，并接入外部 todo-auth-server
├── create-auth-db.sh                  # PostgreSQL 首次初始化时创建 auth_db
├── upgrade-roles.sql                  # 数据库迁移脚本
├── upgrade-v3.8.sql                   # v3.8 全文搜索基础设施迁移（tsvector + pg_trgm）
├── upgrade-v4.3.sql                   # 历史微信绑定 app_type 迁移（v5.2 后退役）
├── upgrade-v4.5.sql                   # 运动类型分类（tasks/task_templates.sport_type）
├── upgrade-v5.0-auth-server.sql       # 接入独立 auth-server 的用户 ID 映射/本地 users projection 迁移
├── upgrade-v5.2-drop-wechat.sql       # 微信退役：僵尸用户软禁用 + 删除微信表
├── upgrade-v5.3-random-pick.sql       # 随机番号池（random_pick_items）
│
├── todo-backend/                      # Spring Boot 后端
│   ├── Dockerfile                     # 多阶段构建→生产镜像
│   ├── pom.xml
│   └── src/main/java/com/todo/
│       ├── TodoApplication.java       # 入口
│       ├── config/
│       │   ├── SecurityConfig.java    # Spring Security + CORS + JWKS/legacy JWT filter chain
│       │   ├── OpenApiConfig.java     # SpringDoc OpenAPI 配置（JWT Bearer 安全方案）
│       │   ├── RedisConfig.java       # Lettuce 连接池 + Jackson2JsonRedisSerializer
│       │   ├── OssConfig.java         # S3 客户端（path-style）
│       │   ├── MybatisPlusConfig.java # 分页插件 + 自动填充
│       │   ├── RabbitMqConfig.java    # 消息队列定义
│       │   └── NoCacheFilter.java     # no-cache 响应头（不干扰 CORS OPTIONS）
│       ├── controller/
│       │   ├── AuthController.java    # local profile/password/profile endpoints；账号密码登录/注册/刷新由 auth-server 接管
│       │   ├── TaskController.java    # CRUD + toggle/copy/bulk/stats + /search 全文搜索
│       │   ├── SubTaskController.java
│       │   ├── FileController.java    # upload/upload-batch/presign
│       │   ├── AnimeController.java
│       │   ├── TagController.java
│       │   ├── TemplateController.java
│       │   ├── StatsController.java
│       │   ├── DataController.java    # 导入导出
│       │   ├── AdminController.java
│       │   ├── InviteCodeController.java
│       │   ├── AuditController.java
│       │   ├── SseController.java    # SSE 实时推送
│       │   ├── NotificationController.java
│       │   ├── RandomPickController.java # 随机番号池：保存/随机/刷新
│       │   └── HealthController.java # /health 健康检查
│       ├── security/
│       │   ├── JwksAuthFilter.java    # 校验独立 auth-server 签发的 RS256 JWT（JWKS）
│       │   ├── JwtUtil.java           # legacy HS256 token 签发/解析（本地密码链路兼容）
│       │   ├── JwtAuthFilter.java     # legacy HS256 JWT 校验；JwksAuthFilter 成功后不再接管
│       │   ├── AuthUser.java          # Spring Security Principal
│       │   └── SecurityUtils.java     # 获取当前登录用户
│       ├── entity/                    # 数据库实体 (MyBatis-Plus)
│       │   ├── Task.java              # 主任务（含 images/links 非持久关联）
│       │   ├── SubTask.java
│       │   ├── TaskImage.java / TaskLink.java
│       │   ├── User.java
│       │   ├── Anime.java
│       │   ├── Tag.java
│       │   ├── TaskTemplate.java
│       │   ├── AuditLog.java
│       │   ├── InviteCode.java
│       │   ├── RandomPickItem.java
│       │   └── Notification.java
│       ├── dto/                       # 请求/响应 DTO
│       ├── mapper/                    # MyBatis-Plus Mapper 接口
│       ├── service/                   # 业务层
│       ├── exception/                 # 异常体系
│       │   ├── BusinessException.java # 基础业务异常 (含 code)
│       │   ├── NotFoundException.java # 404
│       │   └── UnauthorizedException.java # 401
│       ├── mq/                        # RabbitMQ 消息定义 + 消费者
│       └── scheduler/                 # 定时任务
│
├── todo-vue/                          # Vue 3 前端
│   ├── Dockerfile                     # nginx-alpine 生产镜像
│   ├── nginx/default.conf
│   └── src/
│       ├── main.ts                    # 入口：注册 Pinia + Router + Bootstrap
│       ├── App.vue
│       ├── router/index.ts            # 路由 + 导航守卫（auth / admin 校验）
│       ├── api/                       # HTTP 请求层（统一 http.ts 基础模块）
│       │   ├── http.ts                 # fetch 封装 + Bearer 注入/2h 超时检测/auth-server refresh
│       │   ├── notification.ts         # 通知 API（list / unreadCount / markRead / markAllRead）
│       │   └── generated/              # 自动生成的类型 + SDK（@hey-api/openapi-ts）
│       ├── stores/                    # Pinia 状态管理
│       │   ├── notification.ts         # 通知状态（列表/未读数/SSE 实时更新）
│       ├── components/                # 可复用组件
│       ├── composables/               # 组合函数
│       ├── views/                     # 页面视图
│       │   ├── HomeView.vue            # 任务主页（看板/列表双视图）
│       │   ├── NotificationView.vue    # 通知中心（类型图标/未读高亮/点击跳转）
│       │   ├── ApiDocsView.vue         # API 文档（Swagger UI 内嵌 + JWT 自动注入）
│       ├── types/index.ts             # TypeScript 类型定义
│       └── styles/global.css          # 全局样式
```

---

## 关键设计决策

### 1. 异常体系
- `BusinessException(code, message)` — 所有业务异常的基类，code 为 HTTP 状态码
- `NotFoundException` → 404, `UnauthorizedException` → 401
- `GlobalExceptionHandler` 统一捕获，覆盖验证错误、文件大小超限、认证/鉴权、未捕获异常
- 响应统一格式 `ApiResponse<T>(code, message, data)`

### 2. 认证安全
- 最新认证主链路已迁移到服务器已部署的独立 `auth-server`：前端账号密码登录/注册/刷新/登出直接请求 `VITE_AUTH_SERVER_URL`（本地默认 `http://localhost:9000`，生产为 `/auth-server`），请求体带 `appCode: "todo"`。
- 生产 auth-server 运行在外部 Docker 网络容器 `todo-auth-server:9000`，前端 Nginx 将 `/auth-server/` 反代到该容器；公开 issuer 为 `https://todo.5vvvl.top/auth-server`，健康检查为 `https://todo.5vvvl.top/auth-server/actuator/health`。
- `auth-server` 签发 RS256 JWT，并通过 JWKS 暴露公钥；todo 后端使用 Spring Security OAuth2 Resource Server 的 `JwtDecoder` + 本地 `JwksAuthFilter` 校验 RS256 token，配置 `auth.issuer-uri=https://todo.5vvvl.top/auth-server`、`auth.app-code=todo`、`auth.enforce-audience=true`。
- 后端认证过滤顺序：`JwksAuthFilter` 先按 JWT header `alg == RS256` 精确识别并校验 RS256 token，解析 `uid`、`preferred_username`/`sub`、`roles` 后写入 `AuthUser` 和 `ROLE_*`；legacy `JwtAuthFilter` 只处理旧 HS256 token。
- `UserAccessGuard` 会在 RS256 与 legacy HS256 认证后检查本地 `users.enabled` 和 Redis 禁用集合，禁用/缺失用户不能继续访问业务接口；生产 `LOCAL_PASSWORD_AUTH_ENABLED=false` 时 `JwtAuthFilter` 验证侧也关闭，HS256 token 不再被认证。
- 生产环境本地账号密码链路默认关闭：`app.auth.local-password-enabled=${LOCAL_PASSWORD_AUTH_ENABLED:false}`。本地注册、登录、刷新、忘记密码、重置密码、改密接口关闭后返回 403。开发默认 `LOCAL_PASSWORD_AUTH_ENABLED=true`。
- `SecurityConfig` 保持无状态 Session；`/admin/**` 需要 `ROLE_ADMIN`，POST/PUT/PATCH/DELETE 需要 `ROLE_USER` 或 `ROLE_ADMIN`，其余业务接口要求已认证。
- legacy HS256 JWT 仅保留给开发/本地账号密码兼容路径；`JWT_SECRET` 仍必须配置且至少 32 字节。
- 前端仍把统一后的 `TokenStore` 保存到 `localStorage(todo_tokens)`，2 小时无操作由 `todo_last_active` 清理；401 时通过 `AUTH_SERVER /auth/refresh` 换新 token。
- v5.0 迁移脚本 `upgrade-v5.0-auth-server.sql` 新增 `auth_user_id_mapping`，并在本地 `users` projection 上补 `auth_user_id`；`users` 仍保留给头像/用户名、禁用状态等 todo 本地资料。

### 3. 文件系统
- 上传到 S3 兼容 OSS（七牛云/MinIO/阿里云 OSS），路径按 `uploads/yyyy/MM/dd/uuid.ext` 组织
- 支持预签名 URL（私有空间读权限）
- 允许类型：JPEG/PNG/GIF/WebP/BMP，单文件最大 10MB
- 上传文件会写入 `file_objects` owner 表（`user_id/object_key/url/filename/size/content_type`）；`/files/presign` 只按 `file_objects.user_id + url` 授权，不再通过任务图片、头像、番剧封面反推 owner。历史 URL 由 `V5_1__security_hardening.sql` / `upgrade-v5.1-security-hardening.sql` 回填。

### 4. 数据同步
- SSE (`/sse/stream`) 实时推送更新事件：`task:created` / `task:updated` / `task:deleted` / `task:bulk` / `notification`
- SSE 连接先调用已认证接口 `GET /sse/ticket` 获取 60 秒一次性 ticket，再使用 `/sse/stream?ticket=...` 建立 EventSource；`token` query fallback 默认关闭（`SSE_ALLOW_TOKEN_QUERY_FALLBACK=false`）。
- 审计日志通过 RabbitMQ 异步写入（`AuditLogConsumer`）
- `diffImages` / `diffLinks` 实现图片和链接的增量更新（增/删/排序）
- 通知事件不包含详情，前端收到后调用 `fetchUnreadCount()` 刷新 Masthead 红点数

### 5. 数据库约定
- 所有表使用逻辑删除 (`deleted` 字段)，`deletedAt` 记录删除时间
- 自动填充 `createdAt` / `updatedAt`（通过 `MybatisPlusConfig` 的 `MetaObjectHandler`）
- Task 关联的 images / links 为非持久字段 (`@TableField(exist = false)`)
- 迁移脚本见 `upgrade-roles.sql` 和 `upgrade-v3.8.sql`，按需执行
- 已引入 Flyway（`classpath:db/migration`）。生产默认启用 `FLYWAY_ENABLED=true`，开发默认关闭 `FLYWAY_ENABLED=false`，避免本地进程误迁远程开发库。
- `V5_1__security_hardening.sql` 新增 `file_objects`，并为 tasks、task_images、task_links、sub_tasks、tags、task_tags、task_templates、animes、notifications 增加 `NOT VALID` 外键约束；新库 `schema.sql` 也同步这些约束。

### 6. 密码重置（v3.8）
- Redis 存储 UUID 重置令牌，15 分钟有效期
- 不明确告知邮箱是否已注册（防止枚举攻击）
- 重置成功后自动清除该用户所有 refresh token，强制重新登录
- 开发环境 API 返回重置链接；生产环境应接入邮件发送（见 `AuthService.forgotPassword`）
- 前端页面 `/forgot-password` 和 `/reset-password`

### 7. 全文搜索（v3.8）
- PostgreSQL `tsvector` 倒排索引 + `pg_trgm` 三元组索引双引擎
- `search_vector` 列由数据库触发器在 `INSERT/UPDATE text` 时自动维护
- 搜索策略：`tsvector @@ plainto_tsquery('simple', query)` 精准检索 + `ILIKE` + `gin_trgm_ops` 中文模糊匹配
- 按 `ts_rank` 相关性降序排列，最匹配的结果排最前
- 独立入口 `GET /tasks/search?q=&page=&size=`，与原有列表搜索共存

### 8. API 文档 & 前端代码生成（v4.1）
- **SpringDoc OpenAPI 3.1** (`springdoc-openapi-starter-webmvc-ui:2.8.6`)
  - `OpenApiConfig.java` 配置应用信息、JWT Bearer 安全方案、`/api` 服务器前缀
  - 开发可访问：`/swagger-ui.html` 标准页面；`/v3/api-docs` JSON 规范。生产通过 `springdoc.*.enabled=false` 关闭，端点返回 404。
  - `SecurityConfig` 中放行 `/v3/api-docs/**`、`/swagger-ui/**`、`/swagger-ui.html`
- **API 文档嵌入应用**
  - `/docs` 路由 → `ApiDocsView.vue`，使用 `swagger-ui-dist` 的 `SwaggerUIBundle`
  - 关键：必须用 `domNode: containerRef.value`（模板 ref），不能用 `dom_id` 字符串（会导致 React error #299）
  - `requestInterceptor` 自动从 localStorage 注入 JWT Bearer token
  - 隐藏 Swagger 默认顶栏（`.topbar { display: none }`），样式匹配项目主题
- **TypeScript 类型自动生成** (`@hey-api/openapi-ts v0.97.1` + `@hey-api/client-fetch`)
  - `src/api/generated/` 目录，包含 4 个文件：
    - `types.gen.ts` — 所有 DTO 类型定义
    - `sdk.gen.ts` — 类型安全的 fetch 函数（自动注入 Bearer auth）
    - `client.gen.ts` — 客户端配置
    - `index.ts` — 统一 re-export
  - 生成命令：`npm run gen-api`（见 package.json scripts）
- **Gen-api 再生流程**（后端 API 变更后）
  1. 运行后端测试 `OpenApiGenerator`：用 H2 内存数据库启动 Spring 上下文 → 调用 `/v3/api-docs` → 写入 `../todo-vue/src/api/openapi.json`
  2. 执行 `npm run gen-api`：读 `openapi.json` → 生成 `src/api/generated/` 下所有文件
  3. 检查生成的 `index.ts` 和 `types.gen.ts` 无 TypeScript 编译错误
- **`@Hidden` 注解**：标记在返回 `Map` 类型的 Controller 方法上，避免 SpringDoc <2.8.6 的 `GenericResponseService.getGenericMapResponse` NPE（当前 2.8.6 已修复，但注解保留作为 DTO 改造标记）

### 9. 通知系统（v4.1）
- **架构**：`NotificationController` (后端 REST) → `notificationApi` (前端 API 层) → `useNotificationStore` (Pinia) → Masthead 红点徽标 + NotificationView 详情页
- **前端文件**
  - `api/notification.ts` — 4 个接口：`list()`、`unreadCount()`、`markRead(id)`、`markAllRead()`
  - `stores/notification.ts` — `items`/`unread`/`loading` 状态 + `prepend()` 方法供 SSE 实时插入
  - `views/NotificationView.vue` — 通知列表页，按类型显示彩色图标背景、未读高亮、相对时间戳、点击跳转关联任务
- **SSE 实时联动**
  - `composables/useSync.ts` 监听 `notification` 事件，回调中调用 `notificationStore.fetchUnreadCount()` 刷新红点数
  - SSE 连接流程：先请求 `/api/sse/ticket` 获取一次性 ticket，再连接 `/api/sse/stream?ticket=<ticket>`（EventSource 不支持自定义 Header，禁止继续把 access token 放入 query）
- **Masthead 红点**
  - `Masthead.vue` 挂载时调用 `notifStore.fetchUnreadCount()`
  - 红点 CSS：`notif-badge`，绝对定位在铃铛按钮右上角，红色背景 (`var(--red)`)，最小 16px，超过 99 显示 "99+"
  - 铃铛按钮为 `<RouterLink to="/notifications">`，直接导航到通知页
- **通知类型图标配色**
  - `TASK_REMINDER` → 蓝色，`TASK_COMPLETED` → 绿色，`SYSTEM` → 紫色，`BULK_ACTION` → 橙色，默认灰色
  - 使用 Bootstrap Icons：`bi-alarm`/`bi-check-circle`/`bi-info-circle`/`bi-list-task`/`bi-bell`

### 10. 随机番号池（v5.3）
- **后端**：`RandomPickController` + `RandomPickService` + `RandomPickItemMapper`，接口前缀 `/random-picks`。
- **数据表**：`random_pick_items(user_id, code, picked, created_at, updated_at)`，`user_id + code` 唯一；随机后把 `picked=true`，刷新池子把当前用户所有记录重置为未抽取。
- **解析规则**：输入用顿号 `、` 为主分隔，也兼容英文/中文逗号和空白；番号统一转大写并校验 `^[A-Z]+-[0-9]+$`，如 `SSNI-671`。
- **前端**：`/random-pick` 页面，`api/randomPick.ts` 调用保存、随机、刷新和列表接口；Masthead 提供“随机”入口。

## 代码规范检查清单（Karpathy Guidelines）

### 1. 先思考再编码
- 在关键判断点加注释说明"为什么"（例如 NoCacheFilter 跳过 OPTIONS 的原因）
- 避免隐含假设 — 如果 API 行为有歧义，优先询问而不是猜测
- 修改前确认代码变更的完整影响范围

### 2. 简洁至上
- 不要引入未请求的特性或抽象
- 工具类用 `private` 构造器防止实例化（如 `SecurityUtils`）
- 能用 Stream 的地方用 Stream，但避免过度链式操作
- 单文件不超过 ~500 行（TaskService 约 520 行，可考虑后续拆分）

### 3. 精准改动
- 只修改与需求直接相关的代码行
- 不做"顺带"的代码美化或结构重构
- 匹配项目既有风格（Lombok 模式、异常处理、API 返回格式等）

### 4. 目标驱动
- **所有业务逻辑必须有测试覆盖**（当前仅 auth 有，task/file 等模块需要补充）
- bug 修复：先写复现测试 → 修复 → 验证
- 重构：确保测试通过 → 重构 → 测试仍然通过

---

## 测试

> **当前规则**：默认取消本地测试和生产测试。Codex/Claude 修改代码后直接部署生产环境，不主动运行本地测试、前端构建验证、OpenAPI 生成验证或线上 health/API 验证；除非用户明确要求测试或排查问题。

### 当前覆盖
| 模块 | 类型 | 用例数 |
|------|------|--------|
| AuthController | `@WebMvcTest` + MockMvc | 11 |
| AuthService | Mockito | 13 |
| AdminController | `@WebMvcTest` | 6 |
| AdminService | Mockito | 7 |
| TaskController | `@WebMvcTest` | 25 |
| TaskMutationService | Mockito + MyBatis-Plus init | 35 |
| TaskQueryService | Mockito + MyBatis-Plus init | 15 |
| FileController | `@WebMvcTest` | 8 |
| SecurityUtils | Mockito | 5 |
| RandomPickService | Mockito | 4 |
| **合计** | | **129** |

### 尚未覆盖的模块
Stats、Anime、Tag、Template、Data、SubTask、Notification、Sse 模块暂无测试，待后续补充。

### 测试规范
- 单元测试用 Mockito（`@ExtendWith(MockitoExtension.class)`）
- Controller 层用 `@WebMvcTest` + `@MockitoBean`
- 使用 `assertj` 断言（已有 `assertThat` 风格）
- 命名：`methodName_scenario_expectedResult`（如 `register_duplicateUsername_throws`）
- Service 使用 MyBatis-Plus Lambda 查询的测试需要在 `@BeforeAll` 初始化 `TableInfoHelper`
- 上述规范仅在用户明确要求补测试/跑测试时适用；常规改动不以测试作为上线前置条件。

---

## 开发环境

### 后端
```bash
cd todo-backend
mvn clean compile
# 运行测试
mvn test
# 打包（跳过测试用于构建）
mvn clean package -DskipTests
```

### 前端
```bash
cd todo-vue
npm install
npm run dev    # 开发服务器 (Vite)
npm run build  # 生产构建
```

### 前端 API 类型生成（后端 API 变更后）
```bash
# 1. 运行后端测试生成 openapi.json
cd todo-backend
mvn test -Dtest=OpenApiGenerator -Dspring.profiles.active=generate-api

# 2. 回到前端目录，重新生成 TypeScript 类型
cd ../todo-vue
npm run gen-api

# 3. 验证生成的类型无编译错误
npx vue-tsc --noEmit
```

### 部署流程

> 线上部署会先自动备份生产库：服务器端 `deploy.sh` 在构建/重启服务前记录 `users/tasks/audit_logs` 计数快照，执行 `pg_dump`，并用 `pg_restore --list` 验证备份文件可读。备份文件保存到 `/usr/todo/backups/postgres/todo_db_<YYYYMMDD_HHMMSS>.backup`，快照保存为同目录 `_snapshot.txt`。如果 `todo-postgres` 未运行、快照失败、备份为空或验证失败，部署必须中止。
> 当前发布规则：代码修改完成后直接部署生产；不要求本地测试，不要求上线后 health/API 验证。生产库自动备份仍保留为部署前置保护。

```bash
# 1. 确认 CHANGELOG.md 已更新，工作区干净
git status

# 2. 在项目根目录执行部署脚本
.\deploy.ps1 -Version v4.4.0

# 或手动部署：
bash deploy.sh

# 3. 部署成功后推送 tag
git push origin main --tags

# 访问 https://todo.5vvvl.top
```

### 完整发布流程（含传包）
```bash
# 1. 本地打包（排除 node_modules / src 等不必要目录）
tar czf /tmp/todo.tar.gz \
  --exclude='node_modules' \
  --exclude='src' \
  --exclude='.git' \
  todo-v4.1

# 2. 上传到服务器临时目录
scp /tmp/todo.tar.gz root@115.190.233.2:/tmp/todo.tar.gz

# 3. 服务器上解压覆盖
tar xzf /tmp/todo.tar.gz --strip-components=1 -C /usr/todo/

# 4. 执行部署脚本（服务器上构建镜像 + 启动容器）
cd /usr/todo && bash deploy.sh
```

### 环境变量（通过 `.env` 文件提供）
```
DB_HOST=localhost             # 默认本地；远程开发库需显式覆盖
DB_PORT=5432
DB_NAME=todo_db_dev           # 开发库；生产库为 todo_db
DB_USERNAME=postgres
DB_PASSWORD=xxx
FLYWAY_ENABLED=false          # 本地默认关闭；生产 prod profile 默认 true
REDIS_HOST=115.190.233.2
REDIS_PORT=6379
REDIS_PASSWORD=xxx
JWT_SECRET=xxx（至少32字节）
LOCAL_PASSWORD_AUTH_ENABLED=true  # 生产默认 false，只允许 auth-server 账号密码主链路
AUTH_ISSUER_URI=https://todo.5vvvl.top/auth-server
OSS_ACCESS_KEY=xxx
OSS_SECRET_KEY=xxx
RABBITMQ_HOST=115.190.233.2
RABBITMQ_PASSWORD=xxx
SSE_TICKET_TTL_SECONDS=60
SSE_ALLOW_TOKEN_QUERY_FALLBACK=false

```

前端 auth-server 地址通过 `todo-vue/.env.*` 提供：本地开发 `VITE_AUTH_SERVER_URL=http://localhost:9000`，生产构建 `VITE_AUTH_SERVER_URL=/auth-server`，由前端 Nginx 反代到外部 Docker 网络中的 `todo-auth-server:9000`。

**密码含特殊字符**：在连接串中需 URL 编码（如 `?` → `%3F`，`*` → `%2A`）。

### Docker 容器名称
| 容器 | 名称 |
|------|------|
| PostgreSQL | `todo-postgres` |
| Redis | `todo-redis` |
| RabbitMQ | `todo-rabbitmq` |
| auth-server | `todo-auth-server`（独立部署，接入同一个 Docker network） |
| 后端 | `todo-backend` |
| 前端 | `todo-frontend` |

PostgreSQL、Redis、RabbitMQ 以及前端 `3000:80` 在 `docker-compose.yml` 中只绑定 `127.0.0.1`；公网只走宿主机 Nginx 443，外部访问 API 继续经前端 Nginx `/api` 反代。

---

## 数据库备份规范

### 2026-05-16 线上数据恢复事故记录

**现象**：线上页面出现“数据丢失”感知；排查时发现生产库 `todo_db`、开发库 `todo_db_dev` 同时存在，且本地默认配置连接远程开发库 `todo_db_dev`，线上 `prod` 配置连接生产库 `todo_db`。

**已确认事实**：
- `todo-backend/src/main/resources/application.yml` 默认连接 `todo_db_dev`，供本地/开发使用。
- `todo-backend/src/main/resources/application-prod.yml` 固定连接 Docker 网络内的 `todo_db`，供线上使用。
- 服务器部署脚本使用 `docker compose down --remove-orphans`，没有 `-v`，不会主动删除 `/data/postgres`。
- PostgreSQL 容器挂载为 `/data/postgres:/var/lib/postgresql/data`；事故排查日志显示数据库目录已存在，PostgreSQL 启动时跳过初始化。
- 2026-05-10 旧备份只包含 `tasks=12`、`audit_logs=46`；2026-05-16 恢复前 emergency backup 包含 `tasks=19`、`audit_logs=79`，审计日志到 `2026-05-16 16:27:11`。

**根因判断**：更可能是本地 Claude/开发环境写入 `todo_db_dev`、线上访问 `todo_db` 导致数据视角不一致；随后使用 2026-05-10 旧备份恢复生产库时，覆盖掉了 5 月 11-16 的生产数据。最终已用 emergency backup 恢复回 `tasks=19`、`audit_logs=79`。

**强制防护规则**：
- 本地运行项目前必须确认目标库：默认只允许写 `todo_db_dev`；除非用户明确要求，任何本地开发/Claude/Codex 运行都不得连接 `todo_db`。
- 部署前后必须分别执行生产库只读计数快照：至少检查 `users`、`tasks`、`audit_logs`，并记录 `max(created_at)`。
- 恢复任何旧备份到 `todo_db` 前，必须先对当前生产库执行 emergency backup，并下载到本机备份目录确认文件存在。
- 旧备份不得直接覆盖生产库；应先恢复到临时库检查 `tasks`、`audit_logs`、关键时间范围，再决定覆盖或合并。
- 若只是“缺少近期数据”，优先检查是否在 `todo_db_dev` 或 emergency backup 中，不要第一时间用旧备份整体覆盖生产库。
- 数据库恢复后必须补跑当前代码需要的后续迁移，并验证 `/api/health`、表结构和核心表计数。
- 页面仍显示为空时，不要只查数据库；必须直接请求对应 API 并核对前端 store 期望的数据结构。2026-05-16 番剧页空白的直接原因是 `/api/animes` 返回 `{ groups: {...} }`，而前端一度按 `{1: [...]}` 直接写入 `grouped`。

### 备份服务器数据库

> 常规上线不需要额外手动备份，`deploy.sh` 会自动备份；手动恢复、迁移或排查线上数据前仍必须按下列命令再做一次 emergency backup。

```bash
# 1. SSH 到服务器
ssh root@115.190.233.2

# 2. 在 Docker 容器内执行 pg_dump
docker exec todo-postgres pg_dump -U postgres -d todo_db -F c -f /tmp/todo_db.backup

# 3. 从容器复制到宿主机
docker cp todo-postgres:/tmp/todo_db.backup /tmp/todo_db.backup

# 4. 从服务器下载到本地
scp root@115.190.233.2:/tmp/todo_db.backup /本地/路径/todo_db.backup
```

### 备份恢复演练

```bash
# 使用最新备份恢复到临时库并输出 users/tasks/audit_logs 计数，默认结束后删除临时库
cd /usr/todo && bash restore-drill.sh

# 指定备份文件；如需保留临时库供人工检查：
KEEP_DRILL_DB=true bash restore-drill.sh backups/postgres/todo_db_YYYYMMDD_HHMMSS.backup
```

### 恢复到本地数据库

```bash
# 前提：本地 PostgreSQL 运行中（安装见下方）
export PATH="/c/Program Files/PostgreSQL/16/bin:$PATH"

# 创建数据库（首次）
createdb -U postgres todo_db_dev

# 恢复备份（-c 表示先清理已有对象，可忽略空库的 drop 报错）
pg_restore -U postgres -d todo_db_dev -c todo_db.backup

# 验证数据
psql -U postgres -d todo_db_dev -c "\dt"
psql -U postgres -d todo_db_dev -c "SELECT 'users:' AS tbl, count(*) FROM users"
```

### 首次安装 PostgreSQL（Windows）

```bash
# 通过 winget 安装
winget install "PostgreSQL 16"

# 默认安装在 C:\Program Files\PostgreSQL\16\bin\
```

### 开发环境密码

本地 PostgreSQL 密码与服务器保持一致（见 `.env` 中 `DB_PASSWORD`），认证方式为 `scram-sha-256`。如需临时改为 `trust`（免密）：

1. 编辑 `C:\Program Files\PostgreSQL\16\data\pg_hba.conf`，将 `scram-sha-256` 替换为 `trust`
2. 以管理员身份重启服务：
   ```bash
   net stop postgresql-x64-16 && net start postgresql-x64-16
   ```

---

## 后端规范

### MyBatis-Plus + PostgreSQL

**BOOLEAN 列映射**
- PostgreSQL `BOOLEAN` 列对应 Java `Boolean` 字段
- XML 中比较写法：`AND t.done = true`（不能写 `= 1`）
- 过滤参数：`AND t.done = (#{done}::int = 1)`（前端传 "0"/"1" 字符串时）

**generate_series 返回类型**
- `generate_series(date, date, interval)` 返回 `TIMESTAMPTZ`，不是 `DATE`
- JOIN 和 SELECT 都必须加 `::date` 强制转换：
```sql
SELECT gs.d::date AS date ...
FROM generate_series(#{since}::date, CURRENT_DATE, '1 day'::interval) AS gs(d)
LEFT JOIN tasks t ON t.task_date = gs.d::date
```

**@TableField 列名映射**
- MyBatis-Plus 默认驼峰转下划线：`entityType` → `entity_type`
- 若实体字段名与 DB 列名不对应，必须显式声明：
```java
@TableField("target_type")
private String targetType;
```

**逻辑删除字段**
- `deleted` 保持 `Integer` 类型 + `@TableLogic`，不要改成 `Boolean`
- MyBatis-Plus 逻辑删除依赖 `0`/`1` 整数值

### RabbitMQ
- 消息体使用 `Jackson2JsonMessageConverter` 序列化，消息体为 JSON
- Consumer 方法参数直接写具体 DTO 类型，Spring AMQP 自动反序列化
- 队列：`todo.audit.log`（审计日志）、`todo.reminder`（任务提醒）
- Exchange：`todo.topic`（TopicExchange，持久化）
- 失败重试：Rabbit listener 使用 3 次指数退避重试（1s、2s、最多 10s）；重试耗尽后由 recoverer 投递到 `todo.dlx`。
- DLQ：`todo.audit.log.dlq`、`todo.reminder.dlq`。主队列不写入 x-dead-letter 参数，避免已有 RabbitMQ 队列参数不一致导致启动失败。

### 审计日志调用
- `TaskService` 内使用：`auditService.log(userId, username, action, targetType, targetId, detail, ip)`
- 审计日志通过 RabbitMQ 异步写入，由 `AuditLogConsumer` 落库

---

## 前端规范

### Bootstrap Modal 控制方式
```typescript
// ✅ 正确：ES 模块方式导入
import { Modal } from 'bootstrap'
const el = document.getElementById('myModal')
Modal.getOrCreateInstance(el).show()
Modal.getInstance(el)?.hide()

// ❌ 错误：window.bootstrap 在 ES 模块环境下为 undefined
window.bootstrap?.Modal?.getOrCreateInstance(el)
```

### SSE 连接
- `EventSource` 不支持自定义 Header，不能把 access token 放入 query param
- 连接流程：`GET /api/sse/ticket`（Bearer 认证）→ `/api/sse/stream?ticket=<ticket>`，ticket 60 秒有效且一次性使用
- 任务事件 `task:created/updated/deleted/bulk` 直接刷新任务列表
- 通知事件 `notification` 仅触发未读数刷新（事件不含详情，避免数据泄露）

### OSS 图片显示
- 任务附件、用户头像、番剧封面等项目内上传图片必须通过 `OssImage.vue` 渲染；组件会对包含 `/uploads/` 的存储 URL 调用 `/files/presign` 换取预签名访问 URL，避免浏览器直接请求失效或不可公开访问的七牛源站域名。
- `/files/presign` 保持所有权校验：只有当前用户未删除任务中绑定过的 `task_images.url`、当前用户 `avatar_url`、当前用户未删除番剧 `cover_url` 才能换取预签名 URL。

### 通知红点（Masthead Badge）
```css
/* 绝对定位在按钮右上角，红底白字，超过 99 显示 "99+" */
.notif-badge {
  position: absolute;
  top: 1px; right: 2px;
  min-width: 16px; height: 16px;
  padding: 0 4px;
  border-radius: 99px;
  background: var(--red, #dc3545);
  color: #fff;
  font-size: 10px; font-weight: 600;
  line-height: 16px; text-align: center;
  font-family: var(--font-mono);
}
```

### Swagger UI 嵌入
- 使用 `swagger-ui-dist` 的 `SwaggerUIBundle`（非 React 组件方式）
- **关键**：必须传 `domNode: containerRef.value`（Vue 模板 ref 元素），不能传 `dom_id` 字符串（Swagger UI 会在该 DOM 上渲染 React，不存在的选择器导致 error #299）
- `requestInterceptor` 回调中从 `localStorage` 读取 JWT access token 并注入 `Authorization` header
- 组件卸载时将实例置 null（`onUnmounted(() => { instance = null })`）

---

## 数据库规范

### 新增表时的完整流程
1. 在 `schema.sql` 添加 `CREATE TABLE IF NOT EXISTS` DDL
2. 在**生产数据库**手动执行同样的 SQL（schema.sql 仅用于初始化新库）
3. 在**开发数据库**同样手动执行

### 修改已有列类型（PostgreSQL ALTER）
```sql
-- SMALLINT → BOOLEAN 的正确步骤（直接 ALTER 会报类型转换错误）
ALTER TABLE t ALTER COLUMN c DROP DEFAULT;
ALTER TABLE t ALTER COLUMN c TYPE BOOLEAN USING (c = 1);
ALTER TABLE t ALTER COLUMN c SET DEFAULT false;
```

---

## 中间件配置

### Redis
- 注册开关存在 Redis key `registration:open`，值为 `"true"`/`"false"`
- 若 Redis 有脏数据导致行为异常，直接 `DEL registration:open` 恢复 `application.yml` 默认值
- 开发库用 `database: 1`，生产库用 `database: 0`，避免互相污染

### PostgreSQL
- 开发库：`todo_db_dev`，生产库：`todo_db`
- Docker volume 挂载到宿主机 `/data/postgres`，重建容器数据不丢失

### RabbitMQ
- 管理界面：`http://115.190.233.2:15672`，账号 `todo`
- 队列：`todo.audit.log`（审计日志）、`todo.reminder`（任务提醒）
- Exchange：`todo.topic`（TopicExchange，持久化）

---

## QMD — Quick Markdown Search

项目使用 QMD（Quick Markdown Search）作为本地 Markdown 知识库搜索引擎，可对 `*.md` 文件进行关键词（BM25）和语义向量搜索。

### 安装
```bash
npm install -g @tobilu/qmd
```

### 搜索集合

| 集合名 | 路径 | 说明 |
|--------|------|------|
| `project` | `D:\ClaudeCodeProject` | 项目文档根目录 |
| `memory` | `~/.Codex/projects/D--ClaudeCodeProject-toDo-v4-1/memory` | Codex 记忆文件 |

### CLI 用法

```bash
# 关键词搜索（BM25，快速精确匹配）
qmd search "关键词" --collection project

# 语义搜索（自然语言问句）
qmd vsearch "搜索描述" --collection project

# 混合搜索 + 重排序（最佳质量，需本地 LLM）
qmd query "混合查询语句"

# 结构化多引擎查询
qmd query $'lex: 关键词\nvec: 自然语言问题'
```

### 索引管理

```bash
# 添加集合（首次使用）
qmd collection add D:/ClaudeCodeProject --name project --mask "**/*.md"

# 查看状态
qmd status

# 更新索引
qmd embed
```

### MCP 查询工具（JSON）

```json
{
  "searches": [
    { "type": "lex", "query": "任务创建流程" },
    { "type": "vec", "query": "如何处理用户注册的逻辑" }
  ],
  "collections": ["project"],
  "limit": 10
}
```

### 查询技巧

| 场景 | 推荐方式 | 说明 |
|------|----------|------|
| 知道具体术语 | `lex` (关键字) | 适合搜索函数名、类名、代码片段 |
| 不知道术语 | `vec` (语义) | 用自然语言描述你想找的内容 |
| 需要最佳召回 | `lex` + `vec` | 两路并行后融合排序 |
| 歧义查询 | 加 `intent` | 如搜索 "performance" 时指定上下文 |

**Lex 语法**：`"精确短语"`（引号）、`-排除词`（减号前缀）、`术语`（前缀匹配）

---

## CodeGraph — 代码结构索引

本项目已在仓库根目录初始化 CodeGraph，本地索引目录为 `.codegraph/`，只用于当前机器的代码结构检索和影响面分析，不提交到 git。当前机器已全局安装 `@colbymchenry/codegraph` 0.9.4，并通过官方安装器接入 Codex CLI 与 Claude Code 的 MCP 配置；新会话需要重启 agent 后加载。

### 初始化与更新

```powershell
codegraph init -i .
codegraph sync .
```

### 常用查询

```powershell
# 查看索引状态
codegraph status .

# 搜索符号
codegraph query TaskController

# 为任务生成上下文
codegraph context "TaskController create task"

# 分析影响面
codegraph impact TaskController
```

### 使用约定

- 开发前优先用 CodeGraph 定位相关 Controller / Service / Mapper / 前端组件，再结合 QMD 搜文档和历史约定。
- 修改代码后若要继续使用 CodeGraph 查询，先运行 `codegraph sync .` 更新索引。
- CodeGraph 适合当前代码结构和影响面分析；历史决策、部署规则和踩坑记录仍以 `AGENTS.md` / `CLAUDE.md` / QMD / agent memory 为准。

---

## 版本管理与发布

### 版本号规范
- 遵循 [语义化版本 (SemVer)](https://semver.org/lang/zh-CN/)：`主版本.次版本.修订号`（如 `v4.1.0`）
- **主版本 (MAJOR)**：不兼容的 API 变更、架构重大调整
- **次版本 (MINOR)**：新增功能、向后兼容
- **修订号 (PATCH)**：bug 修复、小改进

### Git 工作流
- **仓库**：本地仓库 `D:\ClaudeCodeProject\toDo`，当前未配置 remote
- **分支**：默认 `main`，功能开发可选 `feature/*` 分支
- **提交**：推荐 conventional commits 风格（`feat:`/`fix:`/`chore:`/`docs:`），但不强制
- **Tag**：每次部署上线时创建带注释的 tag（`git tag -a vX.Y.Z -m "..."`）

### Changelog 维护
- 文件：`CHANGELOG.md`，遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/) 格式
- 顶部 `[Unreleased]` 区域存放尚未发布的变更
- **发布前**：将 `[Unreleased]` 下的条目移至新版本，填写发布日期
- 分类标签：`Added`（新功能）、`Fixed`（修复）、`Changed`（变更）

### 发布检查清单
1. [ ] `git status` 确认工作区干净
2. [ ] `CHANGELOG.md` 已更新：`[Unreleased]` → 新版本号 + 日期
3. [ ] 后端测试通过：`cd todo-backend && mvn test`
4. [ ] 前端构建通过：`cd todo-vue && npm run build`
5. [ ] 运行部署：`.\deploy.ps1 -Version vX.Y.Z`
6. [ ] 直接部署生产：`.\deploy.ps1`
7. [ ] 推送 tag：`git push origin main --tags`（如有 remote）

### 常用 Git 操作
```bash
git status                    # 查看工作区状态
git diff                      # 查看未暂存变更
git log --oneline -20         # 最近 20 条提交
git tag -l                    # 列出所有 tag
git describe --tags           # 当前最近的 tag
git tag -a v4.2.0 -m "..."    # 创建带注释的 tag
```

### 版本历史
| 版本 | 日期 | 说明 |
|------|------|------|
| v4.4.0 | 2026-05-26 | 任务优先级/排序、回收站、运动类型分类、设置页、管理后台总览与系统通知广播 |
| v4.3.2 | 2026-05-20 | iPhone 14 / 390px 移动端布局优化 |
| v4.3.1 | 2026-05-19 | 部署前生产库备份防护与番剧列表修复 |
| v4.3.0 | 2026-05-16 | 邮件重置密码、TaskService 拆分、Controller DTO 强类型化 |
| v4.2.1 | 2026-05-15 | 前后端版本号可见、部署脚本修正、SSE 401 修复 |
| v4.2.0 | 2026-05-15 | 任务级定时提醒与任务输入/卡片 UI 重构 |
| v4.1.0 | 2026-05-11 | 微信公众号集成 + H5 移动端 |

---

## 常见查询入口

### 路由权限控制
- `SecurityConfig.java` — 按 HTTP method + URL 模式配置
- admin 接口统一前缀 `/admin/**`
- 访客角色（guest）只读，USER/ADMIN 可写
- 前端路由守卫在 `router/index.ts`

### 新增一个 API
1. 创建 DTO（`dto/` 包中已有的 DTO 类或内部 record）
2. Service 层实现业务逻辑，事务用 `@Transactional`
3. Controller 层接收请求，返回 `ApiResponse`
4. 在 `SecurityConfig.java` 中确认是否需要放开权限
5. 若返回类型为 `Map` 且暂不计划改为 DTO，加 `@Hidden` 注解避免 SpringDoc 潜在问题
6. **重新生成前端类型**：运行 `OpenApiGenerator` 测试 → `npm run gen-api`
7. **编写单元测试 + 集成测试**

### 新增一个数据库实体
1. 创建实体类（`entity/`），使用 MyBatis-Plus 注解
2. 创建 Mapper 接口（`mapper/`），继承 `BaseMapper`
3. 在 `schema.sql` 中添加 DDL
4. 确认 `MybatisPlusConfig` 的分页/自动填充/逻辑删除配置覆盖新实体

---

## 改进计划（v4.3.2 评估，2026-05-20）

基于全量代码扫描，按优先级排列的待处理项。

### P0 — Bug & 安全（必须修复）

| # | 问题 | 影响文件 |
|---|------|---------|
| 1 | **文件预签名无所有权校验** — 已修复：按当前用户 + 未删除任务校验 `task_images.url` 后才生成预签名 URL | `FileController.presign()`、`TaskImageMapper.countOwnedActiveByUrl()` |
| 2 | **legacy JWT 黑名单无 TTL** — 已确认旧 HS256 路径会按 access token 剩余有效期设置 Redis TTL；账号密码主链路已迁移到独立 `auth-server` | `AuthService.logout()` |
| 3 | **软删除未级联** — 已修复：普通删除进入回收站，手动清空或 30 天过期 purge 时同步清理子任务/图片/链接/标签关联 | `TaskMutationService`、`ReminderScheduler` |
| 4 | **冰淇淋常数重复定义** — 已修复：统一为 `AppConstants.MINUTES_PER_ICECREAM` | `TaskMutationService`、`TemplateService`、`DataService`、`AppConstants.java` |

### P1 — 高价值改进

- **任务拖拽排序**：已实现；Task 表加 `sort_order` 字段，首页同日期任务支持原生拖拽排序，后端 `PATCH /tasks/reorder` 持久化顺序。
- **任务优先级**（low/medium/high/urgent）：已实现；TaskItem 左边框配色 + 优先级徽标，TaskCompose/编辑态可选择优先级。
- **任务回收站**：已实现；30 天恢复窗口 + `@Scheduled` 定期硬删除；新增 `GET /tasks/trash`、`DELETE /tasks/trash/purge`，首页有回收站入口。
- **模板每日自动生成**：已实现；`ReminderScheduler` 加 `@Scheduled(cron = "0 5 0 * * *")` 为所有启用用户执行 generateToday。

### P2 — 体验优化

- **URL 状态持久化**：已实现；Vue Router query 同步首页 `date`、`filter`、`tagId`，刷新或分享链接后恢复当前任务视图。
- **快捷键**：已实现；新增 `composables/useHotkeys.ts`，首页支持 `Ctrl+K` 搜索、`Ctrl+Enter` 提交任务草稿、`D` 跳今日。
- **任务草稿自动保存**：已实现；`localStorage` 缓存 TaskCompose 文本、日期、运动、提醒、优先级、标签和链接草稿，下次打开恢复提示。
- **用户设置页**：新建 `views/SettingsView.vue`，路由 `/settings`，集成改密码。
- **管理后台增强**：系统总览统计（总用户/任务/今日活跃）+ 通知广播（向所有用户发 SYSTEM 通知）
- **邮件降级提示**：保留开发模式返回 `resetUrl` 的现有行为；生产环境需开启 `MAIL_ENABLED=true` 由 SMTP 发送邮件

### P3 — 新功能

- **任务重复周期**：Task 加 `recurrence` 字段，完成后自动在下个周期创建新任务
- **运动类型分类**：已实现；Task / TaskTemplate 加 `sport_type` 字段，新增/编辑/模板/复制/导入导出均保留分类，前端支持跑步、步行、骑行、力量、游泳、瑜伽、球类、其他，统计页按类型展示运动分布。
- **日历视图年月快速跳转**：已实现；`CalendarView.vue` 顶部新增年份/月选择器和跳转按钮，切换后加载对应月份并选中 1 日。
- **CSV 导出入口**：`DataModal.vue` 加 CSV 导出按钮（后端 `DataController` 已实现）
- **PWA 离线支持**：Vite PWA 插件 + Service Worker
- **Prometheus metrics**：`pom.xml` 加 `micrometer-registry-prometheus`，暴露 `/actuator/prometheus`

## Production release traceability (v5.2+)

- The single source of truth for the toDo release version is `todo-vue/package.json`. Run `scripts/prepare-release.ps1` to sync `todo-backend/pom.xml`, `todo-vue/package-lock.json`, and `CHANGELOG.md`.
- Production deployment must be based on a committed and tagged release. The default `deploy.ps1` path refuses a dirty working tree, a missing `v<version>` tag, or a tag that does not point at `HEAD`.
- `-AllowDirty` is an emergency-only override. It records `dirty=true` in `RELEASE.txt` and must be called out in handoff notes.
- `/usr/todo` on the server is intentionally not a git checkout. The release tarball carries `RELEASE.txt` with `version`, `commit`, `tag`, `buildTime`, and `commitVerifiedByPackager=true`; `deploy.sh` prints these values after unpacking.
- Production health/API verification is no longer a deployment gate. Do not run `/api/health` checks after deploy unless the user explicitly asks.

## Deployment update 2026-06-25

- toDo now deploys with a release-directory runtime layout instead of rebuilding app images on the server.
- Server layout: `/usr/todo/releases/<tag>-<timestamp>/` contains `backend/app.jar`, `frontend/dist/`, `frontend/nginx/default.conf`, and `RELEASE.txt`; `/usr/todo/current` is a symlink to the active release.
- `docker-compose.yml` keeps PostgreSQL, Redis, RabbitMQ, `todo-backend`, and `todo-frontend`, but app containers use fixed runtime images: `eclipse-temurin:17-jre-alpine` for the backend and `nginx:alpine` for the frontend. The app code is mounted from `/usr/todo/current`.
- `deploy.ps1` builds locally, packages only runtime artifacts plus deployment metadata, uploads to `/usr/todo/.incoming`, and then runs `/usr/todo/deploy.sh`.
- `deploy.sh` still performs the required production PostgreSQL snapshot, `pg_dump`, and container-side `pg_restore --list` verification before switching `current`.
- App rollout no longer runs `docker build` and no longer runs `docker compose down`; it recreates only `backend` and `frontend` with `docker compose up -d --no-deps --force-recreate backend frontend`. Shared middleware containers remain running.
- First-time PostgreSQL init files are now packaged under `/usr/todo/db/init/schema.sql` and `/usr/todo/create-auth-db.sh` because the server no longer needs the full source tree.

## Login visual direction and assets (2026-07-14)

- The sole login-page spec is `docs/specs/spec-login-soften-white.md`; despite the historical filename, it now defines the current “今天，也向前一步” page and supersedes the deep-space and CSS-island directions.
- `todo-vue/src/views/LoginView.vue` uses a real HTML login/registration form over a clean scenic image plate. Never use a generated screenshot containing fake inputs, labels, buttons, or other UI as the page background.
- Login background source variants live at `todo-vue/public/assets/login-training-bg.avif` and `.webp`; production rendering uses the versioned Qiniu CDN URLs under `https://img.5vvvl.top/todo/static/login/`. AVIF is preloaded and preferred, WebP is the fallback, and `#0758c9` is the network-independent solid-color fallback.
- CDN login assets use immutable one-year caching. Any pixel replacement must use a new versioned object name and update both `index.html` preload and `LoginView.vue` `<picture>` URLs together.
- The presentation must continue to use the existing Pinia auth actions and independent auth-server protocol (`appCode: "todo"`). Preserve registration, forgot-password navigation, token storage, refresh behavior, validation, and post-login routing.
- Respect `prefers-reduced-motion`, maintain keyboard-accessible native form controls, and keep the 390px mobile layout usable with vertical scrolling and no horizontal overflow.
- Keep `.account-panel-shell` as the positioning container. The `.scroll-seal` and clipped `.account-panel` paper card must remain sibling elements so the seal can extend above the card without being clipped on desktop or mobile.
- On desktop, keep the paper card height bounded and let `.panel-content` scroll internally so registration fields and the return-to-login control remain reachable inside the clipped card. At `max-width: 760px`, restore automatic card height and normal document scrolling.
