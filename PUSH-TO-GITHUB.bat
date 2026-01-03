@echo off
REM GitHub Push Script - Hotel Management System

echo =====================================================
echo GitHub Repository Setup and Push
echo =====================================================
echo.

cd /d "%~dp0"

REM Check if git is initialized
if not exist ".git" (
    echo [1/6] Initializing Git repository...
    git init
    echo.
) else (
    echo [INFO] Git repository already initialized
    echo.
)

echo [2/6] Adding all files to Git...
git add .
echo.

echo [3/6] Creating commit...
git commit -m "Initial commit: Hotel Management System v1.0.0"
echo.

echo [4/6] Setting up main branch...
git branch -M main
echo.

echo =====================================================
echo IMPORTANT: Create GitHub Repository First!
echo =====================================================
echo.
echo Please follow these steps:
echo.
echo 1. Go to: https://github.com/new
echo 2. Repository name: hotel-management-system
echo 3. Description: JavaFX Hotel Management System with MySQL
echo 4. Choose: Public or Private
echo 5. Do NOT initialize with README (we already have files)
echo 6. Click "Create repository"
echo.
echo 7. Copy the repository URL that looks like:
echo    https://github.com/YOUR-USERNAME/hotel-management-system.git
echo.
echo =====================================================
echo.

set /p REPO_URL="Paste your GitHub repository URL here: "

if "%REPO_URL%"=="" (
    echo.
    echo ERROR: No URL provided!
    echo Please run this script again with your repository URL.
    pause
    exit /b 1
)

echo.
echo [5/6] Adding remote origin...
git remote add origin %REPO_URL%
echo.

echo [6/6] Pushing to GitHub...
git push -u origin main
echo.

if %ERRORLEVEL% EQU 0 (
    echo =====================================================
    echo SUCCESS! Your project is now on GitHub!
    echo =====================================================
    echo.
    echo Repository URL: %REPO_URL%
    echo.
    echo What's been uploaded:
    echo   - All source code (18 Java files)
    echo   - Database schema
    echo   - Documentation (6+ MD files)
    echo   - Run scripts
    echo   - Maven configuration
    echo.
    echo View your repository at:
    echo %REPO_URL%
    echo.
) else (
    echo.
    echo =====================================================
    echo ERROR: Push failed!
    echo =====================================================
    echo.
    echo Common issues:
    echo 1. Repository URL is incorrect
    echo 2. You don't have permission
    echo 3. You need to authenticate
    echo.
    echo To fix:
    echo 1. Check the repository URL
    echo 2. Make sure you're logged into GitHub
    echo 3. Try running: git push -u origin main
    echo.
)

pause
