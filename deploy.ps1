param(
  [switch]$AllowDirty,
  [switch]$SkipBuild,
  [switch]$DryRun
)

$ErrorActionPreference = 'Stop'

$ProjectName = 'toDo'
$RemoteHost = 'root@115.190.233.2'
$RemoteBase = '/usr/todo'
$HealthUrl = 'https://todo.5vvvl.top/api/health'
$RepoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$Tarball = Join-Path $RepoRoot "$ProjectName.tar.gz"
$ReleaseFile = Join-Path $RepoRoot 'RELEASE.txt'

function Invoke-Git {
  param([string[]]$GitArgs)

  $output = & git @GitArgs
  if ($LASTEXITCODE -ne 0) {
    throw "git $($GitArgs -join ' ') failed"
  }
  return $output
}

function Read-FrontendVersion {
  $version = (& node -p "require('./todo-vue/package.json').version").Trim()
  if ($LASTEXITCODE -ne 0) {
    throw "Unable to read todo-vue/package.json version with node."
  }
  if ($version -notmatch '^\d+\.\d+\.\d+(-[0-9A-Za-z.-]+)?$') {
    throw "todo-vue/package.json version is not valid SemVer: $version"
  }
  return $version
}

function Assert-VersionAlignment([string]$Version) {
  [xml]$pom = Get-Content -Raw (Join-Path $RepoRoot 'todo-backend/pom.xml')
  $backendVersion = [string]$pom.project.version
  if ($backendVersion -ne $Version) {
    throw "Version mismatch: todo-backend/pom.xml=$backendVersion, todo-vue/package.json=$Version. Run scripts/prepare-release.ps1 first."
  }

  $lockPath = Join-Path $RepoRoot 'todo-vue/package-lock.json'
  if (Test-Path $lockPath) {
    $lockVersions = (& node -e "const p=require('./todo-vue/package-lock.json'); console.log([p.version, p.packages[''] && p.packages[''].version].join('\n'))")
    if ($LASTEXITCODE -ne 0) {
      throw "Unable to read todo-vue/package-lock.json with node."
    }
    if ([string]$lockVersions[0] -ne $Version -or [string]$lockVersions[1] -ne $Version) {
      throw "Version mismatch in todo-vue/package-lock.json. Run scripts/prepare-release.ps1 first."
    }
  }
}

function Assert-GitReleaseReady([string]$Version, [switch]$AllowDirty) {
  $status = git status --porcelain
  if ($status -and -not $AllowDirty) {
    throw "Refusing deploy from dirty working tree. Commit/tag the release first, or pass -AllowDirty for emergency deployment."
  }
  if ($status -and $AllowDirty) {
    Write-Host "WARNING: -AllowDirty set; release manifest will record dirty=true." -ForegroundColor Yellow
  }

  $tag = "v$Version"
  git rev-parse -q --verify "refs/tags/$tag" *> $null
  $tagExists = $LASTEXITCODE -eq 0
  if (-not $tagExists -and -not $AllowDirty) {
    throw "Refusing deploy because tag $tag does not exist."
  }

  $head = (Invoke-Git -GitArgs @('rev-parse', 'HEAD')).Trim()
  if ($tagExists) {
    $tagCommit = (Invoke-Git -GitArgs @('rev-list', '-n', '1', $tag)).Trim()
    if ($tagCommit -ne $head -and -not $AllowDirty) {
      throw "Refusing deploy because HEAD $head is not tag $tag ($tagCommit)."
    }
  }

  $verified = (-not [bool]$status) -and $tagExists -and ($tagCommit -eq $head)

  return @{
    Version = $Version
    Tag = $(if ($tagExists) { $tag } else { "untagged-v$Version" })
    Commit = $head
    Dirty = [bool]$status
    Verified = $verified
  }
}

function Write-ReleaseManifest($Release) {
  $buildTime = (Get-Date).ToUniversalTime().ToString("yyyy-MM-ddTHH:mm:ssZ")
  $content = @(
    "version=$($Release.Version)"
    "commit=$($Release.Commit)"
    "tag=$($Release.Tag)"
    "buildTime=$buildTime"
    "dirty=$($Release.Dirty.ToString().ToLowerInvariant())"
    "commitVerifiedByPackager=$($Release.Verified.ToString().ToLowerInvariant())"
  )
  [System.IO.File]::WriteAllText($ReleaseFile, (($content -join "`n") + "`n"), [System.Text.Encoding]::ASCII)
}

