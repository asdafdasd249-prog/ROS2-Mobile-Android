@echo off
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
set "GRADLE_USER_HOME=C:\g"
if not exist "C:\g" mkdir "C:\g"
echo Building FUSION (cache: C:\g)...
call gradlew.bat clean assembleDebug --no-build-cache --refresh-dependencies
if %ERRORLEVEL% equ 0 (
    echo.
    echo BUILD SUCCESSFUL - APK: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo.
    echo BUILD FAILED
)
pause
