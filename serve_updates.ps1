# Petit serveur HTTP pour tester les mises à jour SirNiya_TV sur le réseau local.
#
# Usage :
#   powershell -ExecutionPolicy Bypass -File .\serve_updates.ps1
#   powershell -ExecutionPolicy Bypass -File .\serve_updates.ps1 -Demo
#
# Le script publie le dernier APK présent dans Desktop\APK_SirNiya_TV et génère
# update.json. L'application vérifie automatiquement cette adresse au démarrage
# (ou via Ajustes → Mises à jour → Vérifier maintenant).
#
# -Demo publie une version fictive (code + 1) pointant vers l'APK courant :
# pratique pour voir le dialogue de confirmation sans reconstruire l'application.

param(
    [int]$Port = 8090,
    [string]$ApkPath = "",
    [string]$Changelog = "Améliorations et corrections diverses.",
    [switch]$Demo
)

$ErrorActionPreference = "Stop"

$Backup = "C:\Users\tudel\Desktop\APK_SirNiya_TV"
$Aapt2  = "C:\Users\tudel\AppData\Local\Android\Sdk\build-tools\36.0.0\aapt2.exe"
$ServeDir = Join-Path $PSScriptRoot "build\update_server"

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

if ($Demo) {
    $parts = $versionName.Split('.')
    if ($parts.Length -ge 2) {
        $parts[1] = [string]([int]$parts[1] + 1)
        if ($parts.Length -ge 3) { $parts[2] = "0" }
        $versionName = $parts -join '.'
    }
    $versionCode += 1
    $Changelog = "Démonstration du dialogue de mise à jour.`n• Détection automatique au démarrage`n• Confirmation avant téléchargement`n• Installation avec la progression"
}

New-Item -ItemType Directory -Force -Path $ServeDir | Out-Null
$apkName = "SirNiya_TV_update.apk"
$apkTarget = Join-Path $ServeDir $apkName
Copy-Item $ApkPath $apkTarget -Force

$sha = [System.Security.Cryptography.SHA256]::Create()
$stream = [System.IO.File]::OpenRead($apkTarget)
try {
    $hash = ($sha.ComputeHash($stream) | ForEach-Object { $_.ToString("x2") }) -join ""
} finally {
    $stream.Dispose()
    $sha.Dispose()
}
$size = (Get-Item $apkTarget).Length
$manifest = [ordered]@{
    versionCode = $versionCode
    versionName = $versionName
    apkUrl      = $apkName
    sizeBytes   = $size
    sha256      = $hash
    changelog   = $Changelog
    mandatory   = $false
}
$json = $manifest | ConvertTo-Json -Depth 4
$jsonPath = Join-Path $ServeDir "update.json"
[System.IO.File]::WriteAllText($jsonPath, $json, (New-Object System.Text.UTF8Encoding($false)))

$ip = $null
try {
    $ip = [System.Net.Dns]::GetHostAddresses([System.Net.Dns]::GetHostName()) |
        Where-Object {
            $_.AddressFamily -eq [System.Net.Sockets.AddressFamily]::InterNetwork -and
            ($_.ToString() -like "192.168.*" -or $_.ToString() -like "10.*")
        } |
        ForEach-Object { $_.ToString() } |
        Select-Object -First 1
} catch { }
if (-not $ip) { $ip = "127.0.0.1" }

Write-Host ""
Write-Host "== Serveur de mises à jour SirNiya_TV ==" -ForegroundColor Cyan
Write-Host "Manifeste : http://${ip}:$Port/update.json"
Write-Host "APK       : http://${ip}:$Port/$apkName"
Write-Host "Version   : $versionName (code $versionCode)"
Write-Host "Fichier   : $ApkPath"
if ($Demo) { Write-Host "Mode DEMO : version fictive pour afficher le dialogue." -ForegroundColor Yellow }
Write-Host ""
Write-Host "Dans l'application : Ajustes -> Mises à jour -> Source, saisir l'adresse du manifeste." -ForegroundColor DarkGray
Write-Host "Ctrl+C pour arrêter." -ForegroundColor DarkGray
Write-Host ""

