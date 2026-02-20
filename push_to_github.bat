@echo off
chcp 65001 >nul
echo رفع مشروع FUSION للمراجعة (GitHub/GitLab)
echo.
cd /d "%~dp0"

if not exist .git (
    echo تهيئة Git...
    git init
    git add .
    git commit -m "FUSION: فيوشن GPS + مستشعرات + RL لتصحيح الانجراف"
    git branch -M main
    echo.
    echo تم إنشاء المستودع المحلي. الآن أضف الرابط البعيد:
    echo   git remote add origin https://github.com/اسمك/FUSION.git
    echo ثم ارفع:
    echo   git push -u origin main
    echo.
) else (
    git add .
    git status
    echo.
    echo للتسجيل: git commit -m "تحديث"
    echo للرفع:   git push origin main
)
pause
