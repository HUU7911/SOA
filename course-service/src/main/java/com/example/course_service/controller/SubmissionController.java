package com.example.course_service.controller;

import com.example.course_service.dto.GradeRequest;
import com.example.course_service.entity.Submission;
import com.example.course_service.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Submission Controller - API quản lý bài nộp (Hệ thống A - Academic LMS).
 *
 * BUỔI 5 - Kịch bản kiểm thử bắt buộc:
 *
 * 1. student01 GET /api/v1/submissions/SUB1001 (bài của mình)     → 200 OK
 * 2. student01 GET /api/v1/submissions/SUB1002 (bài student02)    → 403 Forbidden
 * 3. instructor01 PUT /submissions/SUB1001/grade (lớp mình dạy)   → 200 OK
 * 4. instructor01 PUT /submissions/SUB1003/grade (lớp khác)       → 403 Forbidden
 * 5. Không có Token GET /api/v1/submissions/SUB1001               → 401 Unauthorized
 */
@RestController
@RequestMapping("/api/v1/submissions")
@CrossOrigin(origins = "*")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    /**
     * Xem bài nộp theo submissionCode.
     * ABAC: Kiểm tra quyền sở hữu trong Service layer.
     *
     * VD: GET /api/v1/submissions/SUB1001
     * Header: Authorization: Bearer <jwt-token>
     */
    @GetMapping("/{submissionCode}")
    public ResponseEntity<Submission> getSubmission(
            @PathVariable String submissionCode,
            Authentication authentication) {
        Submission submission = submissionService.getSubmissionByCode(
                submissionCode, authentication);
        return ResponseEntity.ok(submission);
    }

    /**
     * Xem tất cả bài nộp của học viên hiện tại.
     *
     * VD: GET /api/v1/submissions/my
     * → Chỉ trả về bài nộp của user đang đăng nhập
     */
    @GetMapping("/my")
    public ResponseEntity<List<Submission>> getMySubmissions(
            Authentication authentication) {
        return ResponseEntity.ok(submissionService.getMySubmissions(authentication));
    }

    /**
     * Nộp bài mới (chỉ STUDENT).
     *
     * VD: POST /api/v1/submissions
     * {
     *   "submissionCode": "SUB2001",
     *   "courseId": 1,
     *   "assignmentTitle": "Bài tập OOP",
     *   "content": "Nội dung bài làm..."
     * }
     */
    @PostMapping
    public ResponseEntity<Submission> createSubmission(
            @Valid @RequestBody Submission submission,
            Authentication authentication) {
        Submission created = submissionService.createSubmission(submission, authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Chấm điểm bài nộp (chỉ INSTRUCTOR phụ trách lớp).
     *
     * VD: PUT /api/v1/submissions/SUB1001/grade
     * { "grade": 8.5 }
     *
     * ABAC: Chỉ instructor của lớp mới được chấm điểm.
     */
    @PutMapping("/{submissionCode}/grade")
    public ResponseEntity<Submission> gradeSubmission(
            @PathVariable String submissionCode,
            @Valid @RequestBody GradeRequest gradeRequest,
            Authentication authentication) {
        Submission graded = submissionService.gradeSubmission(
                submissionCode, gradeRequest.getGrade(), authentication);
        return ResponseEntity.ok(graded);
    }
}
