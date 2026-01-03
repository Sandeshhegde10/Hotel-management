@echo off
echo ================================
echo Database Connection Diagnostics
echo ================================
echo.

set MYSQL_PATH=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe

echo 1. Checking MySQL Service Status...
echo.
sc query MySQL80 | find "RUNNING"
if %ERRORLEVEL% EQU 0 (
    echo [OK] MySQL service is running
) else (
    echo [ERROR] MySQL service is NOT running!
    echo Run: net start MySQL80
)
echo.

echo 2. Checking if MySQL is accessible...
echo.
if exist "%MYSQL_PATH%" (
    echo [OK] MySQL executable found at: %MYSQL_PATH%
) else (
    echo [ERROR] MySQL not found at expected location!
)
echo.

echo 3. Testing database connection...
echo Please enter your MySQL root password:
echo.
"%MYSQL_PATH%" -u root -p -e "SHOW DATABASES LIKE 'hotel_management';"
echo.

echo ================================
echo Diagnostic complete!
echo ================================
echo.
echo If 'hotel_management' database is NOT listed above:
echo  - Run SETUP-DATABASE.bat to create it
echo.
echo After database is created:
echo  - Update password in DatabaseConfig.java (line 15)
echo  - Run: mvn clean javafx:run
echo.
pause
