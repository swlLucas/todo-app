param(
  [string]$Version = ''
)

$ErrorActionPreference = 'Stop'

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$RepoRoot = Split-Path -Parent $ScriptDir

function Get-ReleaseVersion {
  if ($Version) {
    return $Version.TrimStart('v')
  }
  Push-Location $RepoRoot
  try {
    $value = (& node -p "require('./todo-vue/package.json').version").Trim()
    if ($LASTEXITCODE -ne 0) {
      throw "Unable to read todo-vue/package.json version with node."
    }
    return $value
  } finally {
    Pop-Location
  }
}

function Assert-SemVer([string]$Value) {
  if ($Value -notmatch '^\d+\.\d+\.\d+(-[0-9A-Za-z.-]+)?$') {
    throw "Invalid SemVer: $Value"
  }
}

function Update-PackageJson([string]$ReleaseVersion) {
  $path = Join-Path $RepoRoot 'todo-vue/package.json'
  & node -e "const fs=require('fs'); const path=process.argv[1]; const version=process.argv[2]; const text=fs.readFileSync(path,'utf8').replace(/^\uFEFF/,''); const p=JSON.parse(text); p.version=version; fs.writeFileSync(path, JSON.stringify(p,null,2)+'\n');" $path $ReleaseVersion
  if ($LASTEXITCODE -ne 0) {
    throw "Failed to update todo-vue/package.json."
  }
}

function Update-PackageLock([string]$ReleaseVersion) {
  $path = Join-Path $RepoRoot 'todo-vue/package-lock.json'
  if (-not (Test-Path $path)) {
    return
  }

  & node -e "const fs=require('fs'); const path=process.argv[1]; const version=process.argv[2]; const text=fs.readFileSync(path,'utf8').replace(/^\uFEFF/,''); const p=JSON.parse(text); p.version=version; if (p.packages && p.packages['']) p.packages[''].version=version; fs.writeFileSync(path, JSON.stringify(p,null,2)+'\n');" $path $ReleaseVersion
  if ($LASTEXITCODE -ne 0) {
    throw "Failed to update todo-vue/package-lock.json."
  }
}

function Update-PomVersion([string]$ReleaseVersion) {
  $path = Join-Path $RepoRoot 'todo-backend/pom.xml'
  $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
  $content = [System.IO.File]::ReadAllText($path, $utf8NoBom)
  $pattern = '(<artifactId>todo-backend</artifactId>\s*<version>)[^<]+(</version>)'
  if ($content -notmatch $pattern) {
    throw "Could not locate todo-backend project version in $path."
  }
  $updated = [regex]::Replace($content, $pattern, "`${1}$ReleaseVersion`${2}", 1)
  [System.IO.File]::WriteAllText($path, $updated, $utf8NoBom)
}

function Update-Changelog([string]$ReleaseVersion) {
  $path = Join-Path $RepoRoot 'CHANGELOG.md'
  if (-not (Test-Path $path)) {
    return
  }

  $content = Get-Content -Raw $path
  if ($content -match "(?m)^## \[$([regex]::Escape($ReleaseVersion))\]") {
    return
  }

  $today = Get-Date -Format 'yyyy-MM-dd'
  $section = @"
## [$ReleaseVersion] - $today

### Changed
- TODO: Fill release notes before tagging.

"@

  $content = $content -replace "(?m)^## \[Unreleased\]\s*", "## [Unreleased]`r`n`r`n$section"
  $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
  [System.IO.File]::WriteAllText($path, $content, $utf8NoBom)
}

$releaseVersion = Get-ReleaseVersion
Assert-SemVer $releaseVersion

Update-PackageJson $releaseVersion
Update-PackageLock $releaseVersion
Update-PomVersion $releaseVersion
Update-Changelog $releaseVersion

Write-Host "Prepared release $releaseVersion. Review, commit, then create tag v$releaseVersion before running deploy.ps1." -ForegroundColor Green
