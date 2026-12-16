@echo off
rem Levanta los tres servidores SOAP y el cliente web. Requiere "03. BDD\.env" y la base en AWS encendida.
cd /d "%~dp0"
dotnet build "04. SERVIDOR\TicketPremium" -v q --nologo || exit /b 1
start "Federacion 5401" /d "04. SERVIDOR" cmd /k dotnet run --no-launch-profile --project Federacion
start "Banco 5402" /d "04. SERVIDOR" cmd /k dotnet run --no-launch-profile --project Banco
timeout /t 8 >nul
start "TicketPremium 5400" /d "04. SERVIDOR" cmd /k dotnet run --no-launch-profile --project TicketPremium
start "Web 5410" /d "04. CLIWEB" cmd /k dotnet run --no-launch-profile --project Web
timeout /t 12 >nul
start http://localhost:5410
