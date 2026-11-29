package com.example.enrollment_service.controller;

import com.example.enrollment_service.entity.Enrollment;
import com.example.enrollment_service.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller cho API đăng ký khóa học.
 *
 * BÀI 6 - Service Integration:
 * Controller này đóng vai trò PROVIDER cho Course Service.
 * Endpoint /check được Course Service gọi (S2S) để kiểm tra enrollment.
 *
 * API Contract:
 * ┌──────────────────────────────────────────────────────────────┐
 * │ GET  /api/v1/enrollments/check?studentUsername=X&courseId=Y  │
 * │ Response: { "enrolled": true/false, "studentUsername": "X", │
 * │            "courseId": Y }                                   │
 * └──────────────────────────────────────────────────────────────┘
 */
@RestController
@RequestMapping("/api/v1/enrollments")
@CrossOrigin(origins = "*")
public class EnrollmentController {

    @org.springframework.beans.factory.annotation.Value("${server.port:8082}")
    private String serverPort;

    private final EnrollmentService enrollmentService;
    private final com.example.enrollment_service.client.CourseServiceClient courseServiceClient;

    public EnrollmentController(EnrollmentService enrollmentService,
                                com.example.enrollment_service.client.CourseServiceClient courseServiceClient) {
        this.enrollmentService = enrollmentService;
        this.courseServiceClient = courseServiceClient;
    }

    // Health check endpoint
    @GetMapping("/hello")
    public ResponseEntity<Map<String, Object>> hello() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Enrollment Service");
        return ResponseEntity.ok(response);
    }

    /**
     * BÀI 7 - Endpoint kiểm tra thông tin Instance & Cân bằng tải.
     */
    @GetMapping("/instance-info")
    public ResponseEntity<Map<String, Object>> getInstanceInfo() {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "enrollment-service");
        response.put("port", serverPort);
        response.put("status", "UP");
        response.put("instanceId", "enrollment-service:" + serverPort);
        response.put("message", "Đã nhận request tại instance cổng " + serverPort);
        return ResponseEntity.ok(response);
    }

    /**
     * BÀI 7 - Endpoint kiểm thử Cân Bằng Tải Client-Side sang Course Service.
     *
     * Gọi liên tục 20 lần endpoint này:
     * - Enrollment Service (Consumer) sẽ gọi Course Service qua Service ID "COURSE-SERVICE".
     * - Spring Cloud LoadBalancer sẽ tự động phân phối luân phiên (Round Robin)
     *   đến Course Service Instance 1 (:8081) và Instance 2 (:8083).
     * - Response trả về `servedByPort` tương ứng để đối chiếu.
     */
    @GetMapping("/test-lb-course/{courseId}")
    public ResponseEntity<Map<String, Object>> testLoadBalancingToCourse(@PathVariable Long courseId) {
        Map<String, Object> info = courseServiceClient.getCourseWithInstanceInfo(courseId);
        return ResponseEntity.ok(info);
    }

    // ===== BÀI 6: Service Integration - Check Enrollment Endpoint =====

    /**
     * Kiểm tra sinh viên đã ghi danh khóa học chưa (Service-to-Service API).
     *
     * Đây là PROVIDER endpoint: được Course Service gọi khi STUDENT
     * yêu cầu xem bài học đầy đủ của khóa học.
     *
     * Flow:
     *   Client → Course Service (GET /lessons/course/{id})
     *          → EnrollmentServiceClient.isStudentEnrolled()
     *          → GET /api/v1/enrollments/check?studentUsername=X&courseId=Y
     *          → EnrollmentController.checkEnrollment()    ← BẠN ĐANG Ở ĐÂY
     *          → EnrollmentService.checkEnrollment()
     *          → EnrollmentRepository.existsBy...()
     *
     * @param studentUsername username sinh viên (bắt buộc)
     * @param courseId        ID khóa học (bắt buộc)
     * @return JSON: { "enrolled": true/false, "studentUsername": "...", "courseId": ... }
     */
    @GetMapping("/check")
    public ResponseEntity<Map<String, Object>> checkEnrollment(
            @RequestParam String studentUsername,
            @RequestParam Long courseId) {

        // Validate input
        if (studentUsername == null || studentUsername.isBlank()) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", 400);
            error.put("error", "Bad Request");
            error.put("message", "studentUsername không được để trống");
            return ResponseEntity.badRequest().body(error);
        }
        if (courseId == null || courseId <= 0) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", 400);
            error.put("error", "Bad Request");
            error.put("message", "courseId phải là số dương");
            return ResponseEntity.badRequest().body(error);
        }

        boolean enrolled = enrollmentService.checkEnrollment(studentUsername, courseId);

        Map<String, Object> response = new HashMap<>();
        response.put("enrolled", enrolled);
        response.put("studentUsername", studentUsername);
        response.put("courseId", courseId);

        return ResponseEntity.ok(response);
    }

    // Đăng ký khóa học mới
    @PostMapping
    public ResponseEntity<Enrollment> createEnrollment(@Valid @RequestBody Enrollment enrollment) {
        Enrollment created = enrollmentService.createEnrollment(enrollment);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Lấy danh sách đăng ký (hỗ trợ phân trang)
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllEnrollments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {

        Page<Enrollment> enrollmentPage = enrollmentService.getAllEnrollments(page, size, sort);

        Map<String, Object> response = new HashMap<>();
        response.put("content", enrollmentPage.getContent());
        response.put("page", enrollmentPage.getNumber());
        response.put("size", enrollmentPage.getSize());
        response.put("totalElements", enrollmentPage.getTotalElements());
        response.put("totalPages", enrollmentPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    // Xem chi tiết một đơn đăng ký
    @GetMapping("/{id}")
    public ResponseEntity<Enrollment> getEnrollmentById(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentById(id));
    }

    // Xem danh sách đăng ký theo môn học
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByCourseId(courseId));
    }

    // Hủy đăng ký khóa học
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Enrollment> cancelEnrollment(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.cancelEnrollment(id));
    }

    // Xóa đơn đăng ký
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteEnrollment(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Đã xóa enrollment với ID: " + id);
        return ResponseEntity.ok(response);
    }
}
