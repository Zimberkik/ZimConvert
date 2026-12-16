param(
    [string]$Version = "2.0.0"
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$stage = Join-Path $root "stage"
$out   = Join-Path $root "out"

if (-not (Test-Path (Join-Path $stage "ffmpeg\bin\ffmpeg.exe"))) {
    throw "Нет stage\ffmpeg\bin\ffmpeg.exe — положи туда ffmpeg и ffprobe"
}

if (Test-Path $out) { Remove-Item $out -Recurse -Force }
New-Item -ItemType Directory $out | Out-Null
Copy-Item (Join-Path $root "icon.png") $out -Force

javac -encoding UTF-8 -d $out (Join-Path $root "ZimConvert.java")
if ($LASTEXITCODE -ne 0) { throw "javac failed" }

$jar = Join-Path $root "ZimConvert.jar"
if (Test-Path $jar) { Remove-Item $jar -Force }
jar --create --file $jar --main-class ZimConvert -C $out .
if ($LASTEXITCODE -ne 0) { throw "jar failed" }

Copy-Item $jar (Join-Path $stage "ZimConvert.jar") -Force

New-Item -ItemType Directory (Join-Path $root "dist") -Force | Out-Null
jpackage --type exe --name ZimConvert --app-version $Version `
    --input $stage --main-jar ZimConvert.jar --main-class ZimConvert `
    --icon (Join-Path $root "icon.ico") --dest (Join-Path $root "dist") `
    --win-shortcut --win-menu
if ($LASTEXITCODE -ne 0) { throw "jpackage failed" }

"OK: dist\ZimConvert-$Version.exe"
