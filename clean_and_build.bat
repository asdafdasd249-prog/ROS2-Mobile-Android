@echo off
echo Cleaning Gradle transform cache (fixes jlink error)...
if exist "%USERPROFILE%\.gradle\caches\transforms-3" (
    rmdir /s /q "%USERPROFILE%\.gradle\caches\transforms-3"
    echo Deleted transforms-3.
)
echo.
echo Building...
call gradlew.bat clean assembleDebug --no-build-cache
pause
