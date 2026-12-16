# Capture les ecrans (menus) de SirNiya_TV depuis un appareil connecte via adb.
# Usage: .\capture_menus.ps1 -Device 192.168.3.40:5555

param(
    [string]$Device = "192.168.3.40:5555"
)

$ErrorActionPreference = "Stop"
$Sdk = "C:\Users\tudel\AppData\Local\Android\Sdk"
$Adb = Join-Path $Sdk "platform-tools\adb.exe"
$Out = "C:\Users\tudel\Desktop\APK_SirNiya_TV\screenshots"
$Run = Join-Path $Out (Get-Date -Format "yyyyMMdd-HHmmss")
New-Item -ItemType Directory -Force -Path $Run | Out-Null

& $Adb connect $Device | Out-Host
Start-Sleep -Seconds 1
$state = (& $Adb -s $Device get-state 2>&1)
if ($state -notmatch "device") { throw "Appareil $Device indisponible: $state" }

function Shot([string]$name) {
    $remote = "/sdcard/cz_$name.png"
    & $Adb -s $Device shell screencap -p $remote | Out-Null
    & $Adb -s $Device pull $remote (Join-Path $Run "$name.png") | Out-Null
    & $Adb -s $Device shell rm $remote | Out-Null
    Write-Host "  screenshot: $name.png"
}

function GetUi {
    $tmp = Join-Path $env:TEMP "cz_ui.xml"
    & $Adb -s $Device shell uiautomator dump /sdcard/cz_ui.xml | Out-Null
    & $Adb -s $Device pull /sdcard/cz_ui.xml $tmp | Out-Null
    return [xml](Get-Content $tmp -Raw)
}

function TapNode($ui, [string]$pattern) {
    $node = $ui.SelectNodes("//node") |
        Where-Object { ($_.text -match $pattern) -or ($_.'content-desc' -match $pattern) } |
        Select-Object -First 1
    if (-not $node) { Write-Host "  (introuvable: $pattern)"; return $false }
    $m = [regex]::Match($node.bounds, '\[(\d+),(\d+)\]\[(\d+),(\d+)\]')
    if (-not $m.Success) { return $false }
    $x = ([int]$m.Groups[1].Value + [int]$m.Groups[3].Value) / 2
    $y = ([int]$m.Groups[2].Value + [int]$m.Groups[4].Value) / 2
    & $Adb -s $Device shell input tap $x $y | Out-Null
    Start-Sleep -Milliseconds 900
    return $true
}

Write-Host "== Lancement de SirNiya_TV =="
& $Adb -s $Device shell am force-stop com.sirniya.tv | Out-Null
& $Adb -s $Device shell am start -n com.sirniya.tv/.MainActivity | Out-Null
Start-Sleep -Seconds 3
Shot "01-accueil"

$ui = GetUi
if (TapNode $ui "Ajouter un serveur|Serveurs") {
    Shot "02-serveurs"
    $ui2 = GetUi
    if (TapNode $ui2 "\+ Ajouter|Ajouter") {
        Shot "03-ajout-serveur"
        & $Adb -s $Device shell input keyevent 4 | Out-Null
        Start-Sleep -Milliseconds 600
    }
}

Write-Host "Dossier: $Run" -ForegroundColor Green
