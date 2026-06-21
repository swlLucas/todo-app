# Spec：toDo 安全加固（风险评估转化）

> 交付方 Claude → 执行方 Codex。状态：**已完成**。适用仓库：`toDo`。
> 来源：对 toDo 的安全风险评估。本 spec 把评估结论转为可执行条目，按优先级排。微信已退役（见 `spec-remove-wechat.md`），相关语境已据此更新。

## 决策点（已确认，按默认全做）

1. **H1 修法**：采「prod 关闭 HS256 信任」（标志 gate 验证侧，不动 `JwtUtil`/dev）。✓
2. **M1 TTL**：access token 2h → 15min；jti 撤销需 auth-server 配合，不在本 spec，单列延后。✓
3. **M2 swagger**：prod 关闭 api-docs/swagger-ui（`springdoc.*.enabled=false`），dev 不动。✓
4. **L2**：默认 `DB_HOST=localhost`，远程须显式覆盖。**L1** 仅标记、不落地。✓

---

## P0 — 低风险高价值，建议立即

### H2 前端容器 3000 端口明文公网暴露
- **现状**：`docker-compose.yml:111` frontend `"3000:80"`，绑 `0.0.0.0` → `http://115.190.233.2:3000/api/...` 明文直连，绕过宿主 nginx 的 TLS/HSTS/`pv` 准入闸门/安全头。其它基础设施（PG/Redis/RabbitMQ）均已绑 `127.0.0.1`，唯独 frontend 漏。
- **改法**：`docker-compose.yml` frontend ports 改为 `"127.0.0.1:3000:80"`。公网只经宿主 nginx 443 进。
- **验证**：`curl http://115.190.233.2:3000/` 连接被拒；`https://todo.5vvvl.top/` 仍 200。

### M2 Swagger / OpenAPI 生产匿名公开
- **现状**：`SecurityConfig.java:65` permitAll `/v3/api-docs/**`、`/swagger-ui/**`、`/swagger-ui.html`，`application-prod.yml` 无 gate → 全 API 面对匿名公开。
- **改法（默认）**：`application-prod.yml` 增 `springdoc.api-docs.enabled: false` + `springdoc.swagger-ui.enabled: false`，prod 端点直接 404（permitAll 随之无害，无需改 SecurityConfig）。dev 不动。
- **备选**：若 prod 需保留文档，改为把这三个 matcher 收到 `hasRole("ADMIN")`。
- **验证**：prod `curl https://todo.5vvvl.top/api/v3/api-docs` 返回 404；dev 仍可访问。

### L3 looksLikeRs256 判别式过宽
- **现状**：`JwksAuthFilter.java:100` `return json.contains("\"RS256\"") || json.contains("RS256");`，第二个子句匹配 payload 任意位置的 `RS256`。
- **改法**：仅解析 JWT header 的 `alg` 字段并精确判等 `"RS256"`（用已有 Jackson `ObjectMapper` 解析 header JSON 取 `alg`，而非字符串 contains）。纯健壮性，不可被利用（两 filter 各用不同密钥、各认各算法），但应收紧。
- **验证**：RS256 token 仍走 JWKS 链；构造 payload 含 "RS256" 字样的 HS256 token 不再被误判进 JWKS 链。

---

## P1 — 需小幅设计，目标明确

### H1 legacy HS256 信任面（微信退役后强化）
- **现状**：`SecurityConfig.java:91` 始终注册 `JwtAuthFilter`，对任意合法 HS256 token 在所有路由授权，role 取自 token claim。微信退役后，**prod 端已无任何合法 HS256 签发方**（本地密码链路 prod 关闭、微信已删），`JwtAuthFilter` 在 prod 纯剩攻击面：`JWT_SECRET` 泄露即可伪造 `{uid, role:admin}` → 全站管理员接管。
- **改法（默认，最小改动）**：`JwtAuthFilter` 注入 `app.auth.local-password-enabled` 标志；为 false 时 `doFilterInternal` 直接 `chain.doFilter` 透传不认证。prod（false）→ HS256 永不被认证，攻击面归零；dev（true）→ 本地密码登录照常。
  - 签发侧已天然 gated：`register`/`login`/`refresh` 均经 `requireLocalPasswordEnabled()`，prod 返回 403，不签 HS256。故只需补**验证侧** gate。
  - 不动 `JwtUtil`/`issueTokens`（dev 仍用）。
