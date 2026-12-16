# Publie l'APK SirNiya_TV et version.json sur GitHub.
#
# Prérequis :
#   - un dépôt GitHub existant (public ou privé) ;
#   - un token GitHub avec accès "Contents: Read and write"
#     (cette permission couvre les releases et l'envoi de l'APK ;
#     token classique : portée "repo").
#
# Exemple :
#   $env:GITHUB_TOKEN = "ghp_..."
#   powershell -ExecutionPolicy Bypass -File .\publish_github.ps1 -Repo "moncompte/SirNiya_TV"
#
# Le script :
#   1. lit la version de l'APK ;
#   2. crée une release v<version> et y dépose SirNiya_TV.apk ;
#   3. met à jour version.json à la racine du dépôt ;
#   4. affiche l'URL brute à mettre dans UpdateManager.VERSION_URL.

param(
    [string]$Repo = "",
    [string]$Token = "",
    [string]$ApkPath = "",
    [string]$Branch = "main",
    [string]$Changelog = "",
    [string]$ReleaseTag = "latest",
    [switch]$WithChecksum,
    [switch]$CreateRepo
)

$ErrorActionPreference = "Stop"

$Project = $PSScriptRoot
$Backup  = "C:\Users\tudel\Desktop\APK_SirNiya_TV"
$Aapt2   = "C:\Users\tudel\AppData\Local\Android\Sdk\build-tools\36.0.0\aapt2.exe"

if (-not $Repo) {
    $repoFile = Join-Path $Project "github_repo.txt"
    if (Test-Path $repoFile) {
        $Repo = (Get-Content $repoFile -Raw).Trim()
    }
}
if (-not $Repo -or $Repo -notmatch "^[^/]+/[^/]+$") {
    throw "Dépôt manquant. Utilisez -Repo `"compte/SirNiya_TV`" ou créez github_repo.txt."
}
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
    throw "Token GitHub manquant. Définissez `$env:GITHUB_TOKEN, créez github_token.txt ou utilisez -Token."
}

if (-not $ApkPath) {
    $metaPath = Join-Path $Backup "latest_debug.txt"
    if (Test-Path $metaPath) {
        $line = Get-Content $metaPath | Where-Object { $_ -like "file=*" } | Select-Object -First 1
        if ($line) { $ApkPath = Join-Path $Backup $line.Substring(5) }
    }
    if (-not $ApkPath -or -not (Test-Path $ApkPath)) {
        $ApkPath = (Get-ChildItem $Backup -Filter "SirNiya_TV_v*_debug_*.apk" |
            Sort-Object LastWriteTime -Descending | Select-Object -First 1).FullName
    }
}
if (-not (Test-Path $ApkPath)) {
    throw "APK introuvable. Lancez d'abord build_apk.ps1."
}

$versionName = ""
$versionCode = 0
if (Test-Path $Aapt2) {
    $badging = & $Aapt2 dump badging $ApkPath 2>$null | Select-Object -First 1
    if ($badging -match "versionCode='(\d+)'") { $versionCode = [int]$Matches[1] }
    if ($badging -match "versionName='([^']+)'") { $versionName = $Matches[1] }
}
if (-not $versionName) { $versionName = "0.0.0" }
if ($versionCode -le 0) { throw "versionCode introuvable dans l'APK." }
if (-not $Changelog) {
    $localVersionFile = Join-Path $Project "version.json"
    if (Test-Path $localVersionFile) {
        try {
            $localVersion = Get-Content $localVersionFile -Raw -Encoding UTF8 | ConvertFrom-Json
            if ($localVersion.changelog) { $Changelog = [string]$localVersion.changelog }
        } catch { }
    }
}
if (-not $Changelog) { $Changelog = "Nouvelle version de SirNiya_TV." }

$headers = @{
    Authorization          = "Bearer $Token"
    Accept                 = "application/vnd.github+json"
    "User-Agent"           = "SirNiya_TV-Publisher"
    "X-GitHub-Api-Version" = "2022-11-28"
}

Write-Host "== Publication SirNiya_TV v$versionName ($versionCode) ==" -ForegroundColor Cyan
Write-Host "Dépôt : $Repo"
Write-Host "APK   : $ApkPath"

