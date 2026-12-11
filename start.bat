@echo off
cd /d "%~dp0"

start "" /b powershell -NoProfile -Command "do { Start-Sleep -Seconds 2; try { $r = Invoke-WebRequest -Uri 'http://localhost:8080/' -UseBasicParsing -ErrorAction Stop } catch { $r = $null } } until ($r.StatusCode -eq 200); Start-Process 'http://localhost:8080/'"

call mvnw.cmd spring-boot:run
pause