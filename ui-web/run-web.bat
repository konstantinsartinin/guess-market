@echo off
cd /d "%~dp0"
call npm install
if errorlevel 1 (
  echo npm install failed. Is Node.js installed and is there an internet connection?
  pause
  exit /b 1
)
call npm run dev
pause
