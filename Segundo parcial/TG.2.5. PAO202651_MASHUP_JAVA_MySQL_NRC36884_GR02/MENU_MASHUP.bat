@echo off
chcp 65001 >nul
title Taller Mashup EurekaBank - Java + MySQL en la nube
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0presentacion\menu.ps1" %*
