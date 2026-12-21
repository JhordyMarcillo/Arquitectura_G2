@echo off
chcp 65001 >nul
cd /d "%~dp0"
java -version >nul 2>&1 || (echo Falta Java 17 o superior. & pause & exit /b 1)
if not exist "..\03. BDD\.env" (echo Falta el archivo "03. BDD\.env" con la conexion a la base. & pause & exit /b 1)
echo.
echo Dele a sus companeros esta IP:
powershell -NoProfile -Command "(Get-NetIPConfiguration | Where-Object IPv4DefaultGateway).IPv4Address.IPAddress | Where-Object { $_ -notlike '169.254*' }"
echo.
echo Si Windows pregunta por el firewall, elija Permitir. No cierre esta ventana.
start "TicketPremium WEB" /min java -jar web.jar
java -jar servidor.jar
pause