try {
    Invoke-RestMethod -Uri "https://api.github.com/repos/$Repo" -Headers $headers | Out-Null
} catch {
    if (-not $CreateRepo) {
        throw "Dépôt inaccessible. Vérifiez le nom `"$Repo`", le token et ses permissions."
    }
    $owner = $Repo.Split('/')[0]
    $name = $Repo.Split('/')[1]
    $me = Invoke-RestMethod -Uri "https://api.github.com/user" -Headers $headers
    $newRepo = @{ name = $name; private = $false; auto_init = $true } | ConvertTo-Json
    if ($me.login -ieq $owner) {
        Invoke-RestMethod -Method Post -Uri "https://api.github.com/user/repos" `
            -Headers $headers -Body $newRepo -ContentType "application/json" | Out-Null
    } else {
        Invoke-RestMethod -Method Post -Uri "https://api.github.com/orgs/$owner/repos" `
            -Headers $headers -Body $newRepo -ContentType "application/json" | Out-Null
    }
    Start-Sleep -Seconds 2
    Write-Host "Dépôt public $Repo créé." -ForegroundColor Green
}

# --- empreinte et taille ---
$size = (Get-Item $ApkPath).Length
$sha = [System.Security.Cryptography.SHA256]::Create()
$stream = [System.IO.File]::OpenRead($ApkPath)
try {
    $hash = ($sha.ComputeHash($stream) | ForEach-Object { $_.ToString("x2") }) -join ""
} finally {
    $stream.Dispose()
    $sha.Dispose()
}

$apkUrl = "https://github.com/$Repo/releases/latest/download/SirNiya_TV.apk"

# --- version.json ---
# Écrit en premier : sur un dépôt vide, ce premier fichier crée la branche main.
# Par défaut, seuls la version et le changelog changent : l'URL de l'APK est
# stable (release "latest"), donc il suffit de modifier versionCode/versionName
# dans version.json après avoir déposé le nouvel APK.
$versionData = [ordered]@{
    versionCode = $versionCode
    versionName = $versionName
    apkUrl      = $apkUrl
    changelog   = $Changelog
    mandatory   = $false
}
if ($WithChecksum) {
    $versionData.sizeBytes = $size
    $versionData.sha256 = $hash
}
$versionJson = $versionData | ConvertTo-Json -Depth 4

$localJson = Join-Path $Project "version.json"
[System.IO.File]::WriteAllText($localJson, $versionJson, (New-Object System.Text.UTF8Encoding($false)))

$contentUri = "https://api.github.com/repos/$Repo/contents/version.json"
$existing = $null
try {
    $existing = Invoke-RestMethod -Uri "$contentUri`?ref=$Branch" -Headers $headers
} catch {
    $existing = $null
}

$putBody = @{
    message = "SirNiya_TV v$versionName"
    content = [Convert]::ToBase64String([System.Text.Encoding]::UTF8.GetBytes($versionJson))
}
if ($existing -and $existing.sha) { $putBody.sha = $existing.sha }

try {
    $putBody.branch = $Branch
    Invoke-RestMethod -Method Put -Uri $contentUri `
        -Headers $headers -Body ($putBody | ConvertTo-Json -Depth 4) `
        -ContentType "application/json" | Out-Null
} catch {
    # Dépôt vide : la branche n'existe pas encore ; GitHub utilise la branche par défaut.
    $putBody.Remove("branch")
    Invoke-RestMethod -Method Put -Uri $contentUri `
        -Headers $headers -Body ($putBody | ConvertTo-Json -Depth 4) `
        -ContentType "application/json" | Out-Null
}

# --- release ---
$tag = $ReleaseTag
$releaseBody = @{
    tag_name   = $tag
    name       = "SirNiya_TV - derniere version"
    body       = "APK de la derniere version de SirNiya_TV."
    draft      = $false
    prerelease = $false
    make_latest = "true"
} | ConvertTo-Json -Depth 4

try {
    $release = Invoke-RestMethod -Method Post `
        -Uri "https://api.github.com/repos/$Repo/releases" `
        -Headers $headers -Body $releaseBody -ContentType "application/json"
} catch {
    $release = Invoke-RestMethod `
        -Uri "https://api.github.com/repos/$Repo/releases/tags/$tag" `
        -Headers $headers
}

# --- remplace l'ancien APK de la release ---
$assets = Invoke-RestMethod `
    -Uri "https://api.github.com/repos/$Repo/releases/$($release.id)/assets?per_page=100" `
    -Headers $headers
foreach ($asset in $assets) {
    if ($asset.name -eq "SirNiya_TV.apk") {
        Invoke-RestMethod -Method Delete `
            -Uri "https://api.github.com/repos/$Repo/releases/assets/$($asset.id)" `
            -Headers $headers | Out-Null
    }
}

$uploadUrl = "https://uploads.github.com/repos/$Repo/releases/$($release.id)/assets?name=SirNiya_TV.apk"
$uploadRaw = & curl.exe -sS -X POST `
    -H "Authorization: Bearer $Token" `
    -H "Accept: application/vnd.github+json" `
    -H "User-Agent: SirNiya_TV-Publisher" `
    -H "Content-Type: application/vnd.android.package-archive" `
    --data-binary "@$ApkPath" `
    $uploadUrl
$asset = $uploadRaw | ConvertFrom-Json
if (-not $asset.browser_download_url) {
    throw "Échec de l'upload de l'APK : $uploadRaw"
}

$rawUrl = "https://raw.githubusercontent.com/$Repo/$Branch/version.json"

Write-Host ""
Write-Host "Release      : $apkUrl" -ForegroundColor Green
Write-Host "version.json : $rawUrl" -ForegroundColor Green
Write-Host ""
Write-Host "URL à placer dans UpdateManager.VERSION_URL :" -ForegroundColor Yellow
Write-Host "  const val VERSION_URL = `"$rawUrl`""
Write-Host ""
Write-Host "Le fichier local version.json a aussi été mis à jour : $localJson"
