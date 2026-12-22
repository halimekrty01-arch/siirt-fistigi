# npm run slayt: rapor/Siirt_Fistigi_Slaytlar.pptx dosyasini ayni adli PDF'e cevirir (K58).
# Slaytlarin kaynagi PowerPoint dosyasidir; PowerPoint'te duzenleyip kaydedin, sonra bunu calistirin.
$ErrorActionPreference = 'Stop'
$kaynak = Join-Path (Split-Path $PSScriptRoot) 'rapor\Siirt_Fistigi_Slaytlar.pptx'
$hedef = [IO.Path]::ChangeExtension($kaynak, '.pdf')
$zatenAcik = @(Get-Process POWERPNT -ErrorAction SilentlyContinue).Count -gt 0
$uygulama = New-Object -ComObject PowerPoint.Application
try {
    $sunum = $uygulama.Presentations.Open($kaynak, -1, 0, 0)
    $sunum.SaveAs($hedef, 32)
    Write-Host "PDF hazir: $hedef ($($sunum.Slides.Count) slayt)"
    $sunum.Close()
} finally {
    if (-not $zatenAcik) { $uygulama.Quit() }
    [void][Runtime.InteropServices.Marshal]::ReleaseComObject($uygulama)
}
