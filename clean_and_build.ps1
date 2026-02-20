Set-Location $PSScriptRoot

$jbrPath = "C:\Program Files\Android\Android Studio\jbr"
if (-not $env:JAVA_HOME) {
    if (Test-Path $jbrPath) {
        $env:JAVA_HOME = $jbrPath
        Write-Host "Auto-detected JAVA_HOME: $jbrPath" -ForegroundColor Cyan
    }
}

Write-Host "Cleaning Gradle transform cache..." -ForegroundColor Yellow
$transforms = "$env:USERPROFILE\.gradle\caches\transforms-3"
if (Test-Path $transforms) {
    Remove-Item -Recurse -Force $transforms
    Write-Host "Deleted transforms-3." -ForegroundColor Green
} else {
    Write-Host "transforms-3 not found (already clean)." -ForegroundColor Gray
}

Write-Host "`nBuilding project..." -ForegroundColor Yellow
& .\gradlew.bat clean assembleDebug

if ($LASTEXITCODE -eq 0) {
    Write-Host "`nBUILD SUCCESSFUL" -ForegroundColor Green
} else {
    Write-Host "`nBUILD FAILED" -ForegroundColor Red
}
Read-Host "Press Enter to exit"
