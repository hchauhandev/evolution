@echo off
rem Stops the build tracker from starting by itself. It removes the shortcut that autostart-on.cmd added.
powershell -NoProfile -Command "$link = Join-Path ([Environment]::GetFolderPath('Startup')) 'Astro build tracker.lnk'; if (Test-Path $link) { Remove-Item $link; Write-Host ('Removed: ' + $link) } else { Write-Host 'The build tracker was not set to start by itself.' }"
timeout /t 4 /nobreak >nul 2>&1
