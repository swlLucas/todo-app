# Spec：登录页「今天，也向前一步」

> 状态：**已完成，v5.3.5 修复注册态纸卡滚动**。更新日期：2026-07-14。适用仓库：`toDo`。
> 本文件是登录页的唯一视觉与实现 spec；此前的深空主题、柔化白色和海岛手绘 CSS 说明均已废止。

## 目标

按视觉样板「今天，也向前一步」重做 `todo-vue/src/views/LoginView.vue`。页面必须还原样板的海岛日落、左侧主标语、右侧卷轴纸张卡片与真实表单，不能把样板中包含假输入框的整页图片直接铺成背景。

## 视觉基准

- 构图：全屏 16:9 海岛日落，品牌位于左上、门户链接位于右上；主标语位于左侧天空；账号卡位于右侧。
- 色板：钴蓝 `#0758c9`、海军蓝 `#082b61`、暖纸白 `#fff8e6`、金黄 `#f6b52e`、朱红 `#d84b35`。
- 标语：`今天，也向前一步。`，下方用金黄笔触强调。
- 纸卡：暖色宣纸、深蓝描边、切角轮廓、顶部卷轴印章、右侧金色进度轨；输入框、按钮和所有文字均为真实 HTML。
- 登录文案：`登录你的修行计划`、`开始今天的修行`、`安全登录 · 账号由 5VVVL 统一守护`。
- 移动端：背景保持全屏裁切，标语居中置于卡片上方，卡片进入正常文档流，允许纵向滚动。
- 桌面端：纸卡高度受视口约束，注册态增加字段后由 `.panel-content` 内部滚动，确保提交按钮与“返回登录”始终可达。

## 背景资产

背景由 Codex ImageGen 根据样板生成纯场景底图，不含 Logo、标语、纸卡、表单、图标或其他 UI。

| 格式 | 仓库路径 | 七牛 CDN | 大小 |
|---|---|---|---:|
| AVIF | `todo-vue/public/assets/login-training-bg.avif` | `https://img.5vvvl.top/todo/static/login/login-training-bg-v1.avif` | 82,126 B |
| WebP | `todo-vue/public/assets/login-training-bg.webp` | `https://img.5vvvl.top/todo/static/login/login-training-bg-v1.webp` | 137,232 B |

- 尺寸：1672×941。
- `<picture>` 优先 AVIF、回退 WebP；`img` 使用 `fetchpriority="high"`。
- `todo-vue/index.html` preload AVIF，避免首屏背景延迟发现。
- CDN 对两个版本均返回正确 MIME、HTTP 200 与 `Cache-Control: public, max-age=31536000`。
- 图片加载失败时移除 `<picture>`，使用 `.login-page` 的纯色 `#0758c9` 回退；纯色回退不依赖远程资源。
- CDN 对象使用 `v1` 版本化路径；替换像素内容时必须提升版本号，不能覆盖长期缓存对象。

## 认证逻辑不变量

- 继续通过 `useAuthStore()` 调用 `authStore.login()` / `authStore.register()`，不绕过 `authApi`，不更改 auth-server `appCode: "todo"` 协议。
- 保留登录、注册、邮箱、可选邀请码、密码显示切换、字段校验、错误反馈和密码强度提示。
- 保留 `/forgot-password` 导航、成功后 `router.push('/')`、TokenStore 持久化与刷新逻辑。
- 样板的“记住我”按现有 TokenStore 始终持久化行为显示为已勾选且不可切换，避免制造未实现的会话模式。
- 所有表单控件为原生 HTML 控件，支持键盘 focus、autocomplete、错误 `role="alert"` 与清晰 label。

## 性能与无障碍

- 背景 `<picture>`、遮罩层与装饰均不进入可访问名称。
- 交互控件提供 `:focus-visible`，密码按钮提供动态 `aria-label` / `aria-pressed`。
- 遵循 `prefers-reduced-motion`。
- 首屏只请求一个浏览器支持的背景格式；AVIF preload 与 `<source>` URL 必须完全一致。

## 验收清单

- `npm run build` 通过。
- 桌面视口以 1440×900 检查：品牌、标语、纸卡均在首屏；卡片不遮挡左侧主视觉；真实表单可操作。
- 移动视口以 390×844 检查：无横向溢出，标语和卡片顺序正确，表单可纵向滚动，按钮触控尺寸合格。
- 登录/注册模式切换后字段、校验和提交逻辑仍可用。
- CDN AVIF/WebP 可访问；模拟图片错误时显示纯钴蓝回退。
- v5.3.4 首次上线后在生产验收中发现注册态底部控件被纸卡裁切；v5.3.5 以内部滚动热修。生产验收仅检查 `/login` 页面，不额外请求 `/api/health`。
