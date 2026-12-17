Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
[System.Windows.Forms.Application]::EnableVisualStyles()

$ErrorActionPreference = "Stop"
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$configPath = Join-Path $scriptDir "sirniya_ota_config.json"
$listPath = Join-Path $scriptDir "servers.private.json"

function Load-Config {
  if (Test-Path $configPath) { return Get-Content $configPath -Raw | ConvertFrom-Json }
  return [pscustomobject]@{ githubToken=""; repo="MABROUR02/SirNiya_TV"; branch="main" }
}
function Save-Config($cfg) { $cfg | ConvertTo-Json | Set-Content $configPath -Encoding UTF8 }
function Load-List {
  if (Test-Path $listPath) { return Get-Content $listPath -Raw -Encoding UTF8 | ConvertFrom-Json }
  return [pscustomobject]@{ _help="Liste privee SirNiya_TV"; all=@(); targets=@{} }
}
function Save-List($data) { $data | ConvertTo-Json -Depth 30 | Set-Content $listPath -Encoding UTF8 }
function New-OtpCode {
  $slot = [Math]::Floor(([DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()) / 300000)
  $secret = [System.Text.Encoding]::UTF8.GetBytes("SirNiya_TV_OTA_2026_SECRET")
  $msg = [System.Text.Encoding]::UTF8.GetBytes([string]$slot)
  $hmac = [System.Security.Cryptography.HMACSHA256]::new($secret)
  $bytes = $hmac.ComputeHash($msg)
  $value = (($bytes[0] -band 0x7f) -shl 24) -bor (($bytes[1] -band 0xff) -shl 16) -bor (($bytes[2] -band 0xff) -shl 8) -bor ($bytes[3] -band 0xff)
  $code = (( $value % 10000) + 10000) % 10000
  return $code.ToString().PadLeft(4,'0')
}
function Make-ServersEnc($jsonText) {
  $plain = [System.Text.Encoding]::UTF8.GetBytes($jsonText)
  $key = [System.Text.Encoding]::UTF8.GetBytes("SirNiyaTV-OTA-24")
  $macKey = [System.Text.Encoding]::UTF8.GetBytes("SirNiyaTV-OTA-HMAC-2026!!")
  $iv = New-Object byte[] 16
  [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($iv)
  $aes = [System.Security.Cryptography.Aes]::Create()
  $aes.Mode = [System.Security.Cryptography.CipherMode]::CBC
  $aes.Padding = [System.Security.Cryptography.PaddingMode]::PKCS7
  $aes.Key = $key
  $aes.IV = $iv
  $enc = $aes.CreateEncryptor().TransformFinalBlock($plain,0,$plain.Length)
  $data = New-Object byte[] ($iv.Length + $enc.Length)
  [Array]::Copy($iv,0,$data,0,$iv.Length)
  [Array]::Copy($enc,0,$data,$iv.Length,$enc.Length)
  $h = [System.Security.Cryptography.HMACSHA256]::new($macKey)
  $tag = $h.ComputeHash($data)
  $out = New-Object byte[] ($data.Length + $tag.Length)
  [Array]::Copy($data,0,$out,0,$data.Length)
  [Array]::Copy($tag,0,$out,$data.Length,$tag.Length)
  return [Convert]::ToBase64String($out)
}
function Upload-ToGitHub($cfg, $contentText, $remotePath, $message) {
  if ([string]::IsNullOrWhiteSpace($cfg.githubToken)) { throw "Token GitHub manquant." }
  $headers = @{ Authorization = "token $($cfg.githubToken)"; "User-Agent"="SirNiya-OTA"; Accept="application/vnd.github+json" }
  $uri = "https://api.github.com/repos/$($cfg.repo)/contents/$remotePath"
  $sha = $null
  try { $existing = Invoke-RestMethod -Method Get -Uri $uri -Headers $headers; $sha = $existing.sha } catch {}
  $body = @{ message=$message; content=[Convert]::ToBase64String([System.Text.Encoding]::UTF8.GetBytes($contentText)); branch=$cfg.branch }
  if ($sha) { $body.sha = $sha }
  Invoke-RestMethod -Method Put -Uri $uri -Headers $headers -Body ($body | ConvertTo-Json) -ContentType "application/json" | Out-Null
}

$cfg = Load-Config
$data = Load-List

$form = New-Object System.Windows.Forms.Form
$form.Text = "SirNiya_TV OTA Manager"
$form.Size = New-Object System.Drawing.Size(860,720)
$form.StartPosition = "CenterScreen"
$form.BackColor = [System.Drawing.Color]::FromArgb(20,22,28)
$form.ForeColor = [System.Drawing.Color]::White

$font = New-Object System.Drawing.Font("Segoe UI",10)
function New-Label($text,$x,$y,$w=120){ $l=New-Object System.Windows.Forms.Label; $l.Text=$text; $l.Location=New-Object System.Drawing.Point($x,$y); $l.Size=New-Object System.Drawing.Size($w,24); $l.Font=$font; $l.ForeColor=[System.Drawing.Color]::White; return $l }
function New-Box($x,$y,$w=220){ $t=New-Object System.Windows.Forms.TextBox; $t.Location=New-Object System.Drawing.Point($x,$y); $t.Size=New-Object System.Drawing.Size($w,28); $t.Font=$font; return $t }

$form.Controls.Add((New-Label "Repo GitHub:" 15 15 100))
$repoBox = New-Box 120 12 300; $repoBox.Text = $cfg.repo; $form.Controls.Add($repoBox)
$form.Controls.Add((New-Label "Branche:" 440 15 70))
$branchBox = New-Box 515 12 100; $branchBox.Text = $cfg.branch; $form.Controls.Add($branchBox)
$form.Controls.Add((New-Label "Token GitHub:" 15 50 100))
$tokenBox = New-Box 120 47 495; $tokenBox.UseSystemPasswordChar=$true; $tokenBox.Text=$cfg.githubToken; $form.Controls.Add($tokenBox)
$saveCfgBtn = New-Object System.Windows.Forms.Button; $saveCfgBtn.Text="Sauver config"; $saveCfgBtn.Location=New-Object System.Drawing.Point(630,45); $saveCfgBtn.Size=New-Object System.Drawing.Size(120,32); $saveCfgBtn.BackColor=[System.Drawing.Color]::FromArgb(60,60,70); $form.Controls.Add($saveCfgBtn)

$form.Controls.Add((New-Label "Type:" 15 100 50))
$typeBox = New-Object System.Windows.Forms.ComboBox; $typeBox.Location=New-Object System.Drawing.Point(70,97); $typeBox.Size=New-Object System.Drawing.Size(120,28); $typeBox.DropDownStyle='DropDownList'; $typeBox.Items.AddRange(@('m3u','xtream','stalker')); $typeBox.SelectedIndex=0; $form.Controls.Add($typeBox)
$form.Controls.Add((New-Label "Nom:" 210 100 50))
$nameBox = New-Box 260 97 180; $form.Controls.Add($nameBox)
$form.Controls.Add((New-Label "URL/Host:" 460 100 70))
$urlBox = New-Box 535 97 290; $form.Controls.Add($urlBox)

$form.Controls.Add((New-Label "User (xtream):" 15 135 100))
$userBox = New-Box 120 132 180; $form.Controls.Add($userBox)
$form.Controls.Add((New-Label "Pass/MAC:" 320 135 80))
$passBox = New-Box 400 132 180; $form.Controls.Add($passBox)
$form.Controls.Add((New-Label "Output:" 600 135 50))
$outBox = New-Box 655 132 80; $outBox.Text="ts"; $form.Controls.Add($outBox)

$addBtn = New-Object System.Windows.Forms.Button; $addBtn.Text="Ajouter a la liste"; $addBtn.Location=New-Object System.Drawing.Point(15,175); $addBtn.Size=New-Object System.Drawing.Size(160,36); $addBtn.BackColor=[System.Drawing.Color]::FromArgb(0,150,90); $addBtn.ForeColor=[System.Drawing.Color]::White; $form.Controls.Add($addBtn)
$removeBtn = New-Object System.Windows.Forms.Button; $removeBtn.Text="Supprimer selection"; $removeBtn.Location=New-Object System.Drawing.Point(185,175); $removeBtn.Size=New-Object System.Drawing.Size(160,36); $removeBtn.BackColor=[System.Drawing.Color]::FromArgb(90,50,50); $removeBtn.ForeColor=[System.Drawing.Color]::White; $form.Controls.Add($removeBtn)
$sendBtn = New-Object System.Windows.Forms.Button; $sendBtn.Text="Envoyer sur GitHub (OTA)"; $sendBtn.Location=New-Object System.Drawing.Point(355,175); $sendBtn.Size=New-Object System.Drawing.Size(210,36); $sendBtn.BackColor=[System.Drawing.Color]::FromArgb(0,120,200); $sendBtn.ForeColor=[System.Drawing.Color]::White; $form.Controls.Add($sendBtn)
$codeBtn = New-Object System.Windows.Forms.Button; $codeBtn.Text="Generer un code"; $codeBtn.Location=New-Object System.Drawing.Point(575,175); $codeBtn.Size=New-Object System.Drawing.Size(140,36); $codeBtn.BackColor=[System.Drawing.Color]::FromArgb(220,140,0); $codeBtn.ForeColor=[System.Drawing.Color]::Black; $form.Controls.Add($codeBtn)
$codeLabel = New-Object System.Windows.Forms.Label; $codeLabel.Text="----"; $codeLabel.Location=New-Object System.Drawing.Point(730,175); $codeLabel.Size=New-Object System.Drawing.Size(90,36); $codeLabel.Font=New-Object System.Drawing.Font("Segoe UI",18,[System.Drawing.FontStyle]::Bold); $codeLabel.ForeColor=[System.Drawing.Color]::FromArgb(0,230,118); $form.Controls.Add($codeLabel)

$listBox = New-Object System.Windows.Forms.ListBox
$listBox.Location=New-Object System.Drawing.Point(15,225)
$listBox.Size=New-Object System.Drawing.Size(810,360)
$listBox.Font=New-Object System.Drawing.Font("Consolas",9)
$form.Controls.Add($listBox)

$status = New-Object System.Windows.Forms.Label
$status.Location=New-Object System.Drawing.Point(15,595)
$status.Size=New-Object System.Drawing.Size(810,60)
$status.Font=$font
$status.ForeColor=[System.Drawing.Color]::FromArgb(180,255,180)
$status.Text = "Pret."
$form.Controls.Add($status)

function Refresh-ListBox {
  $listBox.Items.Clear()
  foreach ($s in $data.all) { [void]$listBox.Items.Add("[$($s.type)] $($s.name)  |  $($s.url)$($s.host)$($s.portalUrl)") }
  $status.Text = "Serveurs dans la liste: $($data.all.Count)"
}
Refresh-ListBox

$saveCfgBtn.Add_Click({
  $cfg.githubToken = $tokenBox.Text.Trim()
  $cfg.repo = $repoBox.Text.Trim()
  $cfg.branch = $branchBox.Text.Trim()
  Save-Config $cfg
  $status.Text = "Config sauvegardee."
})

$addBtn.Add_Click({
  try {
    $name = $nameBox.Text.Trim(); $url = $urlBox.Text.Trim(); $type = $typeBox.SelectedItem.ToString()
    if (-not $name -or -not $url) { throw "Nom et URL/Host requis." }
    $entry = [ordered]@{ type=$type; id=[guid]::NewGuid().ToString(); name=$name; enabled=$true }
    switch ($type) {
      'm3u' { $entry.url = $url }
      'xtream' { $entry.host=$url; $entry.username=$userBox.Text.Trim(); $entry.password=$passBox.Text.Trim(); $entry.output=$outBox.Text.Trim() }
      'stalker' { $entry.portalUrl=$url; $entry.macAddress=$passBox.Text.Trim() }
    }
    $data.all += [pscustomobject]$entry
    Save-List $data
    Refresh-ListBox
    $nameBox.Text=""; $urlBox.Text=""; $userBox.Text=""; $passBox.Text=""
    $status.Text = "Serveur ajoute localement. Cliquez 'Envoyer sur GitHub (OTA)' pour publier."
  } catch { [System.Windows.Forms.MessageBox]::Show($_.Exception.Message,"Erreur") }
})

$removeBtn.Add_Click({
  $i = $listBox.SelectedIndex
  if ($i -ge 0) {
    $new = @()
    for ($j=0; $j -lt $data.all.Count; $j++) { if ($j -ne $i) { $new += $data.all[$j] } }
    $data.all = $new
    Save-List $data
    Refresh-ListBox
  }
})

$sendBtn.Add_Click({
  try {
    $cfg.githubToken = $tokenBox.Text.Trim(); $cfg.repo=$repoBox.Text.Trim(); $cfg.branch=$branchBox.Text.Trim()
    Save-Config $cfg
    Save-List $data
    $jsonText = $data | ConvertTo-Json -Depth 30
    $enc = Make-ServersEnc $jsonText
    Upload-ToGitHub $cfg $enc "servers.enc" "Mise a jour OTA serveurs (servers.enc)"
    $status.Text = "Envoye sur GitHub (servers.enc). Les box peuvent maintenant mettre a jour avec le code OTA."
    [System.Windows.Forms.MessageBox]::Show("Envoye sur GitHub avec succes.","SirNiya_TV")
  } catch { [System.Windows.Forms.MessageBox]::Show($_.Exception.Message,"Erreur envoi") }
})

$codeBtn.Add_Click({
  $code = New-OtpCode
  $codeLabel.Text = $code
  $status.Text = "Code OTA: $code (valide 5 minutes). Donnez ce code a l'utilisateur."
})

[void]$form.ShowDialog()

