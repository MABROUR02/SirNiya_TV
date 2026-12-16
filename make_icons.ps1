$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

$root = "C:\Users\tudel\SirNiya_TV\app\src\main\res"
$stadium = "C:\Users\tudel\Desktop\APK_SirNiya_TV\terrain.jpg"
$signature = "C:\Users\tudel\Desktop\1firma1.png"

$drawable = Join-Path $root "drawable-nodpi"
New-Item -ItemType Directory -Force -Path $drawable | Out-Null

# ---- Images de l'app ----
Copy-Item $stadium (Join-Path $drawable "splash_stadium.jpg") -Force
Copy-Item $signature (Join-Path $drawable "signature.png") -Force

# ---- Recadrage carré centré du stade ----
$src = [System.Drawing.Image]::FromFile($stadium)
$side = $src.Height                       # 1080
$sq = New-Object System.Drawing.Bitmap($side, $side)
$g = [System.Drawing.Graphics]::FromImage($sq)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
$g.DrawImage($src, (New-Object System.Drawing.Rectangle(0, 0, $side, $side)),
    (New-Object System.Drawing.Rectangle([int](($src.Width - $side) / 2), 0, $side, $side)),
    [System.Drawing.GraphicsUnit]::Pixel)
$g.Dispose()
$src.Dispose()

# ---- Lettres « CZ » rouges au centre de l'icône ----
$g = [System.Drawing.Graphics]::FromImage($sq)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit
$czFont = New-Object System.Drawing.Font("Arial Black", [int]($side * 0.40), [System.Drawing.FontStyle]::Bold, [System.Drawing.GraphicsUnit]::Pixel)
$czBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 226, 28, 34))
$czFormat = New-Object System.Drawing.StringFormat
$czFormat.Alignment = [System.Drawing.StringAlignment]::Center
$czFormat.LineAlignment = [System.Drawing.StringAlignment]::Center
$g.DrawString("CZ", $czFont, $czBrush, (New-Object System.Drawing.RectangleF(0, 0, $side, $side)), $czFormat)
$g.Dispose()
$czFont.Dispose(); $czBrush.Dispose(); $czFormat.Dispose()

function New-Resized([System.Drawing.Image]$image, [int]$w, [int]$h) {
    $bmp = New-Object System.Drawing.Bitmap($w, $h)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.DrawImage($image, 0, 0, $w, $h)
    $g.Dispose()
    return $bmp
}

function New-Masked([System.Drawing.Image]$image, [int]$size, [bool]$circle) {
    $bmp = New-Object System.Drawing.Bitmap($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.Clear([System.Drawing.Color]::Transparent)
    $path = New-Object System.Drawing.Drawing2D.GraphicsPath
    if ($circle) {
        $path.AddEllipse(0, 0, $size, $size)
    } else {
        $r = [int]($size * 0.20)
        $d = $r * 2
        $path.AddArc(0, 0, $d, $d, 180, 90)
        $path.AddArc($size - $d, 0, $d, $d, 270, 90)
        $path.AddArc($size - $d, $size - $d, $d, $d, 0, 90)
        $path.AddArc(0, $size - $d, $d, $d, 90, 90)
        $path.CloseFigure()
    }
    $g.SetClip($path)
    $g.DrawImage($image, 0, 0, $size, $size)
    $g.ResetClip()
    $g.Dispose()
    return $bmp
}

$densities = @{
    "mdpi" = 48; "hdpi" = 72; "xhdpi" = 96; "xxhdpi" = 144; "xxxhdpi" = 192
}
$adaptive = @{
    "mdpi" = 108; "hdpi" = 162; "xhdpi" = 216; "xxhdpi" = 324; "xxxhdpi" = 432
}

foreach ($d in $densities.Keys) {
    $dir = Join-Path $root "mipmap-$d"
    New-Item -ItemType Directory -Force -Path $dir | Out-Null
    $size = $densities[$d]

    $rounded = New-Masked $sq $size $false
    $rounded.Save((Join-Path $dir "ic_launcher.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $rounded.Dispose()

    $round = New-Masked $sq $size $true
    $round.Save((Join-Path $dir "ic_launcher_round.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $round.Dispose()

    $bg = New-Resized $sq $adaptive[$d] $adaptive[$d]
    $bg.Save((Join-Path $dir "ic_launcher_bg.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $bg.Dispose()
}

# ---- Banniere TV (320x180) : les launchers Android TV affichent cette tuile ----
$bannerW = 320; $bannerH = 180
$bannerSrc = [System.Drawing.Image]::FromFile($stadium)
$banner = New-Object System.Drawing.Bitmap($bannerW, $bannerH)
$bg = [System.Drawing.Graphics]::FromImage($banner)
$bg.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$bg.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
$bg.DrawImage($bannerSrc, (New-Object System.Drawing.Rectangle(0, 0, $bannerW, $bannerH)))
$bannerSrc.Dispose()
$shade = New-Object System.Drawing.Drawing2D.LinearGradientBrush(
    (New-Object System.Drawing.Rectangle(0, 0, $bannerW, $bannerH)),
    [System.Drawing.Color]::FromArgb(215, 5, 10, 22),
    [System.Drawing.Color]::FromArgb(40, 5, 10, 22),
    0)
$bg.FillRectangle($shade, 0, 0, $bannerW, $bannerH)
$bg.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit
$titleFont = New-Object System.Drawing.Font("Arial", 30, [System.Drawing.FontStyle]::Bold, [System.Drawing.GraphicsUnit]::Pixel)
$subFont = New-Object System.Drawing.Font("Arial", 12, [System.Drawing.FontStyle]::Regular, [System.Drawing.GraphicsUnit]::Pixel)
$white = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
$red = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 226, 28, 34))
$softBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 184, 194, 217))
$bg.DrawString("CZ", $titleFont, $red, 18, 44)
$bg.DrawString("SirNiya_TV", $titleFont, $white, 84, 40)
$bg.DrawString("IPTV - Box, TV, tablette", $subFont, $softBrush, 86, 82)
$bg.Dispose()
$bannerPath = Join-Path $drawable "tv_banner.png"
$banner.Save($bannerPath, [System.Drawing.Imaging.ImageFormat]::Png)
$banner.Dispose(); $titleFont.Dispose(); $subFont.Dispose(); $white.Dispose(); $red.Dispose(); $softBrush.Dispose(); $shade.Dispose()

# ---- Aperçu de l'icône pour la documentation ----
$preview = New-Object System.Drawing.Bitmap(1120, 420, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$pg = [System.Drawing.Graphics]::FromImage($preview)
$pg.Clear([System.Drawing.Color]::FromArgb(10, 15, 28))
$pg.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$bigRounded = New-Masked $sq 300 $false
$bigCircle = New-Masked $sq 300 $true
$pg.DrawImage($bigRounded, 60, 60, 300, 300)
$pg.DrawImage($bigCircle, 410, 60, 300, 300)
$adapt = New-Masked $sq 300 $true   # aperçu du masque adaptatif (cercle)
$pg.DrawImage($adapt, 760, 60, 300, 300)
$pg.Dispose()
$bigRounded.Dispose(); $bigCircle.Dispose(); $adapt.Dispose()
$iconPreview = "C:\Users\tudel\Desktop\APK_SirNiya_TV\icon-preview-v0.2.3.png"
$preview.Save($iconPreview, [System.Drawing.Imaging.ImageFormat]::Png)
$preview.Dispose()
$sq.Dispose()

"OK : icônes générées"
Get-ChildItem $root -Recurse -File | Select-Object FullName, Length | Format-Table -AutoSize
