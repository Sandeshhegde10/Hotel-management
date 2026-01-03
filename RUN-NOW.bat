@echo off
cd /d "%~dp0"

echo Attempting to run Hotel Management System...
echo.

REM Set Maven path
set MAVEN_HOME=C:\Program Files\apache-maven-3.9.12-bin\apache-maven-3.9.12
set PATH=%MAVEN_HOME%\bin;%PATH%

echo [1/2] Compiling...
call mvn clean compile

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Compilation failed! Check errors above.
    pause
    exit /b 1
)

echo.
echo [2/2] Running application...
echo.
echo *** A new window should open ***
echo *** Login with: admin / admin123 ***
echo.

start "Hotel Management System" mvn javafx:run

echo.
echo Application is starting...
echo Check for a new window to appear!
pause
