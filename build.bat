@echo off
cd /d "%~dp0"

if defined JAVA_HOME (
    echo Using JAVA_HOME: %JAVA_HOME%
) else if exist "C:\Program Files\Android\Android Studio\jbr" (
    set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
    echo Auto-detected JAVA_HOME: %JAVA_HOME%
) else (
    echo ERROR: JAVA_HOME is not set and Android Studio JBR was not found.
    echo Please set JAVA_HOME to a valid JDK 17 installation.
    pause
    exit /b 1
)

echo Building FUSION...
call gradlew.bat assembleDebug
if %ERRORLEVEL% equ 0 (
    echo.
    echo BUILD SUCCESSFUL - APK: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo.
    echo BUILD FAILED - check the output above for errors.
)
pause
