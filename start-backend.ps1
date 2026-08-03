# MedPlazaSuite — Backend Launcher
# Automatically frees port 8080 before starting

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   MedPlaza Suite — Backend Launcher    " -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# Kill anything on port 8080
$portProc = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue | Select-Object -First 1
if ($portProc) {
    Write-Host "Freeing port 8080 (PID $($portProc.OwningProcess))..." -ForegroundColor Yellow
    Stop-Process -Id $portProc.OwningProcess -Force -ErrorAction SilentlyContinue
    Start-Sleep 2
    Write-Host "Port 8080 freed." -ForegroundColor Green
} else {
    Write-Host "Port 8080 is free." -ForegroundColor Green
}

Write-Host ""
Write-Host "Starting backend..." -ForegroundColor Cyan
Write-Host ""

& "C:\Users\User\Documents\apache maven\apache-maven-3.9.11\bin\mvn.cmd" spring-boot:run
