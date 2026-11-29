$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $Root

Write-Host '[1/4] Building kTndlc Fabric mod...'
if (Test-Path '.\gradlew.bat') {
    & .\gradlew.bat build
} else {
    & gradle build
}
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed with exit code $LASTEXITCODE" }

$Jar = Join-Path $Root 'build\libs\ktndlc-client-1.3.7.jar'
if (-not (Test-Path $Jar)) { throw "Expected mod JAR not found: $Jar" }
$Assets = Join-Path $Root 'launcher\assets'
New-Item -ItemType Directory -Force -Path $Assets | Out-Null
Copy-Item $Jar (Join-Path $Assets 'ktndlc-client-1.3.7.jar') -Force

Write-Host '[2/4] Preparing Python environment...'
$Venv = Join-Path $Root '.venv-launcher'
if (-not (Test-Path $Venv)) { py -3.11 -m venv $Venv }
$Python = Join-Path $Venv 'Scripts\python.exe'
& $Python -m pip install --upgrade pip
if ($LASTEXITCODE -ne 0) { throw 'pip upgrade failed' }
& $Python -m pip install -r '.\launcher\requirements.txt'
if ($LASTEXITCODE -ne 0) { throw 'Python dependency installation failed' }

Write-Host '[3/4] Packaging standalone launcher...'
& $Python -m PyInstaller --noconfirm --clean --windowed --name kTndlcLauncher `
    --add-data "$Assets;assets" `
    --collect-all minecraft_launcher_lib `
    --collect-all PySide6 `
    '.\launcher\main.py'
if ($LASTEXITCODE -ne 0) { throw 'PyInstaller packaging failed' }

Write-Host '[4/4] Complete.'
Write-Host "Launcher: $Root\dist\kTndlcLauncher\kTndlcLauncher.exe"
Write-Host 'This is an onedir build. Zip the entire dist\kTndlcLauncher folder to distribute it.'
