# ==============================================================================
# Script Kiểm Thử Tự Động Toàn Diện - Bài Thực Hành Số 8
# Hệ Thống Microservices Quản Lý & Cung Cấp Khóa Học
# ==============================================================================

Write-Host "==================================================================" -ForegroundColor Cyan
Write-Host "   BẮT ĐẦU BỘ KIỂM THỬ TOÀN DIỆN CHO BÀI THỰC HÀNH SỐ 8" -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan

$baseUrlCourse1 = "http://localhost:8081"
$baseUrlCourse2 = "http://localhost:8083"
$baseUrlEnrollment = "http://localhost:8082"
$baseUrlEureka = "http://localhost:8761"

# ------------------------------------------------------------------------------
# 1. KIỂM TRA SỨC KHỎE (SPRING BOOT ACTUATOR)
# ------------------------------------------------------------------------------
Write-Host "`n[NHÓM 1] KIỂM TRA SỨC KHỎE HỆ THỐNG (ACTUATOR HEALTH CHECKS)" -ForegroundColor Yellow

function Test-HealthEndpoint($name, $url) {
    try {
        $res = Invoke-RestMethod -Uri $url -Method Get -TimeoutSec 5 -ErrorAction Stop
        if ($res.status -eq "UP") {
            Write-Host "  [OK] $name : UP (200)" -ForegroundColor Green
        } else {
            Write-Host "  [WARN] $name : Status = $($res.status)" -ForegroundColor DarkYellow
        }
    } catch {
        Write-Host "  [FAIL] $name : Không kết nối được ($url)" -ForegroundColor Red
    }
}

Test-HealthEndpoint "Eureka Server (:8761)" "$baseUrlEureka/actuator/health"
Test-HealthEndpoint "Course Service Instance 1 (:8081)" "$baseUrlCourse1/actuator/health"
Test-HealthEndpoint "Course Service Instance 2 (:8083)" "$baseUrlCourse2/actuator/health"
Test-HealthEndpoint "Enrollment Service (:8082)" "$baseUrlEnrollment/actuator/health"

# ------------------------------------------------------------------------------
# 2. KIỂM TRA SERVICE REGISTRY TRÊN EUREKA
# ------------------------------------------------------------------------------
Write-Host "`n[NHÓM 2] KIỂM TRA ĐĂNG KÝ DỊCH VỤ TRÊN EUREKA" -ForegroundColor Yellow
try {
    $apps = Invoke-RestMethod -Uri "$baseUrlEureka/eureka/apps" -Headers @{ "Accept" = "application/json" } -Method Get -TimeoutSec 5
    $appNames = $apps.applications.application | ForEach-Object { $_.name }
    Write-Host "  Các dịch vụ đã đăng ký trên Eureka: $($appNames -join ', ')" -ForegroundColor Green
} catch {
    Write-Host "  [FAIL] Không thể lấy danh bạ ứng dụng từ Eureka" -ForegroundColor Red
}

# ------------------------------------------------------------------------------
# 3. KIỂM TRA XÁC THỰC BẢO MẬT JWT & TRUYỀN TIẾP TOKEN
# ------------------------------------------------------------------------------
Write-Host "`n[NHÓM 3] KIỂM TRA BẢO MẬT JWT & BẢO VỆ NỘI DUNG BÀI HỌC" -ForegroundColor Yellow

$token = $null
try {
    $loginBody = @{ username = "student1"; password = "password123" } | ConvertTo-Json
    $loginRes = Invoke-RestMethod -Uri "$baseUrlCourse1/api/v1/auth/login" -Method Post -Body $loginBody -ContentType "application/json" -TimeoutSec 5
    $token = $loginRes.token
    Write-Host "  [OK] Đăng nhập student1 thành công! Token trích xuất hợp lệ." -ForegroundColor Green
} catch {
    Write-Host "  [FAIL] Đăng nhập student1 thất bại: $($_.Exception.Message)" -ForegroundColor Red
}

# 3.1 Preview bài học (Miễn phí)
try {
    $preview = Invoke-RestMethod -Uri "$baseUrlCourse1/api/v1/lessons/preview/1" -Method Get -TimeoutSec 5
    Write-Host "  [OK] Xem bài học Preview (Khóa 1): Lấy được $($preview.Count) bài học miễn phí." -ForegroundColor Green
} catch {
    Write-Host "  [FAIL] Xem bài học Preview thất bại." -ForegroundColor Red
}

