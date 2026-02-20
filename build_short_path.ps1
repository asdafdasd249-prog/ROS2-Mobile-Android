# بناء المشروع مع كاش Gradle في مسار قصير (يتجنب خطأ "path specified" على Windows)
Set-Location $PSScriptRoot

$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:GRADLE_USER_HOME = "C:\g"
if (-not (Test-Path "C:\g")) { New-Item -ItemType Directory -Path "C:\g" | Out-Null }

Write-Host "Gradle cache: C:\g" -ForegroundColor Cyan
Write-Host "Removing old transforms..." -ForegroundColor Yellow
Remove-Item -Recurse -Force "C:\g\caches\transforms-3" -ErrorAction SilentlyContinue

Write-Host "Building..." -ForegroundColor Green
& .\gradlew.bat clean assembleDebug --no-build-cache --refresh-dependencies

Write-Host "`nDone." -ForegroundColor Green
Read-Host "Press Enter to exit"
