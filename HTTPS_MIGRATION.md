# 全站 HTTPS 迁移 Runbook

把 todo 从 `http://115.190.233.2:3000` 切到 `https://todo.5vvvl.top`。代码侧改动已合入（nginx 443 + compose 端口/证书挂载 + prod yml/docker-compose 的 https 默认值）；本文件是服务器侧的执行步骤。

## 前提

- 域名 `todo.5vvvl.top`（及 `5vvvl.top`）已 A 记录解析到 `115.190.233.2`。
- 服务器 80、443 端口未被其它进程占用（当前 compose 把前端从 `3000:80` 改为 `80:80` + `443:443`）。
- 能修改并重启外部 `todo-auth-server` 容器的 issuer 配置（**关键耦合点**）。

## 关键坑（务必先读）

1. **issuer-uri 两端必须逐字符一致**。后端校验 token 的 `iss` claim。本仓库 `auth.issuer-uri` 默认已改为 `https://todo.5vvvl.top/auth-server`，auth-server 签发 token 的 issuer **必须同步改成同一字符串**，否则全站 401。两端必须同一窗口一起切。
2. **证书先有，nginx 才能起**。nginx 配了 `ssl_certificate /etc/letsencrypt/live/todo.5vvvl.top/...`，文件不存在时 nginx 启动失败。首次必须先签发证书（见下，用临时 nginx 或 standalone）。
3. **七牛图床 HTTPS**：`https://img.5vvvl.top` 需在七牛后台开启 SSL，否则 https 页面里 presign 图链被浏览器按 mixed-content 拦截。

## 步骤

### 1. 首次签发证书（解决 chicken-and-egg）

webroot 目录（compose 已挂 `/data/certbot/www`）：

```bash
mkdir -p /data/certbot/www
```

用临时 standalone 签发（此时 80 端口需空闲，可先 `docker compose stop frontend` 或在旧 3000 架构上操作）：

```bash
# 安装 certbot（Debian/Ubuntu）
apt-get update && apt-get install -y certbot

# standalone 签发（占用 80，确保旧前端已停）
certbot certonly --standalone \
  -d todo.5vvvl.top -d 5vvvl.top \
  --email <你的邮箱> --agree-tos --no-eff-email
```

证书产出在 `/etc/letsencrypt/live/todo.5vvvl.top/`。

### 2. 拉起新架构

```bash
cd /usr/todo
# 同步代码后正常走部署脚本（会构建新前端镜像，含 443 nginx 配置）
bash deploy.sh
```

compose 已把 `/etc/letsencrypt` 和 `/data/certbot/www` 挂进前端容器。

### 3. 同步 auth-server issuer（与第 2 步同窗口）

修改 `todo-auth-server` 的 issuer 配置为 `https://todo.5vvvl.top/auth-server` 并重启。确认两端一致后再放流量。

### 4. 微信公众号后台

- 网页授权域名、JS 安全域名改为 `todo.5vvvl.top`（HTTPS）。
- OAuth 回调用的 `frontend-base-url` 后端已改为 https，无需再动代码。

### 5. 验证

```bash
curl -I https://todo.5vvvl.top/api/health                       # 200，证书有效
curl -I http://todo.5vvvl.top/                                  # 301 → https
curl -s https://todo.5vvvl.top/auth-server/actuator/health      # auth-server 健康
curl -s https://todo.5vvvl.top/auth-server/oauth2/jwks          # JWKS 可达
```

浏览器实测：登录（auth-server token 校验通过、无 401）、SSE 实时推送、图片 presign 显示、微信 OAuth 登录。

### 6. 证书自动续期

```bash
# crontab -e
0 3 * * * certbot renew --webroot -w /data/certbot/www --quiet \
  --deploy-hook "docker exec todo-frontend nginx -s reload"
```

> 续期改用 webroot 模式（不占 80），nginx 80 段已放行 `/.well-known/acme-challenge/`。

## 回滚

切换失败（如 issuer 不一致导致全站 401）时：
1. auth-server issuer 改回 `http://115.190.233.2:3000/auth-server`；
2. 本仓库用 `AUTH_ISSUER_URI`、`FRONTEND_BASE_URL` 环境变量覆盖回旧 http 值，compose `frontend.ports` 改回 `3000:80`，重新部署。

（所有 https 值都走环境变量，回滚无需改代码。）
