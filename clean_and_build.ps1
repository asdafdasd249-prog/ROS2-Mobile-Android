# PowerShell: مسح كاش Gradle ثم البناء
Set-Location $PSScriptRoot

# استخدم JDK المرفق مع Android Studio إن لم يكن JAVA_HOME مضبوطاً
$jbr = "C:\Program Files\Android\Android Studio\jbr"
if (-not $env:JAVA_HOME -and (Test-Path $jbr)) {
    $env:JAVA_HOME = $jbr
    Write-Host "Set JAVA_HOME to Android Studio JBR." -ForegroundColor Cyan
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
& .\gradlew.bat clean assembleDebug --no-build-cache

Write-Host "`nDone. Press Enter to exit."
Read-Host
