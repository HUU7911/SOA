package com.example.course_service.controller;

import com.example.course_service.entity.Course;
import com.example.course_service.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller cho các API quản lý khóa học.
 *
 * BUỔI 5 - Phân quyền:
 * - GET (danh sách, chi tiết): Public (Hệ thống B - Guest access)
 * - POST, PUT, DELETE: Yêu cầu JWT + kiểm tra quyền sở hữu
 *
 * Kịch bản kiểm thử:
 * - Student gọi POST/PUT/DELETE → 403 Forbidden
 * - InstructorA sửa khóa học InstructorB → 403 Forbidden
 * - ADMIN sửa bất kỳ khóa học → 200 OK
 */
@RestController
@RequestMapping("/api/v1/courses")
@CrossOrigin(origins = "*")
public class CourseController {

    @org.springframework.beans.factory.annotation.Value("${server.port:8081}")
    private String serverPort;

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // Health check endpoint
    @GetMapping("/hello")
    public ResponseEntity<Map<String, Object>> hello() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Course Service");
        return ResponseEntity.ok(response);
    }

    /**
     * BÀI 7 - Endpoint kiểm tra thông tin Instance & Cân bằng tải.
     * Cho phép kiểm chứng instance nào đang nhận request khi chạy nhiều instance.
     */
    @GetMapping("/instance-info")
    public ResponseEntity<Map<String, Object>> getInstanceInfo() {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "course-service");
        response.put("port", serverPort);
        response.put("status", "UP");
        response.put("instanceId", "course-service:" + serverPort);
        response.put("message", "Đã nhận request tại instance cổng " + serverPort);
        return ResponseEntity.ok(response);
    }

    // Lấy danh sách khóa học (PUBLIC - Hệ thống B: Guest xem danh mục)
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCourses(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String instructor,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Course> coursePage = courseService.getAllCourses(name, instructor, page, size, sort);

        Map<String, Object> response = new HashMap<>();
        response.put("content", coursePage.getContent());
        response.put("page", coursePage.getNumber());
        response.put("size", coursePage.getSize());
        response.put("totalElements", coursePage.getTotalElements());
        response.put("totalPages", coursePage.getTotalPages());
        response.put("isFirst", coursePage.isFirst());
        response.put("isLast", coursePage.isLast());

        return ResponseEntity.ok(response);
    }

    // Xem chi tiết khóa học theo ID (PUBLIC)
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    /**
     * Thêm mới khóa học (YÊU CẦU JWT - INSTRUCTOR hoặc ADMIN).
     *
     * BUỔI 5: Authentication gán instructorUsername tự động từ JWT.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN', 'ACADEMIC_ADMIN')")
    public ResponseEntity<Course> createCourse(@Valid @RequestBody Course course,
                                                Authentication authentication) {
        // Gán instructorUsername từ user đang đăng nhập
        if (authentication != null) {
            course.setInstructorUsername(authentication.getName());
        }
        Course created = courseService.createCourse(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Cập nhật khóa học (YÊU CẦU JWT - chỉ chủ sở hữu hoặc ADMIN).
     *
     * BUỔI 5 - ABAC: InstructorA sửa khóa InstructorB → 403
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN', 'ACADEMIC_ADMIN')")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id,
                                               @Valid @RequestBody Course course,
                                               Authentication authentication) {
        return ResponseEntity.ok(courseService.updateCourse(id, course, authentication));
    }

    /**
     * Xóa khóa học (YÊU CẦU JWT - chỉ chủ sở hữu hoặc ADMIN).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN', 'ACADEMIC_ADMIN')")
    public ResponseEntity<Map<String, String>> deleteCourse(@PathVariable Long id,
                                                            Authentication authentication) {
        courseService.deleteCourse(id, authentication);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Đã xóa thành công khóa học với ID: " + id);
        return ResponseEntity.ok(response);
    }
}
