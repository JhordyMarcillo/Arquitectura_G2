@echo off
chcp 65001 >nul
cd /d "%~dp0"
java -version >nul 2>&1 || (echo Falta Java 17 o superior. & pause & exit /b 1)
set "IP=localhost"
if exist servidor.txt set /p IP=<servidor.txt
set "NUEVA="
set /p "NUEVA=IP de la PC del servidor [Enter = %IP%]: "
if not "%NUEVA%"=="" set "IP=%NUEVA%"
>servidor.txt echo %IP%
set "SERVIDOR=%IP%"
start "TicketPremium WEB" /min java -jar web.jar
timeout /t 3 >nul
start http://localhost:5610
