Add-Type -AssemblyName System.Drawing

function Create-Event-Poster($filename, $title, $subtitle, $c1, $c2, $category) {
    $bmp = New-Object System.Drawing.Bitmap(800, 500)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias

    $p1 = New-Object System.Drawing.Point(0, 0)
    $p2 = New-Object System.Drawing.Point(800, 500)
    $brush = New-Object System.Drawing.Drawing2D.LinearGradientBrush($p1, $p2, $c1, $c2)
    $g.FillRectangle($brush, 0, 0, 800, 500)

    # Accent decorative banner
    $bannerBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(180, 0, 0, 0))
    $g.FillRectangle($bannerBrush, 0, 320, 800, 180)

    # Category Tag Box
    $catBg = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(230, 255, 109, 0))
    $g.FillRectangle($catBg, 40, 40, 220, 45)
    $fontCat = New-Object System.Drawing.Font('Segoe UI', 14, [System.Drawing.FontStyle]::Bold)
    $g.DrawString($category.ToUpper(), $fontCat, [System.Drawing.Brushes]::White, 55, 50)

    # Title & Subtitle
    $fontTitle = New-Object System.Drawing.Font('Segoe UI', 28, [System.Drawing.FontStyle]::Bold)
    $fontSub = New-Object System.Drawing.Font('Segoe UI', 16, [System.Drawing.FontStyle]::Regular)

    $g.DrawString($title, $fontTitle, [System.Drawing.Brushes]::White, 40, 340)
    $g.DrawString($subtitle, $fontSub, [System.Drawing.Brushes]::Khaki, 40, 410)

    $outPath = "C:\Users\wenoc\OneDrive\Desktop\PROJECT ASSIGNMENT\app\src\main\res\drawable\" + $filename
    $bmp.Save($outPath, [System.Drawing.Imaging.ImageFormat]::Png)

    $g.Dispose()
    $bmp.Dispose()
}

$purple = [System.Drawing.Color]::FromArgb(255, 74, 20, 140)
$orange = [System.Drawing.Color]::FromArgb(255, 255, 109, 0)
$blue = [System.Drawing.Color]::FromArgb(255, 2, 136, 209)
$green = [System.Drawing.Color]::FromArgb(255, 46, 125, 50)
$red = [System.Drawing.Color]::FromArgb(255, 198, 40, 40)
$teal = [System.Drawing.Color]::FromArgb(255, 0, 150, 136)
$indigo = [System.Drawing.Color]::FromArgb(255, 40, 53, 147)
$pink = [System.Drawing.Color]::FromArgb(255, 173, 20, 87)

Create-Event-Poster "event_tech.png" "Nairobi Tech Summit 2025" "KICC, Nairobi • Fri, 15 Aug 2025" $purple $blue "TECHNOLOGY"
Create-Event-Poster "event_music.png" "SolFest Kenya Concert" "Uhuru Gardens • Sat, 20 Sep 2025" $pink $orange "MUSIC CONCERTS"
Create-Event-Poster "event_sports.png" "Safari Sevens Rugby 2025" "RFUEA Grounds • Sat, 11 Oct 2025" $green $teal "SPORTS"
Create-Event-Poster "event_workshop.png" "AI & Data Science Masterclass" "iHub Nairobi • Wed, 05 Nov 2025" $blue $indigo "WORKSHOPS"
Create-Event-Poster "event_university.png" "Strathmore Career Fair" "Strathmore University • Thu, 20 Nov 2025" $indigo $purple "UNIVERSITY"
Create-Event-Poster "event_business.png" "East Africa Business Expo" "Kempinski Nairobi • Mon, 01 Dec 2025" $purple $indigo "BUSINESS"
Create-Event-Poster "event_festival.png" "Nairobi Cultural Food Festival" "Arboretum Park • Sat, 13 Dec 2025" $orange $red "FESTIVALS"
Create-Event-Poster "event_community.png" "National Worship Conference" "Nyayo Stadium • Sun, 28 Dec 2025" $teal $blue "COMMUNITY"
Create-Event-Poster "event_camping.png" "Naivasha Festival & Camping" "Hell's Gate Naivasha • Fri, 02 Jan 2026" $red $orange "FESTIVALS"
Create-Event-Poster "event_beach.png" "Mombasa Beach Music Carnival" "Nyali Beach Mombasa • Sat, 10 Jan 2026" $blue $pink "MUSIC CONCERTS"

Write-Host "All 10 PNG event poster images created successfully!"
