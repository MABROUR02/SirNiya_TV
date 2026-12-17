Param(
  [string]$InputFile = "servers.private.json",
  [string]$OutputFile = "servers.enc"
)
$plain = [System.IO.File]::ReadAllBytes($InputFile)
$key = [System.Text.Encoding]::UTF8.GetBytes("SirNiyaTV-OTA-24")
$iv = New-Object byte[] 12
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($iv)
$aes = [System.Security.Cryptography.AesGcm]::new($key)
$cipher = New-Object byte[] $plain.Length
$tag = New-Object byte[] 16
$aes.Encrypt($iv, $plain, $cipher, $tag)
$out = New-Object byte[] ($iv.Length + $cipher.Length + $tag.Length)
[Array]::Copy($iv,0,$out,0,$iv.Length)
[Array]::Copy($cipher,0,$out,$iv.Length,$cipher.Length)
[Array]::Copy($tag,0,$out,$iv.Length+$cipher.Length,$tag.Length)
[Convert]::ToBase64String($out) | Set-Content $OutputFile -Encoding ASCII
Write-Host "OK -> $OutputFile"
