# Todo App 一键部署脚本（PowerShell）
# 用法：在项目根目录运行  .\deploy.ps1 [-Version <version>]
#
# 流程：
#   0. 检查 git 工作区是否干净 + 确认版本号
#   1. 本地构建 jar + 前端 dist
#   2. 用 tar 打包成 slim tarball（排除 node_modules / .git / source / .idea 等约 160MB）
#   3. scp 上传 tarball 到 /usr/todo/（约 50MB）
#   4. ssh 远端：解压 → 跑 deploy.sh
#   5. 部署成功后打 git tag

param(
  [string]$Version = ""
)

$ErrorActionPreference = 'Stop'
$ProjectName = 'toDo'             # 本地目录名
$RemoteHost  = 'root@115.190.233.2'
$RemoteBase  = '/usr/todo'

# ---- 0. 版本检查 ----
Push-Location D:/ClaudeCodeProject/toDo

# 非交互模式（PS 用 -NonInteractive 或在 CI 中跑）下，所有 Read-Host 默认放行（"y"）
$Interactive = [Environment]::UserInteractive -and -not $Host.Name.Contains('NonInteractive')

function Confirm-Or-Default([string]$prompt, [string]$default = 'y') {
  if (-not $Interactive) {
    Write-Host "$prompt [non-interactive: $default]" -ForegroundColor DarkGray
    return $default
  }
  return Read-Host $prompt
}

$gitStatus = git status --porcelain
if ($gitStatus) {
  Write-Host "WARNING: Git working tree is not clean:" -ForegroundColor Yellow
  Write-Host $gitStatus
  $confirm = Confirm-Or-Default "Continue anyway? (y/n)"
  if ($confirm -ne 'y') { Pop-Location; exit 1 }
}

$currentVer = git describe --tags --abbrev=0 2>$null
if (-not $currentVer) { $currentVer = "v0.0.0" }
Write-Host "Current version: $currentVer" -ForegroundColor Cyan

if (-not $Version) {
  if ($Interactive) {
    $Version = Read-Host "Enter new version (e.g. v4.2.0, press Enter to skip tagging)"
  } else {
    Write-Host "No -Version specified and shell is non-interactive; will skip tagging." -ForegroundColor DarkGray
  }
}

# Tag 已存在则提示并跳过（防止覆盖手动 commit 出的 release）
$tagExists = $false
if ($Version) {
  git rev-parse -q --verify "refs/tags/$Version" *> $null
  if ($LASTEXITCODE -eq 0) {
    Write-Host "Tag $Version already exists; will skip release commit + retag." -ForegroundColor DarkGray
    $tagExists = $true
  }
}

if ($Version -and -not $tagExists) {
  # CHANGELOG 检查：看最近 10 个 commit 中是否动过 CHANGELOG.md（覆盖"已 commit 但未 tag"的情形）
  $changelogTouched = git log -10 --name-only --pretty=format: -- CHANGELOG.md | Where-Object { $_ -match 'CHANGELOG\.md' }
  $changelogDirty = git diff HEAD -- CHANGELOG.md
  if (-not $changelogTouched -and -not $changelogDirty) {
    Write-Host "WARNING: CHANGELOG.md has no changes in the last 10 commits or working tree." -ForegroundColor Yellow
    $confirm = Confirm-Or-Default "Continue without changelog update? (y/n)"
    if ($confirm -ne 'y') { Pop-Location; exit 1 }
  }
}

Pop-Location

# ---- 1. 本地构建后端 ----
Write-Host "===== [1/5] 本地构建后端 =====" -ForegroundColor Cyan
Push-Location todo-backend
mvn clean package -DskipTests -q
if ($LASTEXITCODE -ne 0) { Pop-Location; exit 1 }
Pop-Location

