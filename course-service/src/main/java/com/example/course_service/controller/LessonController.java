package com.example.course_service.controller;

import com.example.course_service.entity.Lesson;
import com.example.course_service.service.LessonService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Lesson Controller - API quản lý bài học (Hệ thống B - Course Marketplace).
 *
 * BUỔI 5 - Kịch bản kiểm thử bắt buộc:
 *
 * 1. Guest GET /api/v1/lessons/preview/1          → 200 OK (xem bài thử)
 * 2. Student đã mua GET /api/v1/lessons/course/1  → 200 OK
 * 3. Student chưa mua GET /api/v1/lessons/course/2 → 403 Forbidden
 * 4. Student POST /api/v1/lessons                  → 403 Forbidden
 * 5. InstructorA PUT bài học của InstructorB        → 403 Forbidden
 */
@RestController
@RequestMapping("/api/v1/lessons")
@CrossOrigin(origins = "*")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    /**
     * Xem bài học dùng thử (Preview) - PUBLIC, không cần đăng nhập.
     *
     * VD: GET /api/v1/lessons/preview/1
     * → Trả về danh sách bài học có isPreview = true của khóa học ID=1
     */
    @GetMapping("/preview/{courseId}")
    public ResponseEntity<List<Lesson>> getPreviewLessons(@PathVariable Long courseId) {
        return ResponseEntity.ok(lessonService.getPreviewLessons(courseId));
    }

    /**
     * Xem toàn bộ bài học của khóa học - YÊU CẦU ĐĂNG NHẬP + GHI DANH.
     *
     * VD: GET /api/v1/lessons/course/1
     * Header: Authorization: Bearer <jwt-token>
     *
     * Flow: Controller → LessonService → EnrollmentServiceClient (S2S)
     */
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Lesson>> getAllLessons(
            @PathVariable Long courseId,
            Authentication authentication,
            HttpServletRequest request) {

        // Trích xuất JWT token từ request để truyền tiếp cho S2S call
        String jwtToken = extractToken(request);

        return ResponseEntity.ok(
                lessonService.getAllLessons(courseId, authentication, jwtToken));
    }

    /**
     * Tạo bài học mới (chỉ INSTRUCTOR chủ khóa học).
     */
    @PostMapping
    public ResponseEntity<Lesson> createLesson(
            @Valid @RequestBody Lesson lesson,
            Authentication authentication) {
        Lesson created = lessonService.createLesson(lesson, authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Cập nhật bài học (chỉ INSTRUCTOR chủ khóa học).
     */
    @PutMapping("/{id}")
    public ResponseEntity<Lesson> updateLesson(
            @PathVariable Long id,
            @Valid @RequestBody Lesson lesson,
            Authentication authentication) {
        return ResponseEntity.ok(lessonService.updateLesson(id, lesson, authentication));
    }

    /**
     * Trích xuất JWT token từ Authorization header.
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return "";
    }
}
