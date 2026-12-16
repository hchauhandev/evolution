@echo off
rem Starts the build tracker with no window, and does not open the browser. The Startup shortcut uses this.
rem Anything the tracker prints goes to tracker.log in this folder. Run stop-tracker.cmd to stop it.
set "TRACKER_DIR=%~dp0"
powershell -NoProfile -Command "Start-Process cmd.exe -ArgumentList '/c node server.js > tracker.log 2>&1' -WorkingDirectory $env:TRACKER_DIR -WindowStyle Hidden"
