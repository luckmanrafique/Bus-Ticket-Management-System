@echo off
cd /d "%~dp0"
set "DRIVER=mysql-connector-j-8.3.0.jar"
if not exist "lib\%DRIVER%" if exist "%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\8.3.0\%DRIVER%" copy "%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\8.3.0\%DRIVER%" lib >nul
java -jar BusTicketSystem.jar
if errorlevel 1 pause
