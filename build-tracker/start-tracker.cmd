@echo off
rem Starts the build tracker and opens it in the browser. Close this window to stop it.
rem With the word "quiet" after the name it starts without opening the browser. The Startup shortcut uses that.
title Build tracker
cd /d "%~dp0"
if /i "%~1"=="quiet" (node server.js) else (node server.js --open)
if errorlevel 1 pause
