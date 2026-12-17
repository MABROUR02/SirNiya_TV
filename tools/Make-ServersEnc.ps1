Param(
  [string]$InputFile = "servers.private.json",
  [string]$OutputFile = "servers.enc"
)
$plain = [System.IO.File]::ReadAllBytes($InputFile)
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
[Convert]::ToBase64String($out) | Set-Content $OutputFile -Encoding ASCII
Write-Host "OK -> $OutputFile"
