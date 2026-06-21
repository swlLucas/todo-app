# Spec：toDo 生产可追溯发布治理（版本/git/生产对齐）

> 交付方 Claude → 执行方 Codex。状态：**待review**。适用仓库：`toDo` + 服务器 `/usr/todo`。
> 来源：2026-06-21 部署核查发现 toDo 生产与 git 长期脱节。⚠️ 涉及生产部署流程改造，按部署纪律等用户明确指令后执行；每步可回滚。

## 背景：三处版本号互不一致

2026-06-21 部署核查实测：

| 来源 | 版本 |
|---|---|
| 生产 `https://todo.5vvvl.top/api/health` → `data.version` | `4.4.2` |
| 本地 + 服务器 `todo-vue/package.json` | `4.4.6` |
| git 最新 tag | `v5.0.0` |

且 `/usr/todo` **不是 git 工作区**（`git rev-parse` 报 not a repository）。当前生产部署链是「本地脏工作区 `mvn package`/`npm run build` → tar → scp → 远端 `tar` 覆盖 `/usr/todo` → `deploy.sh` 重建 Docker」。后果：

1. **线上跑的是未提交二进制**：微信移除/安全加固/登录柔化等改动只在本地脏工作区，从工作区直接构建上线，git 无对应 commit；本地工作区一旦 reset，线上源码即丢失。
2. **版本号是装饰品**：health/`package.json`/tag 三者各说各话，无法据任一判断生产真实跑的是哪份代码。
3. **与 2026-05-16 数据事故同源**：那次根因是 dev/prod/git 视角脱节（数据侧）；本项是同病的代码侧，治不好就会反复踩。

## 目标

让 toDo 生产**可追溯**：任一时刻能从 `/api/health` 的版本号反查到唯一 git commit/tag，且该 tag 对应的构建产物即线上运行字节。不引入新部署平台，最小改造现有 `deploy.sh`/`deploy.ps1` 链。

## 决策（已敲定 2026-06-21）

1. **版本号单一信息源 = `todo-vue/package.json`**。后端 health version 与 git tag `v<x.y.z>` 都从它派生；发布脚本读 `package.json` 版本，注入后端构建产物，并据此打 tag。后端不再手填版本。
2. **`/usr/todo` 不纳入 git，采用方案 B**：保持现有 tar 同步 + Docker 重建链，**不在生产引入 git 工作区/凭证**；改为在产物内嵌 `version+commit` 清单，`deploy.sh` 部署前校验该 commit 存在于 git、部署后校验线上 version/commit 与发布 tag 一致。

## 任务

### 任务 1：版本号三处对齐 + 单一信息源
- 版本源 = `todo-vue/package.json`（决策 1）。`prepare-release`（或新建脚本）读其版本，一次性同步：后端构建产物 version、`CHANGELOG.md`、git tag `v<x.y.z>`。
- 后端 `HealthController` 的 version 必须来自构建期注入（如 Maven resource filtering 写 `pom.xml` `${project.version}`，而 `pom.xml` version 由发布脚本从 `package.json` 同步，或用 `build-info`），不再手填。
- 先把当前漂移止血：取真实且 ≥ 线上的版本 `5.2.0`（对齐本轮微信移除迁移 `V5_2`），`package.json`/后端 version/`CHANGELOG.md` 统一写 `5.2.0`，提交并打 `v5.2.0`。

### 任务 2：产物可追溯清单（方案 B，不在生产放 git）
- `mvn package`/`npm run build` 产物或 tar 包内放 `RELEASE.txt`，并给 `/api/health` 增 `commit` 字段：含 `version`、`git commit sha`、`git tag`、`build time`。生产仍只收 tar，不 clone 仓库、不放凭证。
- `deploy.sh` 部署前校验：tar 内 `RELEASE.txt` 的 commit 必须存在于 git（拒绝部署「无对应 commit」的产物），并在部署日志打印上线的 version+commit。
- 部署后 `curl /api/health` 的 version（及 commit）必须等于本次发布 tag/commit，否则部署判失败。

### 任务 3：发布前置纪律（写入 deploy 脚本 + 文档）
- `deploy.ps1`/`deploy.sh` 增加前置检查：工作区干净（或显式 `-AllowDirty` 仅应急）、HEAD 打了对应 tag、版本三处一致；不满足拒绝部署。对齐 note-py `deploy.ps1` 已有的「拒绝脏树/未同步」纪律。
- 文档（`CLAUDE.md`/`AGENTS.md`）写明：toDo 生产发布必须基于已 commit+tag 的产物，禁止从脏工作区直接 tar 上线；`/usr/todo` 与 git 的关系（决策点 2 结论）固化成文。

