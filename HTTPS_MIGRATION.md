# HTTPS issuer 迁移 Runbook（auth-server 4-app 协调切换）

## 背景（真实拓扑）

面向浏览器的 HTTPS 早已由**宿主机 nginx** 完成：宿主 nginx 在 443 用共享证书 `5vvvl-subs` 终止 TLS，反代到容器 `127.0.0.1:3000`（todo-frontend）。容器**不是** TLS 边缘，维持 `3000:80` 即可，无需在容器内放证书或抢 80/443。

唯一遗留的“非 https”是 **auth-server 的 issuer**：

```
auth-server openid-config issuer = http://115.190.233.2:3000/auth-server
```

后端用 `JwtValidators.createDefaultWithIssuer(issuer)` 校验 token 的 `iss`，配置值必须与 token 内 `iss` **逐字符相等**。

## Blast radius（关键）

`todo-auth-server` 被 **4 个 live 应用**共用，issuer 改了必须同改同重启，漏一个那个 app 立刻 401：

| 应用 | 运行方式 | issuer 配置位置 | 重启方式 |
|---|---|---|---|
| auth-server（源） | docker compose | `/usr/auth-server/auth-server.env` → `AUTH_ISSUER_URI` | `cd /usr/auth-server && docker compose up -d --force-recreate` |
| todo-backend | docker compose | 本仓库 `AUTH_ISSUER_URI`（compose 默认 https） | `deploy.ps1` 或 compose recreate |
| note-reader | 宿主 jar（systemd） | `/usr/noteReader/shared/note-reader.env` → `AUTH_ISSUER_URI` | `systemctl restart note-reader-backend` |
| sgs-shanhetu | 宿主 jar（systemd） | `/usr/sgs-shanhetu/shared/sgs-shanhetu.env` → `AUTH_ISSUER_URI` | `systemctl restart sgs-shanhetu-backend` |

`auth-admin`(5177)、`translate-*` 无 auth env，不校验 token，**不涉及**。

新 issuer 取 **`https://todo.5vvvl.top/auth-server`**（已验证容器内/宿主均可经 https hairpin 拉到 JWKS）。

> 代价：Spring Authorization Server 改 issuer 后，旧 `iss=http` 的 access token 全部失效，所有 app 用户被迫重新登录（持有有效 refresh token 的可经 401→refresh 自愈）。选低峰窗口执行。

## 执行顺序

```bash
# 0. 备份
cp /usr/auth-server/auth-server.env{,.bak.$(date +%Y%m%d_%H%M%S)}
cp /usr/noteReader/shared/note-reader.env{,.bak.$(date +%Y%m%d_%H%M%S)}
cp /usr/sgs-shanhetu/shared/sgs-shanhetu.env{,.bak.$(date +%Y%m%d_%H%M%S)}

# 1. 改 issuer（三处 AUTH_ISSUER_URI → https://todo.5vvvl.top/auth-server）
sed -i 's#^AUTH_ISSUER_URI=.*#AUTH_ISSUER_URI=https://todo.5vvvl.top/auth-server#' \
  /usr/auth-server/auth-server.env \
  /usr/noteReader/shared/note-reader.env \
  /usr/sgs-shanhetu/shared/sgs-shanhetu.env

# 2. 重建 auth-server，确认 openid-config 已是 https
cd /usr/auth-server && docker compose up -d --force-recreate
curl -s https://todo.5vvvl.top/auth-server/.well-known/openid-configuration | grep -o '"issuer":"[^"]*"'

# 3. 重启 note / sgs
systemctl restart note-reader-backend sgs-shanhetu-backend

# 4. 部署 todo（带 https issuer 的新镜像 + 安全加固）
#   本机执行： .\deploy.ps1 -Version v5.0.0
```

## 验证

```bash
# issuer 已 https
curl -s https://todo.5vvvl.top/auth-server/.well-known/openid-configuration | grep -o '"issuer":"[^"]*"'
# todo 健康
curl -s https://todo.5vvvl.top/api/health
# note / sgs 健康
systemctl is-active note-reader-backend sgs-shanhetu-backend
```

浏览器实测：todo / note / sgs 重新登录 → token `iss` 为 https → 受保护接口 200。

## 回滚

每个 app 的 issuer 改回 `http://115.190.233.2:3000/auth-server`，按相同顺序重建/重启；todo 用 `AUTH_ISSUER_URI` 环境变量覆盖回 http 后 compose recreate（无需改代码）。env 备份在各自 `.bak.<ts>`。