# Règle de pare-feu (nécessite les droits administrateur ; ignorée sinon).
$ruleName = "SirNiya_TV Update Server"
try {
    if (-not (Get-NetFirewallRule -DisplayName $ruleName -ErrorAction SilentlyContinue)) {
        New-NetFirewallRule -DisplayName $ruleName -Direction Inbound -Protocol TCP `
            -LocalPort $Port -Action Allow -Profile Private -ErrorAction Stop | Out-Null
        Write-Host "Règle de pare-feu ajoutée pour le port $Port." -ForegroundColor Green
    }
} catch {
    Write-Host "Pare-feu : autorisez PowerShell/Java sur le réseau privé si la tablette ne se connecte pas." -ForegroundColor Yellow
}

function Send-Response {
    param($Stream, [int]$Status, [string]$Reason, [string]$ContentType, [byte[]]$Body)
    $header = "HTTP/1.1 $Status $Reason`r`n" +
        "Content-Type: $ContentType`r`n" +
        "Content-Length: $($Body.Length)`r`n" +
        "Cache-Control: no-store`r`n" +
        "Connection: close`r`n`r`n"
    $headerBytes = [System.Text.Encoding]::ASCII.GetBytes($header)
    $Stream.Write($headerBytes, 0, $headerBytes.Length)
    if ($Body.Length -gt 0) { $Stream.Write($Body, 0, $Body.Length) }
    $Stream.Flush()
}

$listener = [System.Net.Sockets.TcpListener]::new([System.Net.IPAddress]::Any, $Port)
$listener.Start()

try {
    while ($true) {
        $client = $listener.AcceptTcpClient()
        try {
            $stream = $client.GetStream()
            $reader = New-Object System.IO.StreamReader($stream, [System.Text.Encoding]::ASCII, $false, 1024, $true)
            $requestLine = $reader.ReadLine()
            while ($true) {
                $line = $reader.ReadLine()
                if ($null -eq $line -or $line -eq "") { break }
            }

            $path = "/"
            if ($requestLine) {
                $parts = $requestLine.Split(' ')
                if ($parts.Length -ge 2) { $path = $parts[1].Split('?')[0] }
            }
            if ($path -eq "/") { $path = "/update.json" }

            $relative = [Uri]::UnescapeDataString($path.TrimStart('/'))
            $file = Join-Path $ServeDir $relative
            $resolved = [System.IO.Path]::GetFullPath($file)
            $rootResolved = [System.IO.Path]::GetFullPath($ServeDir)

            if ($resolved.StartsWith($rootResolved, [System.StringComparison]::OrdinalIgnoreCase) -and
                (Test-Path $resolved -PathType Leaf)) {
                $bytes = [System.IO.File]::ReadAllBytes($resolved)
                $ext = [System.IO.Path]::GetExtension($resolved).ToLowerInvariant()
                $type = switch ($ext) {
                    ".apk"  { "application/vnd.android.package-archive" }
                    ".json" { "application/json; charset=utf-8" }
                    default { "application/octet-stream" }
                }
                Send-Response -Stream $stream -Status 200 -Reason "OK" -ContentType $type -Body $bytes
                Write-Host "$(Get-Date -Format 'HH:mm:ss')  200  $path  ($([math]::Round($bytes.Length / 1MB, 1)) Mo)"
            } else {
                $body = [System.Text.Encoding]::UTF8.GetBytes("Introuvable")
                Send-Response -Stream $stream -Status 404 -Reason "Not Found" -ContentType "text/plain; charset=utf-8" -Body $body
                Write-Host "$(Get-Date -Format 'HH:mm:ss')  404  $path"
            }
        } catch {
            Write-Host "Erreur client : $($_.Exception.Message)" -ForegroundColor DarkYellow
        } finally {
            $client.Close()
        }
    }
} finally {
    $listener.Stop()
}
