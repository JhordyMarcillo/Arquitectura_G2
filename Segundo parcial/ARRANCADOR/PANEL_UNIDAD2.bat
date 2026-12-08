@echo off
REM Panel web de la Unidad 2: bases en AWS, servidores, clientes y acceso de companeros.
where python >nul 2>nul || (echo Se necesita Python 3 en el PATH. & pause & exit /b 1)
python "%~dp0panel.py"
if errorlevel 1 pause