- **验证**：prod 用任意 HS256 token 请求业务接口返回 401（不被认证）；dev 本地密码登录后 HS256 token 正常访问。

### L2 开发默认连生产机上的 todo_db_dev
- **现状**：`.env` `DB_HOST=115.190.233.2`（生产服务器），本地开发默认直连远程开发库 `todo_db_dev`，与生产同机；2026-05-16 数据覆盖事故根因之一，现仅靠流程规则约束。
- **改法**：`.env.example` 与文档默认值改 `DB_HOST=localhost`；连远程库须显式覆盖。把"默认本地、远程需显式"从流程约束变成配置默认。
- **验证**：克隆后未改 `.env` 启动只连本地 PG，不触达 `115.190.233.2`。

---

## P2 — 需更大协调 / 仅标记

### M1 RS256 主链路无 token 撤销
- **现状**：`JwksAuthFilter` 不查黑名单（`JwtAuthFilter` 查了）；access TTL = 7200000ms/2h（`application-prod.yml:91`）。主链路登出/token 被盗后，撤销只能靠禁用整个用户，单 token 在 2h 窗口内仍有效。
- **改法**：
  - **本 spec 内（todo 侧，立即）**：access TTL 降到 900000ms/15min（确认后改两处 yml），靠已有 refresh 续期收窄窗口。
  - **延后（需 auth-server 配合，单列立项）**：JwksAuthFilter 接入按 `jti` 的黑名单 + auth-server 暴露撤销列表；本 spec 不含。
- **验证**：登录后 token 15min 过期、refresh 正常续期。

### L1 单机单点 + .env 集中全密钥（仅标记，不落地）
- 115.190.233.2 跑 DB/Redis/MQ/全部 app + 共用 auth-server，单 `.env` 含 DB/Redis/OSS/JWT 全套，宿主沦陷=全盘。基础设施已绑环回（好），但密钥爆炸半径仍是单文件单机。属架构/运维议题，**不在本 spec 落地**；建议长期按用途分文件 + 最小权限 + docker secrets，由运维侧另议。

---

## 已确认良好（评估时核过，无需动）
- `UserAccessGuard.canAccess` 正确处理 null uid；PG/Redis/RabbitMQ 全绑 127.0.0.1；CORS prod 显式白名单无 `*`；JWKS 真实 RS256 验签；prod 关本地密码链路；密码 BCrypt；重置令牌 15min + 防枚举；登出黑名单按剩余 TTL。

## 总验证
- `mvn clean package` 编译 + 测试过。
- 起服务核 H1（prod HS256 不被认证 / dev 正常）、H2（3000 公网拒连）、M2（prod 文档 404）、M1（15min 过期 + refresh）、L3（alg 精确判别）。
- 各项改动互相独立，可分条 commit。

---

## 第 1 轮 review（Claude，通过）

逐条对码核实，6 项全部精确落地，**零偏离**：

| 项 | 核验点 | 结果 |
|---|---|---|
| H2 | `docker-compose.yml` frontend `127.0.0.1:3000:80` | ✅ |
| M2 | `application-prod.yml` `springdoc.api-docs.enabled=false` + `swagger-ui.enabled=false` | ✅ |
| L3 | `JwksAuthFilter.looksLikeRs256` 改为 `objectMapper.readTree` 取 `alg` 精确判等 `"RS256"` | ✅ |
| H1 | `JwtAuthFilter` 注入 `app.auth.local-password-enabled`，false 时透传不认证（prod 攻击面归零 / dev 不变）；`JwtUtil`/`issueTokens` 未动 | ✅ |
| L2 | `.env.example` `DB_HOST=localhost` | ✅ |
| M1 | 两处 yml `access-token-expire-ms=900000`（15min） | ✅ |

延后/不落地项正确未动：jti 撤销（见 `spec-rs256-jti-revocation.md`）、L1（仅标记）。`mvn package`/部署/生产验证由执行方 Codex 确认，本侧按结构无残留断点采信（`JwksAuthFilter` 新增 `objectMapper` 引用若缺字段则编译不过，build 通过即覆盖）。
