# MedPlazaSuite — FX Frontend Launcher

Write-Host ""
Write-Host "========================================" -ForegroundColor Magenta
Write-Host "   MedPlaza Suite — FX App Launcher     " -ForegroundColor Magenta
Write-Host "========================================" -ForegroundColor Magenta
Write-Host ""
Write-Host "Credentials:" -ForegroundColor White
Write-Host "  Admin:        admin@medplaza.com  /  Admin@123" -ForegroundColor Gray
Write-Host "  Doctor:       doctor@medplaza.com  /  Doctor@123" -ForegroundColor Gray
Write-Host "  Receptionist: receptionist@medplaza.com  /  Recept@123" -ForegroundColor Gray
Write-Host ""
Write-Host "Starting FX app..." -ForegroundColor Magenta
Write-Host ""

& "C:\Users\User\Documents\apache maven\apache-maven-3.9.11\bin\mvn.cmd" javafx:run