## 验收
- `curl https://todo.5vvvl.top/api/health` 的 `version`（含 `commit` 若加）== 当前发布 tag/commit。
- `package.json` / 后端 version / git tag 三处一致。
- 脏工作区或无 tag 时 `deploy` 被拒（应急 `-AllowDirty` 除外）。
- 部署日志可见上线 version+commit；tar 内 commit 不在 git 时部署中止。

## 不在本 spec 范围
- 共享 PG/Redis 库级隔离、密钥集中管理（架构层长期项）。
- 把 `/usr/todo` 全量迁到 CI/CD 流水线（如需另立项）。

---

## 第 1 轮 review（Claude，2026-06-21，状态保持「开发中」，不进待review）

实现设计扎实，三个 task 与 spec + 两个已敲定决策逐条对得上。但有一个老问题复发 + 两个真 bug，**验收过不了**，不得置 `待review`/`已完成`。

### 已正确落实（核对通过）
- **Task 1**：`prepare-release.ps1` 读 `package.json` 同步 pom/lock/CHANGELOG；`HealthController` 改用 `BuildProperties`（版本来自 build-info）；pom `build-info` 的 `additionalProperties` 注入 `${git.commit}`/`${git.tag}`，`<properties>` 给 `dev` 兜底；`deploy.ps1` 构建时 `-Dgit.commit/-Dgit.tag` 传入。源码已对齐 5.2.0。✅
- **Task 2**：`RELEASE.txt`（version/commit/tag/buildTime/dirty/commitVerifiedByPackager）；`/api/health` 增 commit/tag/buildTime；`deploy.sh` 强制 RELEASE.txt + 必填键 + `commitVerifiedByPackager=true`，有 git 时 `git cat-file -e` 校验 commit、非 git 仓信任标记（符合决策 B）；重启后本地 health 校验 version/commit/tag。✅
- **Task 3**：`Assert-GitReleaseReady` 拒脏树/拒无 tag/拒 HEAD≠tag，`-AllowDirty` 记 `dirty=true`；`Assert-VersionAlignment` 校验 pom/lock==package.json；`deploy.ps1` 外部 health 复核；文档已写入。✅

### 🔴 阻断项
1. **写了没提交、没部署**：生产 `/api/health` 仍为 `4.4.2`、无 commit/tag/buildTime 字段，工作区 36 文件全未提交。**§验收第 1 条直接 FAIL**，治理目标在生产未生效。
2. **`prepare-release.ps1` 损坏 pom.xml UTF-8 中文（已发生）**：`Update-PomVersion` 用 `[xml] Get-Content -Raw`→`.Save()` 全量回写，本机按 ANSI 读 UTF-8，已把 [`pom.xml`] build-info 注释腐蚀成 mojibake（`鐢熸垚 … 锛屼緵 … 娉ㄥ叆`，原「生成…，供…注入」）。每次发版再腐蚀一次。**修法**：只对 `<version>` 做 regex 替换，或读写显式 `-Encoding utf8` 且不走 XmlWriter 全量重排。

### 🟡 真 bug（部署会炸）
3. **`core.autocrlf=true` 且无 `.gitattributes`**：deploy.sh 现在恰好是 LF（刚写、未过 git 往返）能跑；下次 `git checkout` 会转 CRLF，tar 工作副本上 Linux → `#!/bin/bash\r`/`set -euo pipefail\r` 报错。`deploy.sh`/`create-auth-db.sh`/`restore-drill.sh` 全中招。**修法**：加 `.gitattributes`：`*.sh text eol=lf`。

### 🟡 小问题
4. **CHANGELOG 自动文案写死通用句**（“Added traceable release metadata…”），v5.2.0 主体是微信移除/安全加固，生成的用户日志文不对题。`Update-Changelog` 应留空待人工填或不硬写。
5. **`commitVerifiedByPackager=true` 无条件写**（连 `-AllowDirty`/untagged 也 true），非 git 仓服务器只靠此标记放行，名实不符。建议仅当无脏树+tag 存在+HEAD==tag 时才置 true，否则 false 让 deploy.sh 严格拒绝。

