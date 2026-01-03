@echo off
echo ================================
echo Hotel Management System
echo Database Setup Script  
echo ================================
echo.

REM Set MySQL path
set MYSQL_PATH=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe

echo Step 1: Testing MySQL Connection...
echo.
echo Please enter your MySQL root password when prompted.
echo.

"%MYSQL_PATH%" -u root -p -e "SELECT 'MySQL connection successful!' AS Status;"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Could not connect to MySQL!
    echo Please check:
    echo 1. MySQL is running
    echo 2. Your password is correct
    echo.
    pause
    exit /b 1
)

echo.
echo ================================
echo Step 2: Creating Database...
echo ================================
echo.

"%MYSQL_PATH%" -u root -p < database\schema.sql

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Failed to create database!
    echo.
    pause
    exit /b 1
)

echo.
echo ================================
echo SUCCESS!
echo ================================
echo.
echo Database 'hotel_management' has been created successfully!
echo.
echo IMPORTANT: Next Steps
echo ================================
echo 1. Open: src\main\java\com\hotel\util\DatabaseConfig.java
echo 2. Update line 15: DB_PASSWORD = "your_mysql_password"
echo 3. Save the file
echo 4. Run: mvn clean javafx:run
echo.
echo Default Login Credentials:
echo Username: admin
echo Password: admin123
echo.
pause
