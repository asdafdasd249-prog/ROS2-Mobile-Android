# مسح كاش Gradle بالكامل ثم البناء
Set-Location $PSScriptRoot

$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"

Write-Host "Removing Gradle transforms cache..." -ForegroundColor Yellow
$t = "$env:USERPROFILE\.gradle\caches\transforms-3"
if (Test-Path $t) {
    Remove-Item -Recurse -Force $t -ErrorAction SilentlyContinue
    Write-Host "  Deleted transforms-3" -ForegroundColor Gray
}

Write-Host "`nBuilding..." -ForegroundColor Cyan
& .\gradlew.bat clean assembleDebug --no-build-cache --refresh-dependencies

Write-Host "`nDone." -ForegroundColor Green
Read-Host "Press Enter to exit"