# 3.2 Xem bài học chuyên sâu đã ghi danh (Khóa 1)
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $lessons = Invoke-RestMethod -Uri "$baseUrlCourse1/api/v1/lessons/course/1" -Headers $headers -Method Get -TimeoutSec 5
        Write-Host "  [OK] Học viên đã ghi danh xem toàn bộ bài học (Khóa 1): Thành công (200 OK, $($lessons.Count) bài học)!" -ForegroundColor Green
    } catch {
        Write-Host "  [FAIL] Học viên xem bài học thất bại: $($_.Exception.Message)" -ForegroundColor Red
    }

    # 3.3 Xem bài học chưa ghi danh (Khóa 3) -> 403 Forbidden
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $null = Invoke-RestMethod -Uri "$baseUrlCourse1/api/v1/lessons/course/3" -Headers $headers -Method Get -TimeoutSec 5
        Write-Host "  [FAIL] Chưa ghi danh nhưng vẫn xem được bài học!" -ForegroundColor Red
    } catch {
        if ($_.Exception.Response.StatusCode.value__ -eq 403) {
            Write-Host "  [OK] Chưa ghi danh khóa học 3: Chặn thành công với mã lỗi 403 Forbidden!" -ForegroundColor Green
        } else {
            Write-Host "  [WARN] Trả về mã lỗi khác 403: $($_.Exception.Message)" -ForegroundColor DarkYellow
        }
    }
}

# ------------------------------------------------------------------------------
# 4. KIỂM TRA CÂN BẰNG TẢI CLIENT-SIDE QUA 20 REQUESTS
# ------------------------------------------------------------------------------
Write-Host "`n[NHÓM 4] KIỂM TRA CÂN BẰNG TẢI CLIENT-SIDE QUA SERVICE ID (20 REQUESTS)" -ForegroundColor Yellow
$portStats = @{}

for ($i = 1; $i -le 20; $i++) {
    try {
        $lbRes = Invoke-RestMethod -Uri "$baseUrlEnrollment/api/v1/enrollments/test-lb-course/1" -Method Get -TimeoutSec 5
        $p = $lbRes.servedByPort
        if (-not $portStats.ContainsKey($p)) { $portStats[$p] = 0 }
        $portStats[$p]++
    } catch {
        # ignore or count error
    }
}

Write-Host "  Kết quả phân phối 20 requests liên tiếp:" -ForegroundColor Cyan
foreach ($key in $portStats.Keys) {
    Write-Host "    - Cổng $key phục vụ: $($portStats[$key]) lần" -ForegroundColor Green
}

# ------------------------------------------------------------------------------
# 5. KIỂM TRA TÍNH BỀN VỮNG CSDL QUA DOCKER VOLUMES
# ------------------------------------------------------------------------------
Write-Host "`n[NHÓM 5] KIỂM TRA TẠO DỮ LIỆU GHI DANH MỚI" -ForegroundColor Yellow
try {
    $randomStudent = "student_test_" + (Get-Random -Minimum 100 -Maximum 999)
    $enrollBody = @{
        courseId = 2
        studentUsername = $randomStudent
        studentName = "Học Viên Thử Nghiệm"
        studentEmail = "$randomStudent@example.com"
    } | ConvertTo-Json

    $newEnroll = Invoke-RestMethod -Uri "$baseUrlEnrollment/api/v1/enrollments" -Method Post -Body $enrollBody -ContentType "application/json" -TimeoutSec 5
    Write-Host "  [OK] Tạo bản ghi Enrollment mới thành công! ID: $($newEnroll.id) cho user $randomStudent" -ForegroundColor Green
    Write-Host "  -> Thao tác kiểm chứng Volume: Dừng container (docker compose stop mysql-enrollment-db), start lại và gọi GET /api/v1/enrollments/$($newEnroll.id)" -ForegroundColor Cyan
} catch {
    Write-Host "  [WARN] Thao tác tạo enrollment gặp lỗi: $($_.Exception.Message)" -ForegroundColor DarkYellow
}

Write-Host "`n==================================================================" -ForegroundColor Cyan
Write-Host "   HOÀN THÀNH BỘ KIỂM THỬ TỰ ĐỘNG BÀI THỰC HÀNH SỐ 8" -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan
