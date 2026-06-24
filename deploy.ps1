param(
  [switch]$AllowDirty,
  [switch]$SkipBuild,
  [switch]$DryRun
)

$ErrorActionPreference = 'Stop'

$ProjectName = 'toDo'
$RemoteHost = 'root@115.190.233.2'
$RemoteBase = '/usr/todo'
$RepoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$Tarball = Join-Path $RepoRoot "$ProjectName.tar.gz"
$ReleaseFile = Join-Path $RepoRoot 'RELEASE.txt'
$StagingRoot = Join-Path ([System.IO.Path]::GetTempPath()) "todo-release-$([System.Guid]::NewGuid().ToString('N'))"

function Invoke-Git {
  param([string[]]$GitArgs)

  $output = & git @GitArgs
  if ($LASTEXITCODE -ne 0) {
    throw "git $($GitArgs -join ' ') failed"
  }
  return $output
}

function Invoke-Native {
  param(
    [Parameter(Mandatory = $true)]
    [string]$FilePath,
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$Arguments
  )

  & $FilePath @Arguments
  if ($LASTEXITCODE -ne 0) {
    throw "$FilePath failed with exit code $LASTEXITCODE."
  }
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
  $tagCommit = ''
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

  Write-Host "===== [1/4] Building backend =====" -ForegroundColor Cyan
  Push-Location (Join-Path $RepoRoot 'todo-backend')
  try {
    mvn clean package -DskipTests "-Dgit.commit=$($Release.Commit)" "-Dgit.tag=$($Release.Tag)"
    if ($LASTEXITCODE -ne 0) { throw 'Backend build failed.' }
  } finally {
    Pop-Location
  }

  Write-Host "===== [2/4] Building frontend =====" -ForegroundColor Cyan
  Push-Location (Join-Path $RepoRoot 'todo-vue')
  try {
    npm run build
    if ($LASTEXITCODE -ne 0) { throw 'Frontend build failed.' }
  } finally {
    Pop-Location
  }
}

function Get-BackendJar {
  $jars = Get-ChildItem -Path (Join-Path $RepoRoot 'todo-backend/target') -Filter 'todo-backend-*.jar' -File |
    Where-Object { $_.Name -notlike '*.original' } |
    Sort-Object LastWriteTime -Descending
  if (-not $jars) {
    throw "Backend jar not found. Build it first."
  }
  return $jars[0].FullName
}

function New-ReleaseTarball {
  Write-Host "===== [3/4] Packaging runtime release =====" -ForegroundColor Cyan
  if (Test-Path $Tarball) { Remove-Item $Tarball -Force }
  if (Test-Path $StagingRoot) { Remove-Item -LiteralPath $StagingRoot -Recurse -Force }

  $backendJar = Get-BackendJar
  $frontendDist = Join-Path $RepoRoot 'todo-vue/dist'
  $frontendNginx = Join-Path $RepoRoot 'todo-vue/nginx/default.conf'
  $schemaSql = Join-Path $RepoRoot 'todo-backend/src/main/resources/schema.sql'

  if (-not (Test-Path (Join-Path $frontendDist 'index.html'))) {
    throw "Frontend dist not found. Build it first."
  }
  if (-not (Test-Path $frontendNginx)) {
    throw "Frontend nginx config is missing: $frontendNginx"
  }
  if (-not (Test-Path $schemaSql)) {
    throw "Database init schema is missing: $schemaSql"
  }

  New-Item -ItemType Directory -Path (Join-Path $StagingRoot 'release/backend') -Force | Out-Null
  New-Item -ItemType Directory -Path (Join-Path $StagingRoot 'release/frontend') -Force | Out-Null
  New-Item -ItemType Directory -Path (Join-Path $StagingRoot 'release/frontend/nginx') -Force | Out-Null
  New-Item -ItemType Directory -Path (Join-Path $StagingRoot 'db/init') -Force | Out-Null

  Copy-Item -LiteralPath $backendJar -Destination (Join-Path $StagingRoot 'release/backend/app.jar')
  Copy-Item -LiteralPath $frontendDist -Destination (Join-Path $StagingRoot 'release/frontend/dist') -Recurse
  Copy-Item -LiteralPath $frontendNginx -Destination (Join-Path $StagingRoot 'release/frontend/nginx/default.conf')
  Copy-Item -LiteralPath (Join-Path $RepoRoot 'deploy.sh') -Destination (Join-Path $StagingRoot 'deploy.sh')
  Copy-Item -LiteralPath (Join-Path $RepoRoot 'docker-compose.yml') -Destination (Join-Path $StagingRoot 'docker-compose.yml')
  Copy-Item -LiteralPath (Join-Path $RepoRoot 'create-auth-db.sh') -Destination (Join-Path $StagingRoot 'create-auth-db.sh')
  Copy-Item -LiteralPath $schemaSql -Destination (Join-Path $StagingRoot 'db/init/schema.sql')
  Copy-Item -LiteralPath $ReleaseFile -Destination (Join-Path $StagingRoot 'RELEASE.txt')

  Invoke-Native tar '-czf' $Tarball '-C' $StagingRoot '.'

  $size = (Get-Item $Tarball).Length / 1MB
  Write-Host ("tarball: {0:N1} MB" -f $size) -ForegroundColor Green
}

function Invoke-RemoteDeploy {
  Write-Host "===== [4/4] Uploading and deploying =====" -ForegroundColor Cyan
  Invoke-Native scp $Tarball "${RemoteHost}:/tmp/${ProjectName}.tar.gz"

  $remoteCmd = @"
set -e
mkdir -p '$RemoteBase' '$RemoteBase/.incoming'
find '$RemoteBase/.incoming' -mindepth 1 -maxdepth 1 -exec rm -rf {} +
tar xzf '/tmp/$ProjectName.tar.gz' -C '$RemoteBase/.incoming'
rm -f '/tmp/$ProjectName.tar.gz'
cp '$RemoteBase/.incoming/deploy.sh' '$RemoteBase/deploy.sh'
cp '$RemoteBase/.incoming/docker-compose.yml' '$RemoteBase/docker-compose.yml'
cp '$RemoteBase/.incoming/RELEASE.txt' '$RemoteBase/RELEASE.txt'
cp '$RemoteBase/.incoming/create-auth-db.sh' '$RemoteBase/create-auth-db.sh'
mkdir -p '$RemoteBase/db/init'
cp '$RemoteBase/.incoming/db/init/schema.sql' '$RemoteBase/db/init/schema.sql'
cd '$RemoteBase'
chmod +x deploy.sh create-auth-db.sh
./deploy.sh '$RemoteBase/.incoming/release'
"@

  Invoke-Native ssh $RemoteHost $remoteCmd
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
  New-ReleaseTarball
  Invoke-RemoteDeploy

  Write-Host ''
  Write-Host '===== Deployment completed =====' -ForegroundColor Green
  Write-Host 'URL: https://todo.5vvvl.top' -ForegroundColor Green
} finally {
  Pop-Location
  if (Test-Path $Tarball) { Remove-Item $Tarball -Force }
  if (Test-Path $ReleaseFile) { Remove-Item $ReleaseFile -Force }
  if (Test-Path $StagingRoot) { Remove-Item -LiteralPath $StagingRoot -Recurse -Force }
}
