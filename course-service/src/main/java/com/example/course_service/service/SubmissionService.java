package com.example.course_service.service;

import com.example.course_service.entity.Course;
import com.example.course_service.entity.Submission;
import com.example.course_service.exception.ForbiddenException;
import com.example.course_service.exception.ResourceNotFoundException;
import com.example.course_service.repository.SubmissionRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Submission Service - Xử lý logic nghiệp vụ cho Bài nộp (Hệ thống A - LMS).
 *
 * BUỔI 5 - ABAC / BOLA Prevention:
 *
 * Quy tắc bảo mật:
 * ┌─────────────────┬──────────────────────────────────────────┐
 * │ Vai trò │ Quyền hạn │
 * ├─────────────────┼──────────────────────────────────────────┤
 * │ STUDENT │ Chỉ xem bài nộp + điểm CỦA MÌNH │
 * │ INSTRUCTOR │ Xem + chấm điểm lớp MÌNH PHỤ TRÁCH │
 * │ ACADEMIC_ADMIN │ Xem tất cả (báo cáo) │
 * └─────────────────┴──────────────────────────────────────────┘
 *
 * IDOR Attack Prevention:
 * student01 gọi GET /api/v1/submissions/SUB1002 (bài của student02)
 * → Service kiểm tra: submission.studentUsername != currentUser
 * → Throw ForbiddenException (403) hoặc ResourceNotFoundException (404)
 */
@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final CourseService courseService;

    public SubmissionService(SubmissionRepository submissionRepository,
            CourseService courseService) {
        this.submissionRepository = submissionRepository;
        this.courseService = courseService;
    }

    /**
     * Xem bài nộp theo submissionCode - CÓ KIỂM TRA QUYỀN SỞ HỮU.
     *
     * BOLA Prevention:
     * - STUDENT: chỉ xem bài nộp của chính mình
     * - INSTRUCTOR: chỉ xem bài nộp của lớp mình phụ trách
     * - ACADEMIC_ADMIN: xem tất cả
     */
    @Transactional(readOnly = true)
    public Submission getSubmissionByCode(String submissionCode, Authentication auth) {
        String currentUser = auth.getName();
        String role = extractRole(auth);

        Submission submission = submissionRepository.findBySubmissionCode(submissionCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy bài nộp với mã: " + submissionCode));

        switch (role) {
            case "STUDENT":
                // STUDENT chỉ xem được bài nộp CỦA CHÍNH MÌNH
                if (!submission.getStudentUsername().equals(currentUser)) {
                    // Trả 403 Forbidden
                    throw new ForbiddenException(
                            "Bạn không có quyền xem bài nộp này");
                }
                break;

            case "INSTRUCTOR":
                // INSTRUCTOR chỉ xem bài nộp của lớp MÌNH PHỤ TRÁCH
                Course course = courseService.getCourseById(submission.getCourseId());
                if (!course.getInstructorUsername().equals(currentUser)) {
                    throw new ForbiddenException(
                            "Bạn không phụ trách lớp học này");
                }
                break;

            case "ACADEMIC_ADMIN":
            case "ADMIN":
                // Admin xem được tất cả
                break;

            default:
                throw new ForbiddenException("Vai trò không hợp lệ");
        }

        return submission;
    }

    /**
     * Nộp bài (chỉ STUDENT).
     */
    @Transactional
    public Submission createSubmission(Submission submission, Authentication auth) {
        String currentUser = auth.getName();

        // Gán username của người nộp
        submission.setStudentUsername(currentUser);
        submission.setSubmittedAt(LocalDateTime.now());

        return submissionRepository.save(submission);
    }

    /**
     * Chấm điểm bài nộp - CÓ KIỂM TRA QUYỀN.
     *
     * Chỉ INSTRUCTOR của lớp phụ trách mới được chấm điểm.
     * instructor01 chấm điểm lớp instructor02 → 403 Forbidden
     */
    @Transactional
    public Submission gradeSubmission(String submissionCode, Double grade,
            Authentication auth) {
        String currentUser = auth.getName();

        Submission submission = submissionRepository.findBySubmissionCode(submissionCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy bài nộp với mã: " + submissionCode));

        // KIỂM TRA: Giảng viên có phụ trách lớp này không?
        Course course = courseService.getCourseById(submission.getCourseId());
        if (!course.getInstructorUsername().equals(currentUser)) {
            throw new ForbiddenException(
                    "Bạn không được phân công giảng dạy lớp này. " +
                            "Không thể chấm điểm bài nộp của lớp khác.");
        }

        // Cập nhật điểm
        submission.setGrade(grade);
        submission.setGradedBy(currentUser);
        submission.setGradedAt(LocalDateTime.now());

        return submissionRepository.save(submission);
    }

    /**
     * Xem tất cả bài nộp của học viên hiện tại.
     */
    @Transactional(readOnly = true)
    public List<Submission> getMySubmissions(Authentication auth) {
        return submissionRepository.findByStudentUsername(auth.getName());
    }

    /**
     * Trích xuất role từ Authentication (bỏ prefix "ROLE_").
     */
    private String extractRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5)) // Bỏ "ROLE_"
                .findFirst()
                .orElse("UNKNOWN");
    }
}
