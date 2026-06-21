# 开发交付索引（Claude Code → Codex）

本目录存放 **Claude Code 产出、交给 Codex 实现的设计/开发交付文档**（spec）。接活口令「接活 toDo」时先看本索引。

## 约定

- **位置**：每个交付为 `spec-<主题>.md`，统一放在 `docs/specs/`。
- **单一信息源**：一个主题只维护一个 spec 文件；修订/review 以「第 N 轮」小节追加到文件末尾。
- **状态机**：`待开发` → `开发中` → `待review` → `已完成`。Codex 开工/完成更新状态；Claude review 通过置 `已完成`，未通过写回修订意见并改回 `待开发`/`开发中`。
- **分工**：Claude 只写 spec / review，不写实现代码、不部署；Codex 按 spec 实现 + 部署 + 生产验证。

## 索引

| Spec | 主题 | 状态 | 备注 |
|---|---|---|---|
| [spec-login-soften-white.md](spec-login-soften-white.md) | 登录页柔化白色（深色主题去刺眼）：标题去纯白渐变 + `--txt` 降亮 + 轨道核/星空降亮 | 已完成 | Claude review 通过：4 项精确匹配、无范围外改动、守住强调色/布局；build 由 Codex 确认 |
| [spec-remove-wechat.md](spec-remove-wechat.md) | 微信功能整体移除 + 删除废弃客户端（公众号/小程序/H5 入口全退役）+ 僵尸用户软禁用 | 已完成 | Claude review 通过：§0–§6 全吻合；唯一偏离（SecurityConfig 保留 permitAll 求 404）系修正本 spec §2↔§4 矛盾，采纳为更优解；build/部署/生产验证由 Codex 确认 |
| [spec-security-hardening.md](spec-security-hardening.md) | 安全加固（风险评估转化）：H2 端口收环回 / M2 prod 关 swagger / L3 alg 精确判别 / H1 prod 关 HS256 信任 / L2 DB 默认本地 / M1 TTL 收窄 | 已完成 | Claude review 通过：6 项精确落地、零偏离；jti 撤销与 L1 单列/不落地；build/部署/生产验证由 Codex 确认 |
| [spec-rs256-jti-revocation.md](spec-rs256-jti-revocation.md) | RS256 主链路 token 撤销（jti 黑名单）— 占位 | 已被取代 | 移交 `auth-core/docs/specs/spec-resource-starter-hardening.md`（M2）：核实 token 含 jti+sid、auth-server 撤销信号已就绪，改在共享 starter 一处实现 |
| [spec-prod-git-governance.md](spec-prod-git-governance.md) | 生产可追溯发布治理：版本号三处对齐（health/package.json/tag）+ 产物内嵌 version+commit 清单 + 部署前置纪律（拒脏树/无 tag） | 待review | 第 2 轮收口完成：修复 prepare-release POM UTF-8 腐蚀、加 `.gitattributes` 固定 shell LF、收紧 `commitVerifiedByPackager`，补修 RELEASE CRLF 兼容；提交 `2f49ccb` + `909ad0c`，tag `v5.2.0` 指向 `909ad0c` 并已部署。生产 health 返回 `version=5.2.0`、`commit=909ad0c8a5f7a07641fa76991e28f93f3893db4e`、`tag=v5.2.0` |