# ---- 2. 本地构建前端 ----
Write-Host "===== [2/5] 本地构建前端 =====" -ForegroundColor Cyan
Push-Location todo-vue
npm run build
if ($LASTEXITCODE -ne 0) { Pop-Location; exit 1 }
Pop-Location

# ---- 3. 打包 slim tarball ----
Write-Host "===== [3/5] 打包 slim tarball =====" -ForegroundColor Cyan
$Tarball = "${ProjectName}.tar.gz"
if (Test-Path $Tarball) { Remove-Item $Tarball }

Push-Location ..
tar `
    --exclude="$ProjectName/todo-vue/node_modules" `
    --exclude="$ProjectName/todo-vue/.vite" `
    --exclude="$ProjectName/todo-backend/target/classes" `
    --exclude="$ProjectName/todo-backend/target/test-classes" `
    --exclude="$ProjectName/todo-backend/target/generated-sources" `
    --exclude="$ProjectName/todo-backend/target/maven-archiver" `
    --exclude="$ProjectName/todo-backend/target/maven-status" `
    --exclude="$ProjectName/todo-backend/target/surefire-reports" `
    --exclude="$ProjectName/todo-backend/target/*.original" `
    --exclude="$ProjectName/.git" `
    --exclude="$ProjectName/.idea" `
    --exclude="$ProjectName/.vscode" `
    --exclude="$ProjectName/.agents" `
    --exclude="$ProjectName/.claude/worktrees" `
    --exclude="$ProjectName/backups" `
    --exclude="$ProjectName/$Tarball" `
    -czf "$ProjectName/$Tarball" `
    "$ProjectName"
if ($LASTEXITCODE -gt 1) { Pop-Location; exit 1 }
Pop-Location

$size = (Get-Item $Tarball).Length / 1MB
Write-Host ("  tarball: {0:N1} MB" -f $size) -ForegroundColor Green

# ---- 4. 上传 + 远端部署 ----
Write-Host "===== [4/5] 上传 + 远端部署 =====" -ForegroundColor Cyan
scp $Tarball "${RemoteHost}:/tmp/${Tarball}"
if ($LASTEXITCODE -ne 0) { exit 1 }

$remoteCmd = @"
set -e
tar xzf /tmp/$Tarball --strip-components=1 -C $RemoteBase
rm /tmp/$Tarball
cd $RemoteBase
chmod +x deploy.sh
./deploy.sh
"@

ssh $RemoteHost $remoteCmd
if ($LASTEXITCODE -ne 0) { exit 1 }

# ---- 5. 打版本 tag ----
if ($Version -and $tagExists) {
  Write-Host "===== [5/5] Tag $Version 已存在，跳过 commit + tag =====" -ForegroundColor DarkGray
} elseif ($Version) {
  Write-Host "===== [5/5] 创建 git tag: $Version =====" -ForegroundColor Cyan
  Push-Location D:/ClaudeCodeProject/toDo
  # CHANGELOG 已 commit 时 git add 是 no-op；未 commit 时一并带入 release commit
  git add CHANGELOG.md
  $stagedDiff = git diff --cached --name-only
  if ($stagedDiff) {
    git commit -m "chore: release $Version"
  } else {
    Write-Host "  no staged changes for release commit; tagging current HEAD" -ForegroundColor DarkGray
  }
  git tag -a $Version -m "$Version"
  Pop-Location
  Write-Host "Tag $Version created. Run 'git push --tags' to push to remote." -ForegroundColor Green
} else {
  Write-Host "===== [5/5] Skipped (no version specified) =====" -ForegroundColor Cyan
}

Write-Host ""
Write-Host "===== 部署完成 =====" -ForegroundColor Green
Write-Host "访问: http://115.190.233.2:3000" -ForegroundColor Green
if ($Version) {
  Write-Host "版本: $Version" -ForegroundColor Green
} else {
  Write-Host "当前版本: $currentVer" -ForegroundColor Green
}

# 清理本地 tarball
Remove-Item $Tarball
