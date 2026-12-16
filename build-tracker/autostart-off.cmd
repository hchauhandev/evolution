@echo off
rem Stops the build tracker from starting by itself. It removes the shortcut that autostart-on.cmd added,
rem and the one from when the project was called Astro Tracker.
powershell -NoProfile -Command "$startup = [Environment]::GetFolderPath('Startup'); $links = @('Evolution build tracker.lnk', 'Astro build tracker.lnk') | ForEach-Object { Join-Path $startup $_ } | Where-Object { Test-Path $_ }; if ($links) { $links | ForEach-Object { Remove-Item $_; Write-Host ('Removed: ' + $_) } } else { Write-Host 'The build tracker was not set to start by itself.' }"
timeout /t 4 /nobreak >nul 2>&1
