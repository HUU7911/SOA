@echo off
chcp 65001 >nul
title KHOI DONG HE THONG MICROSERVICES
color 0A

echo ==============================================================================
echo       HE THONG MICROSERVICES QUAN LY KHOA HOC (PTPM HUONG DICH VU)
echo ==============================================================================
echo.
echo Dang khoi dong cac dich vu theo dung thu tu kien truc...
echo.

echo [1/3] Dang khoi dong EUREKA SERVER (Port 8761)...
start "01. EUREKA SERVER [Port 8761]" cmd /k "title EUREKA SERVER [8761] && cd /d "%~dp0eureka-server" && .\mvnw.cmd spring-boot:run"

echo Dang doi 12 giay cho Eureka Server san sang...
timeout /t 12 /nobreak >nul

echo [2/3] Dang khoi dong COURSE SERVICE (Port 8081)...
start "02. COURSE SERVICE [Port 8081]" cmd /k "title COURSE SERVICE [8081] && cd /d "%~dp0" && .\mvnw.cmd spring-boot:run"

echo Dang doi 8 giay cho Course Service san sang...
timeout /t 8 /nobreak >nul

echo [3/3] Dang khoi dong ENROLLMENT SERVICE (Port 8082)...
start "03. ENROLLMENT SERVICE [Port 8082]" cmd /k "title ENROLLMENT SERVICE [8082] && cd /d "%~dp0enrollment-service" && .\mvnw.cmd spring-boot:run"

echo.
echo ==============================================================================
echo [HOAN TAT] Ca 3 dich vu da duoc khoi dong trong cac cua so rieng biet!
echo.
echo Cac duong dan truy cap kiem tra:
echo   - Eureka Dashboard:     http://localhost:8761
echo   - Course Swagger UI:    http://localhost:8081/swagger-ui.html
echo   - Enrollment Swagger:   http://localhost:8082/swagger-ui.html
echo   - Actuator Health 8081: http://localhost:8081/actuator/health
echo   - Actuator Health 8082: http://localhost:8082/actuator/health
echo ==============================================================================
pause
