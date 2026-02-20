@echo off
chcp 65001 >nul
echo تعيين مسار كاش Gradle إلى C:\g (لتجنب أخطاء المسار الطويل)
echo.
setx GRADLE_USER_HOME "C:\g"
if %ERRORLEVEL% neq 0 (
    echo فشل التعيين. شغّل الملف كمسؤول (يمين - تشغيل كمسؤول).
    pause
    exit /b 1
)
if not exist "C:\g" mkdir "C:\g"
echo تم تعيين GRADLE_USER_HOME = C:\g
echo.
echo مهم: أغلق Android Studio بالكامل ثم أعد فتحه ثم Sync/Build.
echo.
pause
