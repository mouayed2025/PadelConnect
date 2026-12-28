@echo off
cd /d "%~dp0frontend"
call npm ci
if errorlevel 1 goto end
call npm start
:end
pause
