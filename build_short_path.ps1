# Build with short Gradle cache path (avoids Windows long path errors)
Set-Location $PSScriptRoot

$jbrPath = "C:\Program Files\Android\Android Studio\jbr"
if (-not $env:JAVA_HOME) {
    if (Test-Path $jbrPath) {
        $env:JAVA_HOME = $jbrPath
        Write-Host "Auto-detected JAVA_HOME: $jbrPath" -ForegroundColor Cyan
    } else {
        Write-Host "ERROR: JAVA_HOME is not set and Android Studio JBR was not found." -ForegroundColor Red
        Read-Host "Press Enter to exit"
        exit 1
    }
}

$env:GRADLE_USER_HOME = "C:\g"
if (-not (Test-Path "C:\g")) { New-Item -ItemType Directory -Path "C:\g" | Out-Null }

Write-Host "Gradle cache: C:\g" -ForegroundColor Cyan
Write-Host "Removing old transforms..." -ForegroundColor Yellow
Remove-Item -Recurse -Force "C:\g\caches\transforms-3" -ErrorAction SilentlyContinue

Write-Host "Building..." -ForegroundColor Green
& .\gradlew.bat assembleDebug

if ($LASTEXITCODE -eq 0) {
    Write-Host "`nBUILD SUCCESSFUL" -ForegroundColor Green
} else {
    Write-Host "`nBUILD FAILED" -ForegroundColor Red
}
Read-Host "Press Enter to exit"
