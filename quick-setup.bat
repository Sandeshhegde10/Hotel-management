@echo off
cd /d "%~dp0"
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -pSandesh613! < database\schema.sql
echo Database setup complete!
pause
