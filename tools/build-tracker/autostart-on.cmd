@echo off
rem Makes the build tracker start by itself, with no window, each time you sign in to Windows.
rem It adds one shortcut to your Startup folder, and removes the one from when the project was called Astro Tracker. Run autostart-off.cmd to remove it.
set "TRACKER_DIR=%~dp0"
powershell -NoProfile -Command "$startup = [Environment]::GetFolderPath('Startup'); $oldLink = Join-Path $startup 'Astro build tracker.lnk'; if (Test-Path $oldLink) { Remove-Item $oldLink }; $link = Join-Path $startup 'Evolution build tracker.lnk'; $shortcut = (New-Object -ComObject WScript.Shell).CreateShortcut($link); $shortcut.TargetPath = Join-Path $env:TRACKER_DIR 'start-tracker-hidden.cmd'; $shortcut.Arguments = ''; $shortcut.WorkingDirectory = $env:TRACKER_DIR; $shortcut.WindowStyle = 7; $shortcut.Description = 'Starts the Evolution build tracker'; $shortcut.Save(); Write-Host ('Added: ' + $link)"
if errorlevel 1 echo The shortcut could not be added.
if not errorlevel 1 echo The build tracker will now start each time you sign in.
timeout /t 4 /nobreak >nul 2>&1
