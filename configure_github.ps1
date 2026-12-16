# Configure l'URL GitHub de mise à jour, reconstruit l'APK et publie éventuellement.
#
# Exemples :
#   # 1) Configurer le dépôt et recompiler seulement
#   powershell -ExecutionPolicy Bypass -File .\configure_github.ps1 -Repo "compte/SirNiya_TV"
#
#   # 2) Configurer, recompiler et publier (release latest + version.json)
#   $env:GITHUB_TOKEN = "ghp_..."
#   powershell -ExecutionPolicy Bypass -File .\configure_github.ps1 -Repo "compte/SirNiya_TV" -Publish
#
#   # 3) Ne pas recompiler (si l'APK a déjà été construit avec la bonne URL)
#   powershell -ExecutionPolicy Bypass -File .\configure_github.ps1 -Repo "compte/SirNiya_TV" -Publish -SkipBuild

param(
    [Parameter(Mandatory = $true)]
    [string]$Repo,
    [string]$Token = "",
    [string]$Branch = "main",
    [string]$Changelog = "",
    [switch]$Publish,
    [switch]$CreateRepo,
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"

$Project = "C:\Users\tudel\SirNiya_TV"
$Manager = Join-Path $Project "app\src\main\java\com\sirniya\app\update\UpdateManager.kt"
$BuildScript = Join-Path $Project "build_apk.ps1"
$PublishScript = Join-Path $Project "publish_github.ps1"

if ($Repo -notmatch "^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$") {
    throw "Dépôt invalide : utilisez le format `"compte/SirNiya_TV`"."
}
if (-not (Test-Path $Manager)) { throw "UpdateManager.kt introuvable." }

$rawUrl = "https://raw.githubusercontent.com/$Repo/$Branch/version.json"

# --- 1. Met à jour l'URL dans UpdateManager.kt ---
$text = [System.IO.File]::ReadAllText($Manager, [System.Text.Encoding]::UTF8)
$pattern = 'const val VERSION_URL =\s*\r?\n?\s*"[^"]*"'
$replacement = "const val VERSION_URL =`r`n            `"$rawUrl`""
if ($text -match $pattern) {
    $text = [regex]::Replace($text, $pattern, $replacement)
} else {
    throw "Ligne VERSION_URL introuvable dans UpdateManager.kt."
}
[System.IO.File]::WriteAllText($Manager, $text, (New-Object System.Text.UTF8Encoding($false)))
[System.IO.File]::WriteAllText((Join-Path $Project "github_repo.txt"), $Repo, (New-Object System.Text.UTF8Encoding($false)))

Write-Host "Dépôt configuré : $Repo" -ForegroundColor Green
Write-Host "URL du manifeste : $rawUrl" -ForegroundColor Green

# --- 2. Reconstruit l'APK ---
if (-not $SkipBuild) {
    Write-Host ""
    Write-Host "== Compilation ==" -ForegroundColor Cyan
    & powershell -NoProfile -ExecutionPolicy Bypass -File $BuildScript
    if ($LASTEXITCODE -ne 0) { throw "La compilation a échoué." }
}

# --- 3. Publie sur GitHub ---
if ($Publish) {
    if (-not $Token) { $Token = $env:GITHUB_TOKEN }
    if (-not $Token) { $Token = $env:GH_TOKEN }
    if (-not $Token) {
        $tokenFile = Join-Path $Project "github_token.txt"
        if (Test-Path $tokenFile) {
            $rawToken = Get-Content $tokenFile -Raw -ErrorAction SilentlyContinue
            if ($rawToken) { $Token = $rawToken.Trim() }
        }
    }
    if (-not $Token) {
        throw "Token manquant : définissez `$env:GITHUB_TOKEN, créez github_token.txt ou passez -Token."
    }
    Write-Host ""
    Write-Host "== Publication GitHub ==" -ForegroundColor Cyan
    $pubArgs = @("-NoProfile", "-ExecutionPolicy", "Bypass", "-File", $PublishScript,
        "-Repo", $Repo, "-Token", $Token, "-Branch", $Branch)
    if ($Changelog) { $pubArgs += @("-Changelog", $Changelog) }
    if ($CreateRepo) { $pubArgs += "-CreateRepo" }
    & powershell @pubArgs
    if ($LASTEXITCODE -ne 0) { throw "La publication a échoué." }
}

Write-Host ""
Write-Host "Terminé." -ForegroundColor Green
Write-Host "Prochaine étape : installer l'APK, puis modifier version.json sur GitHub à chaque nouvelle version." -ForegroundColor DarkGray
