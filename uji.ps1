# Menjalankan semua uji. Dari folder tubes_pp2_chahihu:
#   powershell -ExecutionPolicy Bypass -File uji.ps1
# Uji database mengimpor ulang database/schema.sql dan data_uji.sql.
# Jangan dipakai pada database yang berisi data asli.
Set-Location $PSScriptRoot
if (Test-Path bin) { Remove-Item -Recurse -Force bin }
$sumber = Get-ChildItem -Recurse src, test -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -Xlint:all -d bin -cp "lib/*" $sumber
if ($LASTEXITCODE -ne 0) { Write-Host 'Compile gagal'; exit 1 }
$akar = (Resolve-Path test).Path
$gagal = @()
$daftar = Get-ChildItem -Recurse test -Filter 'Uji*.java' | Where-Object { $_.BaseName -ne 'Uji' } | Sort-Object FullName
foreach ($f in $daftar) {
    $kelas = ($f.FullName.Substring($akar.Length + 1) -replace '\.java$', '') -replace '[\\/]', '.'
    Write-Host "== $kelas"
    $keluaran = & java -cp "bin;lib/*" $kelas 2>&1
    $kode = $LASTEXITCODE
    $keluaran | Where-Object { "$_" -notlike 'LULUS:*' } | ForEach-Object { Write-Host "$_" }
    if ($kode -ne 0) { $gagal += $kelas }
}
if ($gagal.Count -gt 0) { Write-Host "UJI GAGAL: $($gagal -join ', ')"; exit 1 }
Write-Host 'SEMUA UJI LULUS'