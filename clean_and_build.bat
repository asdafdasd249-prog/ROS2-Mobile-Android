@echo off
cd /d "%~dp0"

echo Cleaning Gradle transform cache...
if exist "%USERPROFILE%\.gradle\caches\transforms-3" (
    rmdir /s /q "%USERPROFILE%\.gradle\caches\transforms-3"
    echo Deleted transforms-3.
) else (
    echo transforms-3 not found (already clean).
)

if defined JAVA_HOME (
    echo Using JAVA_HOME: %JAVA_HOME%
) else if exist "C:\Program Files\Android\Android Studio\jbr" (
    set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
    echo Auto-detected JAVA_HOME: %JAVA_HOME%
)

echo.
echo Building...
call gradlew.bat clean assembleDebug
if %ERRORLEVEL% equ 0 (
    echo.
    echo BUILD SUCCESSFUL
) else (
    echo.
    echo BUILD FAILED
)
pause
