# ==============================================================================
# PowerShell script khởi động toàn bộ cụm Microservices trong cửa sổ riêng biệt
# ==============================================================================

Write-Host "==================================================================" -ForegroundColor Cyan
Write-Host "  KHỞI ĐỘNG HỆ THỐNG MICROSERVICES (EUREKA, COURSE, ENROLLMENT)" -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

# 1. Khởi động Eureka Server
Write-Host "`n[1/3] Đang khởi động Eureka Server (:8761)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$Host.UI.RawUI.WindowTitle = 'EUREKA SERVER (Port 8761)'; Set-Location '$scriptDir\eureka-server'; .\mvnw.cmd spring-boot:run"

Write-Host "Đợi 12 giây cho Eureka Server sẵn sàng..." -ForegroundColor DarkGray
Start-Sleep -Seconds 12

# 2. Khởi động Course Service
Write-Host "[2/3] Đang khởi động Course Service (:8081)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$Host.UI.RawUI.WindowTitle = 'COURSE SERVICE (Port 8081)'; Set-Location '$scriptDir'; .\mvnw.cmd spring-boot:run"

Write-Host "Đợi 8 giây cho Course Service sẵn sàng..." -ForegroundColor DarkGray
Start-Sleep -Seconds 8

# 3. Khởi động Enrollment Service
Write-Host "[3/3] Đang khởi động Enrollment Service (:8082)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$Host.UI.RawUI.WindowTitle = 'ENROLLMENT SERVICE (Port 8082)'; Set-Location '$scriptDir\enrollment-service'; .\mvnw.cmd spring-boot:run"

Write-Host "`n[THÀNH CÔNG] Toàn bộ 3 dịch vụ đã được mở trong 3 cửa sổ terminal riêng biệt!" -ForegroundColor Green
Write-Host "Các liên kết kiểm tra:" -ForegroundColor Cyan
Write-Host "  - Eureka Dashboard:   http://localhost:8761"
Write-Host "  - Course Service:     http://localhost:8081/swagger-ui.html"
Write-Host "  - Enrollment Service: http://localhost:8082/swagger-ui.html"
