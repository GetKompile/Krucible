<#
.SYNOPSIS
    Krucible Harness Installer for Windows.

.DESCRIPTION
    Downloads, verifies (SHA-256), and installs the self-contained Krucible Harness
    distribution into %USERPROFILE%\.krucible (never modifying %USERPROFILE%\.kompile)
    and adds %USERPROFILE%\.krucible\bin to your user PATH.

.EXAMPLE
    irm https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.ps1 | iex

.EXAMPLE
    & ([scriptblock]::Create((irm https://raw.githubusercontent.com/GetKompile/krucible-harness/main/install.ps1))) -Channel prerelease
#>
[CmdletBinding()]
param(
    [string]$Version = $env:KRUCIBLE_VERSION,
    [string]$Channel = $(if ($env:KRUCIBLE_CHANNEL) { $env:KRUCIBLE_CHANNEL } else { "stable" }),
    [switch]$Stable,
    [switch]$Prerelease,
    [string]$Dir = $(if ($env:KRUCIBLE_INSTALL_DIR) { $env:KRUCIBLE_INSTALL_DIR } else { Join-Path $env:USERPROFILE ".krucible" }),
    [string]$Url = $env:KRUCIBLE_BASE_URL,
    [switch]$NoModifyPath
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"

$GitHubRepo = "GetKompile/krucible-harness"

if ($Stable -and $Prerelease) {
    throw "Cannot combine -Stable and -Prerelease."
}
$ResolvedChannel = if ($Prerelease) { "prerelease" } elseif ($Stable) { "stable" } else { $Channel.Trim().ToLowerInvariant() }
if ($ResolvedChannel -ne "stable" -and $ResolvedChannel -ne "prerelease") {
    throw "Unsupported channel '$ResolvedChannel' (expected stable or prerelease)."
}

function Write-Step([string]$Message) {
    Write-Host ""
    Write-Host "==> $Message" -ForegroundColor Cyan
}

function Get-GitHubHeaders {
    $headers = @{
        "User-Agent" = "krucible-installer/1.0"
        "Accept"     = "application/vnd.github+json"
    }
    $token = if ($env:GITHUB_TOKEN) { $env:GITHUB_TOKEN } elseif ($env:GH_TOKEN) { $env:GH_TOKEN } else { "" }
    if (-not [string]::IsNullOrWhiteSpace($token)) {
        $headers["Authorization"] = "Bearer $($token.Trim())"
    }
    return $headers
}

function Resolve-LatestVersion {
    if (-not [string]::IsNullOrWhiteSpace($Version)) {
        $v = $Version.Trim() -replace '^v', ''
        if ($v -notmatch '^[A-Za-z0-9][A-Za-z0-9._-]*$') {
            throw "Invalid version: $v"
        }
        return $v
    }
    $apiUrl = "https://api.github.com/repos/$GitHubRepo/releases?per_page=50"
    $releases = Invoke-RestMethod -Uri $apiUrl -Headers (Get-GitHubHeaders) -ErrorAction Stop
    foreach ($release in $releases) {
        if ($release.draft) { continue }
        $tag = [string]$release.tag_name
        if ($tag -match '^v?([0-9]+(?:\.[0-9]+)*(?:-[A-Za-z0-9][A-Za-z0-9._-]*)?)$') {
            $ver = $Matches[1]
            $isPre = [bool]$release.prerelease -or $ver.Contains("-")
            if ($ResolvedChannel -eq "stable" -and $isPre) { continue }
            return $ver
        }
    }
    throw "No Krucible Harness release found on channel '$ResolvedChannel'. Try -Channel prerelease or -Version."
}

function Get-Download([string]$SourceUrl, [string]$DestPath) {
    if ($SourceUrl.StartsWith("file://", [System.StringComparison]::OrdinalIgnoreCase)) {
        Copy-Item -LiteralPath ([Uri]$SourceUrl).LocalPath -Destination $DestPath -Force
    }
    else {
        Invoke-WebRequest -Uri $SourceUrl -OutFile $DestPath -Headers @{ "User-Agent" = "krucible-installer/1.0" } -UseBasicParsing
    }
}

Write-Step "Resolving Krucible Harness release ($ResolvedChannel channel)"
$ResolvedVersion = Resolve-LatestVersion
$ArchiveName = "krucible-harness-$ResolvedVersion-any.zip"
$DownloadBase = if (-not [string]::IsNullOrWhiteSpace($Url)) {
    $Url.TrimEnd('/')
} else {
    "https://github.com/$GitHubRepo/releases/download/v$ResolvedVersion"
}

$TempDir = Join-Path ([System.IO.Path]::GetTempPath()) ("krucible-install-" + [System.Guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $TempDir -Force | Out-Null

try {
    $ArchivePath = Join-Path $TempDir $ArchiveName
    $ShaPath = "$ArchivePath.sha256"

    Write-Step "Downloading Krucible Harness $ResolvedVersion"
    Get-Download "$DownloadBase/$ArchiveName" $ArchivePath
    Get-Download "$DownloadBase/$ArchiveName.sha256" $ShaPath

    Write-Step "Verifying SHA-256 checksum"
    $Expected = ((Get-Content -LiteralPath $ShaPath -Raw).Trim() -split '\s+')[0].ToLowerInvariant()
    $Actual = (Get-FileHash -LiteralPath $ArchivePath -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($Actual -ne $Expected) {
        throw "SHA-256 mismatch for ${ArchiveName}: expected $Expected, got $Actual"
    }

    Write-Step "Installing into $Dir"
    $ExtractDir = Join-Path $TempDir "extract"
    Expand-Archive -LiteralPath $ArchivePath -DestinationPath $ExtractDir -Force
    $SourceRoot = Join-Path $ExtractDir "krucible-harness-$ResolvedVersion-any"
    if (-not (Test-Path -LiteralPath $SourceRoot -PathType Container)) {
        throw "Archive missing expected root directory krucible-harness-$ResolvedVersion-any"
    }

    $ComponentRoot = Join-Path $Dir "components\krucible"
    $CurrentDir = Join-Path $ComponentRoot "current"
    $BinDir = Join-Path $Dir "bin"
    New-Item -ItemType Directory -Path $ComponentRoot -Force | Out-Null
    New-Item -ItemType Directory -Path $BinDir -Force | Out-Null

    if (Test-Path -LiteralPath $CurrentDir) {
        Remove-Item -LiteralPath $CurrentDir -Recurse -Force
    }
    Copy-Item -Path $SourceRoot -Destination $CurrentDir -Recurse -Force

    $ServerWrapper = Join-Path $BinDir "krucible-server.cmd"
    "@echo off`r`ncall `"$CurrentDir\bin\krucible-server.cmd`" %*`r`n" | Set-Content -LiteralPath $ServerWrapper -Encoding ASCII

    if (-not $NoModifyPath) {
        $CurrentUserPath = [Environment]::GetEnvironmentVariable("Path", "User")
        $Entries = if ($CurrentUserPath) { $CurrentUserPath -split ';' | Where-Object { $_ -ne '' } } else { @() }
        if ($Entries -notcontains $BinDir) {
            [Environment]::SetEnvironmentVariable("Path", (($Entries + $BinDir) -join ';'), "User")
        }
    }

    Write-Step "Installed Krucible Harness $ResolvedVersion"
    Write-Host "  Run: krucible-server --transport stdio --port 0" -ForegroundColor Green
}
finally {
    if (Test-Path -LiteralPath $TempDir) {
        Remove-Item -LiteralPath $TempDir -Recurse -Force -ErrorAction SilentlyContinue
    }
}
