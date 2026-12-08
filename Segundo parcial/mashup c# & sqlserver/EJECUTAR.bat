@echo off
REM Mashup EurekaBank .NET: http para la PC y https para usar la camara en el celular
cd /d "%~dp0"
findstr /c:"127.0.0.1,14335" bdd.env >nul && docker start eurekabank-mvc-sql >nul && timeout /t 10 >nul
start "" http://localhost:5300
dotnet run --no-launch-profile --urls "http://0.0.0.0:5300;https://0.0.0.0:5301"
pause
