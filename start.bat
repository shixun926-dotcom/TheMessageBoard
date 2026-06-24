@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo.
echo ========================================
echo   Message Board System
echo   Starting embedded Tomcat...
echo ========================================
echo.
echo   URL: http://localhost:8080/
echo   Press Ctrl+C to stop
echo.

java -Dfile.encoding=UTF-8 -jar target\liuyan.jar
pause
