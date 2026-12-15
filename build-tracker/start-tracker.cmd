@echo off
rem Starts the build tracker and opens it in the browser. Close this window to stop it.
cd /d "%~dp0"
node server.js --open
if errorlevel 1 pause
