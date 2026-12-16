@echo off
rem Stops the build tracker. It is the way to stop it when it runs with no window.
rem It ends only a Node program that is listening on the tracker's port, so nothing else is touched.
powershell -NoProfile -Command "$port = if ($env:TRACKER_PORT) { [int]$env:TRACKER_PORT } else { 4310 }; $owners = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique; $stopped = $false; foreach ($id in $owners) { $process = Get-Process -Id $id -ErrorAction SilentlyContinue; if ($process -and $process.ProcessName -eq 'node') { Stop-Process -Id $id; $stopped = $true } }; if ($stopped) { Write-Host 'The build tracker is stopped.' } else { Write-Host 'The build tracker was not running.' }"
timeout /t 3 /nobreak >nul 2>&1
