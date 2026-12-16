# Build SirNiya_TV -> APK, backup to Desktop\APK_SirNiya_TV, optional install on device.
# Usage:
#   .\build_apk.ps1                      # debug APK + backup
#   .\build_apk.ps1 -Install -Device 192.168.3.40:5555
#   .\build_apk.ps1 -Release             # unsigned release APK (needs signing config to install)

param(
    [switch]$Install,
    [switch]$Release,
    [string]$Device = "192.168.3.40:5555"
)

$ErrorActionPreference = "Stop"

$Proj    = "C:\Users\tudel\SirNiya_TV"
$Sdk     = "C:\Users\tudel\AppData\Local\Android\Sdk"
$Backup  = "C:\Users\tudel\Desktop\APK_SirNiya_TV"
$Gradle  = "C:\Users\tudel\.gradle\wrapper\dists\gradle-8.11.1-bin\bpt9gzteqjrbo1mjrsomdt32c\gradle-8.11.1\bin\gradle.bat"
$Adb     = Join-Path $Sdk "platform-tools\adb.exe"

# --- locate JDK 17 (required by AGP 8.7) ---
$Jdk = Get-ChildItem "C:\Users\tudel\AndroidDev" -Directory -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -like "jdk17*" } |
    Sort-Object Name -Descending |
    Select-Object -First 1 -ExpandProperty FullName
if (-not $Jdk -or -not (Test-Path (Join-Path $Jdk "bin\java.exe"))) {
    throw "JDK 17 introuvable dans C:\Users\tudel\AndroidDev (jdk17*)."
}

$env:JAVA_HOME       = $Jdk
$env:ANDROID_HOME    = $Sdk
$env:ANDROID_SDK_ROOT = $Sdk
$env:Path = "$Jdk\bin;$Sdk\platform-tools;$env:Path"

New-Item -ItemType Directory -Force -Path $Backup | Out-Null

# --- version info ---
$gradleFile = Get-Content (Join-Path $Proj "app\build.gradle.kts") -Raw
$versionName = [regex]::Match($gradleFile, 'versionName\s*=\s*"([^"]+)"').Groups[1].Value
$versionCode = [regex]::Match($gradleFile, 'versionCode\s*=\s*(\d+)').Groups[1].Value
if (-not $versionName) { $versionName = "0.0.0" }
if (-not $versionCode) { $versionCode = "0" }

$variant = if ($Release) { "release" } else { "debug" }
$task    = if ($Release) { "assembleRelease" } else { "assembleDebug" }
$apkPath = Join-Path $Proj "app\build\outputs\apk\$variant\app-$variant.apk"

Write-Host "== Build $variant v$versionName ($versionCode) ==" -ForegroundColor Cyan
& $Gradle -p $Proj $task --no-daemon
if ($LASTEXITCODE -ne 0) { throw "Echec du build (code $LASTEXITCODE)." }
if (-not (Test-Path $apkPath)) { throw "APK introuvable: $apkPath" }

# --- backup ---
$stamp  = Get-Date -Format "yyyyMMdd-HHmmss"
$named  = Join-Path $Backup "SirNiya_TV_v${versionName}_${variant}_$stamp.apk"
$latest = Join-Path $Backup "SirNiya_TV_latest_${variant}.apk"
Copy-Item $apkPath $named -Force
Copy-Item $apkPath $latest -Force
(Get-Item $named).LastWriteTime = Get-Date
(Get-Item $latest).LastWriteTime = Get-Date

$hash = (Get-FileHash $named -Algorithm SHA256).Hash
$size = [math]::Round((Get-Item $named).Length / 1MB, 2)
@"
date=$((Get-Date).ToString("s"))
version=$versionName
versionCode=$versionCode
variant=$variant
file=$(Split-Path $named -Leaf)
sizeMB=$size
sha256=$hash
"@ | Set-Content (Join-Path $Backup "latest_$variant.txt") -Encoding UTF8

Write-Host "APK   : $named" -ForegroundColor Green
Write-Host "Taille: $size Mo" -ForegroundColor Green
Write-Host "SHA256: $hash" -ForegroundColor Green
Write-Host "Copie : $latest" -ForegroundColor Green

# --- appareils ADB (informatif) ---
function Get-AdbDevices {
    @(& $Adb devices | Select-Object -Skip 1 | Where-Object { $_ -match "\sdevice$" } |
        ForEach-Object { ($_ -split "\s+")[0] })
}
$connected = Get-AdbDevices
if ($connected.Count -eq 0) {
    Write-Host "Aucune tablette detectee : APK compile et sauvegarde sur le bureau." -ForegroundColor Yellow
} else {
    Write-Host "Appareil(s) ADB detecte(s) : $($connected -join ', ')" -ForegroundColor Green
}

# --- install (optionnel, sans echec si la tablette est absente) ---
if ($Install) {
    Write-Host "== Installation ==" -ForegroundColor Cyan
    if ($connected -notcontains $Device) {
        & $Adb connect $Device | Out-Host
        $connected = Get-AdbDevices
    }
    $target = if ($connected -contains $Device) { $Device }
              elseif ($connected.Count -gt 0) { $connected[0] }
              else { $null }
    if (-not $target) {
        Write-Warning "Tablette non detectee. APK compile et sauvegarde ici : $named"
    } else {
        & $Adb -s $target install -r $latest
        if ($LASTEXITCODE -ne 0) { Write-Warning "adb install a echoue sur $target (APK sauvegarde quand meme)." }
        else { Write-Host "Installe sur $target" -ForegroundColor Green }
    }
}
