@echo off
rem Starts the build tracker in this window and opens it in the browser. Close this window to stop it.
rem If the tracker is already running with no window, this just opens the page.
title Build tracker
cd /d "%~dp0"
node server.js --open
if errorlevel 1 pause