### 收口动作（交 Codex）
1. 修 bug 2（pom UTF-8）+ bug 3（`.gitattributes` eol=lf）。
2. 修正 CHANGELOG 文案、收紧 `commitVerifiedByPackager` 语义。
3. **提交全部在产改动**（微信移除/安全加固/登录柔化 + 本治理），`prepare-release` 后打 `v5.2.0`、push。
4. 走新链 `deploy.ps1` 部署——此次 deploy **同时闭环** 本 governance spec 与 toDo 那 3 个 `已完成` spec 的真实上线。
5. 验收：`curl https://todo.5vvvl.top/api/health` 返回 `version=5.2.0` + 正确 `commit`/`tag`/`buildTime`，三处版本一致，脏树/无 tag 被拒。

完成并回填后 Claude 复核置 `已完成`。

## 第 2 轮收口部署结果（Codex，2026-06-21，状态置「待review」）

### 修复内容

- `scripts/prepare-release.ps1`：`Update-PomVersion` 改为 UTF-8 no BOM 文本读取 + regex 只替换项目 `<version>`，不再用 `[xml] ... Save()` 全量回写；已恢复 `todo-backend/pom.xml` 中被腐蚀的中文注释。
- `.gitattributes`：新增 `*.sh text eol=lf`，覆盖 `deploy.sh`、`create-auth-db.sh`、`restore-drill.sh`，避免 `core.autocrlf=true` 下 shell 脚本 checkout 成 CRLF。
- `CHANGELOG.md`：恢复 UTF-8 正文，并把 `v5.2.0` 文案改为微信退役 + 生产追溯治理 + 安全/登录收口的真实发布说明。
- `deploy.ps1`：`commitVerifiedByPackager` 仅在工作区干净、tag 存在且 tag 指向 HEAD 时为 `true`；`RELEASE.txt` 改为 LF 写出。
- `deploy.sh`：读取 `RELEASE.txt` 时去掉 `\r`，兼容历史/Windows 生成的 CRLF manifest。

### 提交与版本

- 主发布提交：`2f49ccb`（微信退役、安全/登录/治理全部在产改动）
- 部署链补丁：`909ad0c`（RELEASE manifest LF + CRLF 兼容）
- tag：`v5.2.0`，当前指向 `909ad0c8a5f7a07641fa76991e28f93f3893db4e`
- 已 push：`main` 与 `v5.2.0`

### 本地验证

- `scripts/prepare-release.ps1 -Version 5.2.0`：通过；POM 与 CHANGELOG 未再出现 mojibake。
- `mvn test`：125 tests，0 failures，0 errors。
- `npm run build`：通过；仅保留 Vite/legacy/chunk 体积警告。
- `deploy.ps1 -DryRun`：
  - dirty 工作区时拒绝部署：`Refusing deploy from dirty working tree...`
  - commit+tag 后通过，输出 `version=5.2.0, commit=909ad0c..., tag=v5.2.0, dirty=False`

### 生产部署与验收

- 部署命令：`.\deploy.ps1`
- 部署链路：本地构建后端/前端 → 打包 tarball → 上传 `/usr/todo` → 远端 `deploy.sh` 备份生产库并重建 Docker。
- 生产库上线前快照：
  - `users=1, max_created_at=2026-05-10 15:36:01.350373`
  - `tasks=43, max_created_at=2026-06-16 12:37:39.793546`
  - `audit_logs=135, max_created_at=2026-06-16 12:37:39.882819`
- 备份文件：`/usr/todo/backups/postgres/todo_db_20260621_131426.backup`
- 远端 `RELEASE.txt`：

```text
version=5.2.0
commit=909ad0c8a5f7a07641fa76991e28f93f3893db4e
tag=v5.2.0
dirty=false
commitVerifiedByPackager=true
```

- 生产 health：

```json
{
  "code": 200,
  "message": "ok",
  "data": {
    "version": "5.2.0",
    "commit": "909ad0c8a5f7a07641fa76991e28f93f3893db4e",
    "tag": "v5.2.0",
    "status": "UP"
  }
}
```

- `docker compose ps`：`todo-backend`、`todo-frontend`、`todo-postgres`、`todo-redis`、`todo-rabbitmq` 均 running/healthy（frontend running）。

### 结论

验收项已闭环：生产 health / package version / git tag 三处一致；部署日志与 `RELEASE.txt` 可追溯到唯一 commit；脏树部署默认拒绝；本次部署也同时把微信退役、安全加固、登录页柔化三个已完成 spec 的代码真实上线。
