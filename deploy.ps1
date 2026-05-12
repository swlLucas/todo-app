# Todo App 一键部署脚本（PowerShell）
# 用法：在项目根目录运行  .\deploy.ps1
#
# 流程：
#   1. 本地构建 jar + 前端 dist
#   2. 用 tar 打包成 slim tarball（排除 node_modules / .git / source / .idea 等约 160MB）
#   3. scp 上传 tarball 到 /usr/todo/（约 50MB）
#   4. ssh 远端：解压 → 重命名为小写 → 跑 deploy.sh

$ErrorActionPreference = 'Stop'
$ProjectName = 'toDo_v3.5'      # 本地目录名（驼峰）
$RemoteName  = 'todo_v3.5'      # 服务器目录名（小写，统一规范）
$RemoteHost  = 'root@115.190.233.2'
$RemoteBase  = '/usr/todo'

Write-Host "===== [1/4] 本地构建后端 =====" -ForegroundColor Cyan
Push-Location todo-backend
mvn clean package -DskipTests -q
if ($LASTEXITCODE -ne 0) { Pop-Location; exit 1 }
Pop-Location

Write-Host "===== [2/4] 本地构建前端 =====" -ForegroundColor Cyan
Push-Location todo-vue
npm run build
if ($LASTEXITCODE -ne 0) { Pop-Location; exit 1 }
Pop-Location

Write-Host "===== [3/4] 打包 slim tarball =====" -ForegroundColor Cyan
$Tarball = "$ProjectName.tar.gz"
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
    --exclude="$ProjectName/$Tarball" `
    -czf "$ProjectName/$Tarball" `
    "$ProjectName"
# tar exit 1 = warning (file changed)，exit 2 = fatal error
if ($LASTEXITCODE -gt 1) { Pop-Location; exit 1 }
Pop-Location

$size = (Get-Item $Tarball).Length / 1MB
Write-Host ("  tarball: {0:N1} MB" -f $size) -ForegroundColor Green

Write-Host "===== [4/4] 上传 + 远端部署 =====" -ForegroundColor Cyan
# 先传到 /tmp，再原地解压到 /usr/todo/（--strip-components=1 去掉顶层目录前缀）
scp $Tarball "${RemoteHost}:/tmp/${Tarball}"
if ($LASTEXITCODE -ne 0) { exit 1 }

# 远端：直接把 tarball 内容解压到 /usr/todo/，不产生子目录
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

Write-Host ""
Write-Host "===== 部署完成 =====" -ForegroundColor Green
Write-Host "访问: http://115.190.233.2:3000" -ForegroundColor Green

# 清理本地 tarball
Remove-Item $Tarball


