# Spec：RS256 主链路 token 撤销（jti 黑名单）— 占位

> 交付方 Claude → 执行方 Codex。状态：**已被取代** → 见 `auth-core/docs/specs/spec-resource-starter-hardening.md`（M2）。适用仓库：原计划 `toDo` + `auth-server`（跨仓）。
> 取代说明：评估 auth-core 时核实——RS256 token **已含 `jti` 且另含 `sid`**，auth-server 登出/全登出/admin 撤销已写 `auth:jwt:blacklist:<jti>` 与 `auth:session:revoked:<sid>` 两类 Redis 信号；缺口仅在资源侧 `auth-resource-starter` 不查这些信号。故撤销改在共享 starter 一处实现（资源侧加校验器读共享 Redis），跨 todo/sgs/note 一致，无需 todo 单独改。下方原占位内容仅留作背景。

## 目标

让 auth-server 签发的 RS256 access token 可在过期前被主动撤销（登出、盗用、改密、禁用），把当前"只能靠 `UserAccessGuard` 禁用整个用户 + 短 TTL 兜底"升级为按 token 粒度撤销。

## 当前缺口（现状）

- `JwksAuthFilter` 不查任何黑名单；RS256 token 在 TTL 内恒有效（TTL 已由 M1 收窄到 15min，但仍非即时撤销）。
- legacy `JwtAuthFilter` 有按 token 串的 Redis 黑名单，但仅 HS256 链路；RS256 主链路无对等机制。
- 主链路登出走 auth-server `/auth/refresh` 体系，access token 本身不被服务端作废。

## 依赖 auth-server（阻塞项）

1. **token 必须带 `jti` claim**：当前 RS256 token 是否已含唯一 `jti` 未知。无 `jti` 则无法按 token 粒度撤销 —— 这是**首要前置**，需先核 auth-server 签发逻辑。
2. **撤销信号来源**：登出/改密/禁用发生在 auth-server 还是各 app？需 auth-server 暴露撤销事件或撤销列表（见下方设计选项）。
3. **跨 app 影响**：auth-server 被 todo / note-reader / sgs-shanhetu 共用（issuer `https://todo.5vvvl.top/auth-server`）。撤销机制若放 auth-server 侧则 4 app 共享一致；若各 app 自维护则语义割裂。**这是核心架构决策。**

## 待定设计（两选一，开放）

**选项 A — 中心化（auth-server 维护撤销列表）**
- auth-server 在登出/改密/禁用时把 `jti`（或 user+签发时间阈值）写入撤销存储，并暴露查询端点或推送。
- 各 app 的 resource-server 过滤器校验 token 时查该列表。
- 优点：跨 4 app 一致、单一真相源；缺点：auth-server 改造大，各 app 增加一次校验依赖。

**选项 B — 各 app 本地 jti 黑名单（仿现有 HS256 做法）**
- todo 侧 `JwksAuthFilter` 接入 Redis 黑名单：登出时把当前 token 的 `jti` 写 `jwt:blacklist:rs256:<jti>`，TTL = token 剩余有效期；过滤器命中即拒。
- 但主链路登出当前走 auth-server，不经 todo 后端 —— 需新增 todo 侧登出钩子或由前端额外通知 todo，**语义上只覆盖 todo,不跨 app**。
- 优点：todo 侧自洽、改动小、不动 auth-server；缺点：仅 todo 生效，其它 app 仍不可撤销；与"共用 auth-server"的一致性目标相悖。

## 开放问题（敲定后才细化）

1. RS256 token 是否已含 `jti`？（核 auth-server）
2. 撤销一致性要求：必须跨 4 app 一致（→ A），还是 todo 单点够用（→ B）？
3. 撤销触发面：仅登出，还是含改密/管理员禁用/疑似盗用？
4. 存储与容量：撤销条目用 Redis（TTL 自动回收）即可，还是需持久化审计？

## 现阶段缓解（已生效，非本 spec）

`spec-security-hardening.md` M1 已把 access TTL 收窄到 15min，配合 `UserAccessGuard`（禁用用户即时拒访）作为过渡兜底。本 spec 解决的是"15min 窗口内的按 token 即时撤销"。

## 不阻塞的前置动作（可先做）

- 核 auth-server 签发的 RS256 token 是否含 `jti`、是否含 `iat`/`auth_time`（支持"某用户某时刻前全部失效"的粗粒度撤销）。这一步不依赖决策，可先查清楚回填到本 spec，再决定 A/B。