function Invoke-Build($Release) {
  if ($SkipBuild) {
    Write-Host "Skipping local build by request." -ForegroundColor Yellow
    return
  }

  Write-Host "===== [1/5] Building backend =====" -ForegroundColor Cyan
  Push-Location (Join-Path $RepoRoot 'todo-backend')
  try {
    mvn clean package -DskipTests "-Dgit.commit=$($Release.Commit)" "-Dgit.tag=$($Release.Tag)"
    if ($LASTEXITCODE -ne 0) { throw 'Backend build failed.' }
  } finally {
    Pop-Location
  }

  Write-Host "===== [2/5] Building frontend =====" -ForegroundColor Cyan
  Push-Location (Join-Path $RepoRoot 'todo-vue')
  try {
    npm run build
    if ($LASTEXITCODE -ne 0) { throw 'Frontend build failed.' }
  } finally {
    Pop-Location
  }
}

function New-Tarball {
  Write-Host "===== [3/5] Packaging release tarball =====" -ForegroundColor Cyan
  if (Test-Path $Tarball) { Remove-Item $Tarball -Force }

  Push-Location (Join-Path $RepoRoot '..')
  try {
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
      --exclude="$ProjectName/$ProjectName.tar.gz" `
      -czf "$ProjectName/$ProjectName.tar.gz" `
      "$ProjectName"
    if ($LASTEXITCODE -gt 1) { throw 'tar packaging failed.' }
  } finally {
    Pop-Location
  }

  $size = (Get-Item $Tarball).Length / 1MB
  Write-Host ("tarball: {0:N1} MB" -f $size) -ForegroundColor Green
}

function Invoke-RemoteDeploy {
  Write-Host "===== [4/5] Uploading and deploying =====" -ForegroundColor Cyan
  scp $Tarball "${RemoteHost}:/tmp/${ProjectName}.tar.gz"
  if ($LASTEXITCODE -ne 0) { throw 'scp upload failed.' }

  $remoteCmd = @"
set -e
tar xzf /tmp/$ProjectName.tar.gz --strip-components=1 -C $RemoteBase
rm /tmp/$ProjectName.tar.gz
cd $RemoteBase
chmod +x deploy.sh
./deploy.sh
"@

  ssh $RemoteHost $remoteCmd
  if ($LASTEXITCODE -ne 0) { throw 'remote deploy failed.' }
}

function Assert-ProductionHealth($Release) {
  Write-Host "===== [5/5] Verifying production health =====" -ForegroundColor Cyan
  $health = Invoke-RestMethod -Uri $HealthUrl -TimeoutSec 30
  $data = $health.data
  if ($data.version -ne $Release.Version) {
    throw "Production version mismatch: expected $($Release.Version), got $($data.version)"
  }
  if ($data.commit -ne $Release.Commit) {
    throw "Production commit mismatch: expected $($Release.Commit), got $($data.commit)"
  }
  if ($data.tag -ne $Release.Tag) {
    throw "Production tag mismatch: expected $($Release.Tag), got $($data.tag)"
  }
  Write-Host "Production verified: version=$($data.version), commit=$($data.commit), tag=$($data.tag)" -ForegroundColor Green
}

Push-Location $RepoRoot
try {
  $version = Read-FrontendVersion
  Assert-VersionAlignment $version
  $release = Assert-GitReleaseReady $version -AllowDirty:$AllowDirty
  Write-ReleaseManifest $release

  Write-Host "Release: version=$($release.Version), commit=$($release.Commit), tag=$($release.Tag), dirty=$($release.Dirty)" -ForegroundColor Cyan

  if ($DryRun) {
    Write-Host "Dry run completed. No build, upload, or remote deploy was executed." -ForegroundColor Green
    return
  }

  Invoke-Build $release
  New-Tarball
  Invoke-RemoteDeploy
  Assert-ProductionHealth $release

  Write-Host ''
  Write-Host '===== Deployment completed =====' -ForegroundColor Green
  Write-Host 'URL: https://todo.5vvvl.top' -ForegroundColor Green
} finally {
  Pop-Location
  if (Test-Path $Tarball) { Remove-Item $Tarball -Force }
  if (Test-Path $ReleaseFile) { Remove-Item $ReleaseFile -Force }
}
