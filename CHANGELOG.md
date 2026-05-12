# Changelog

## v4.1 — 微信公众号集成 (2026-05-11)

### 新增功能
- **公众号 OAuth 登录** — `POST /auth/wechat-mp-login`，通过微信网页授权 code 换取 JWT
- **微信消息回调** — `WechatCallbackController`，支持服务器签名验证、关注回复、关键词查询
- **模板消息推送** — `ReminderConsumer` 接入公众号模板消息，已绑定用户收到每日任务提醒
- **用户多平台绑定** — `user_wechat_bindings.app_type` 字段区分 `miniprogram` / `mp`
- **登录页微信按钮** — `LoginView.vue` 新增绿色「微信一键登录」按钮 + OAuth 回调处理
- **移动端快捷入口** — 手机端底部新增模板/标签/备份/番剧/统计按钮栏
- **H5 轻量版** — 新建 `todo-h5/`（Vue 3 + Vant 4），MVP 完成

### 修复
- **日历 500 错误** — `CalendarView.loadMonth()` 月末日期改用 `new Date().getDate()` 计算
- **Swagger UI 报错** — `main.ts` 添加 `Object.hasOwn` polyfill（微信旧版 Chromium 兼容）
- **Masthead 图标不可见** — Bootstrap Icons 替换为内联 SVG（微信 WebView 不加载外部字体文件）
- **Masthead 移动端溢出** — 640px 以下改为横向滚动
- **TaskItem 信息溢出** — 640px 以下文字与元数据垂直堆叠

### 后端变更
| 文件 | 操作 |
|------|------|
| `controller/AuthController.java` | 新增 `wechatMpLogin()` 端点 |
| `controller/WechatCallbackController.java` | **新建** — 消息回调 |
| `service/AuthService.java` | 提取 `loginByWechatOpenid()` + 新增 `loginByWechatMp()` |
| `service/WechatApiService.java` | 新增 `mpCode2Token()`、`getMpUserInfo()` |
| `service/WechatCallbackService.java` | **新建** — 签名验证 + 消息处理 |
| `dto/WechatMpDto.java` | **新建** — 公众号 DTO |
| `entity/UserWechatBinding.java` | 新增 `appType` 字段 |
| `config/SecurityConfig.java` | `/wechat/callback`、`/auth/wechat-mp-login` 放行 |
| `mq/ReminderConsumer.java` | 接入模板消息推送 |
| `application.yml` | 新增 `mp-token`、`mp-reminder-template-id` |
| `upgrade-v4.3.sql` | **新建** — `app_type` 列迁移 |
| 4 个 `@WebMvcTest` 测试 | 新增 mock bean |

### 前端变更 (todo-vue)
| 文件 | 操作 |
|------|------|
| `views/LoginView.vue` | 新增微信登录按钮 + OAuth 回调处理 |
| `api/auth.ts` | 新增 `loginByWechatMp()` |
| `api/http.ts` | `/auth/wechat-mp-login` 加入公开路径 |
| `stores/auth.ts` | 新增 `loginByWechatMp()` action |
| `components/Masthead.vue` | 图标改内联 SVG + 移动端横向滚动 + 日期/用户名隐藏 |
| `components/TaskItem.vue` | 640px 移动端适配（堆叠布局） |
| `views/HomeView.vue` | 新增移动端快捷操作栏 |
| `views/CalendarView.vue` | 月末日期计算修复 |
| `main.ts` | `Object.hasOwn` polyfill |

### 新增文件 (todo-h5)
| 文件 | 说明 |
|------|------|
| `src/main.ts` | Vant 4 注册 |
| `src/App.vue` | Tabbar 导航 |
| `src/views/AuthView.vue` | 微信 + 账号双登录 |
| `src/views/HomeView.vue` | 任务列表 + 创建 |
| `src/views/StatsView.vue` | 数据统计 |
| `src/views/NotificationView.vue` | 通知中心 |
| `src/views/MeView.vue` | 个人信息 |
| `src/api/http.ts` | fetch 封装 + 自动 refresh |
| `src/api/auth.ts` | 登录 API |
| `src/api/task.ts` | 任务 API |
| `src/stores/auth.ts` | 认证状态 |
| `src/stores/task.ts` | 任务状态 |
| `Dockerfile` + `nginx/default.conf` | 生产部署 |

### 环境变量
```bash
WX_APP_ID=wxd442ff3bf0f03c7b        # 微信 AppID
WX_APP_SECRET=***                    # 微信 AppSecret
WX_MP_TOKEN=debug_token_2026         # 公众号回调 Token
WX_MP_REMINDER_TEMPLATE_ID=          # 模板消息 ID
```

### 数据库迁移
```sql
-- upgrade-v4.3.sql
ALTER TABLE user_wechat_bindings ADD COLUMN IF NOT EXISTS app_type VARCHAR(20) DEFAULT 'miniprogram';
COMMENT ON COLUMN user_wechat_bindings.app_type IS '绑定来源：miniprogram（小程序）、mp（公众号）';
```
