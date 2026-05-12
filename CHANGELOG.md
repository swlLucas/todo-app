# Changelog

本项目的所有重要变更均记录在此文件中。

格式遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)，
版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)（SemVer）。

## [Unreleased]

### Added
### Changed
### Fixed

## [4.1.0] — 2026-05-11

### Added
- 公众号 OAuth 登录 — `POST /auth/wechat-mp-login`，通过微信网页授权 code 换取 JWT
- 微信消息回调 — `WechatCallbackController`，支持服务器签名验证、关注回复、关键词查询
- 模板消息推送 — `ReminderConsumer` 接入公众号模板消息，已绑定用户收到每日任务提醒
- 用户多平台绑定 — `user_wechat_bindings.app_type` 字段区分 `miniprogram` / `mp`
- 登录页微信按钮 — `LoginView.vue` 新增绿色「微信一键登录」按钮 + OAuth 回调处理
- 移动端快捷入口 — 手机端底部新增模板/标签/备份/番剧/统计按钮栏
- H5 轻量版 — 新建 `todo-h5/`（Vue 3 + Vant 4），MVP 完成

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
