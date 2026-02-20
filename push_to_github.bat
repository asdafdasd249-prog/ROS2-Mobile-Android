@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo ========================================
echo   Push FUSION project to GitHub/GitLab
echo ========================================
echo.

if not exist .git (
    echo Initializing Git repository...
    git init
    git add .gitignore build.gradle.kts settings.gradle.kts gradle.properties
    git add gradlew gradlew.bat gradle/
    git add app/ rl_training/ README.md REVIEW.md
    git add *.bat *.ps1 *.txt *.md
    git commit -m "FUSION: GPS + Sensors + RL drift correction"
    git branch -M main
    echo.
    echo Local repository created. Now add remote:
    echo   git remote add origin https://github.com/YOUR_USERNAME/FUSION.git
    echo Then push:
    echo   git push -u origin main
    echo.
) else (
    echo Repository already initialized.
    git status
    echo.
    echo To commit: git commit -am "update"
    echo To push:   git push origin main
)
pause
