package com.example.course_service.service;

import com.example.course_service.client.EnrollmentServiceClient;
import com.example.course_service.entity.Course;
import com.example.course_service.entity.Lesson;
import com.example.course_service.exception.ForbiddenException;
import com.example.course_service.exception.ResourceNotFoundException;
import com.example.course_service.repository.LessonRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lesson Service - Xử lý logic nghiệp vụ cho Bài học (Hệ thống B - Course
 * Marketplace).
 *
 * BUỔI 5 - Bảo vệ tài sản số:
 *
 * Quy tắc truy cập bài học:
 * ┌─────────────────┬────────────────────────────────────────────┐
 * │ Vai trò │ Quyền truy cập bài học │
 * ├─────────────────┼────────────────────────────────────────────┤
 * │ GUEST │ Chỉ bài học preview (isPreview = true) │
 * │ STUDENT │ Preview + bài học của khóa ĐÃ MUA │
 * │ INSTRUCTOR │ Preview + bài học khóa MÌNH TẠO │
 * │ ADMIN │ Tất cả (kiểm duyệt) │
 * └─────────────────┴────────────────────────────────────────────┘
 *
 * Flow kiểm tra quyền xem bài học đầy đủ:
 * Student → getCourseLesson()
 * ├── Kiểm tra: bài học có phải preview? → OK
 * ├── Kiểm tra: role == ADMIN? → OK
 * ├── Kiểm tra: role == INSTRUCTOR && là chủ khóa học? → OK
 * └── Kiểm tra: role == STUDENT && đã ghi danh? → Gọi Enrollment Service
 */
@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseService courseService;
    private final EnrollmentServiceClient enrollmentServiceClient;

    public LessonService(LessonRepository lessonRepository,
            CourseService courseService,
            EnrollmentServiceClient enrollmentServiceClient) {
        this.lessonRepository = lessonRepository;
        this.courseService = courseService;
        this.enrollmentServiceClient = enrollmentServiceClient;
    }

    /**
     * Xem bài học preview (Public - không cần đăng nhập).
     */
    @Transactional(readOnly = true)
    public List<Lesson> getPreviewLessons(Long courseId) {
        // Kiểm tra khóa học tồn tại
        courseService.getCourseById(courseId);
        return lessonRepository.findByCourseIdAndPreviewTrueOrderByOrderIndex(courseId);
    }

    /**
     * Xem tất cả bài học của khóa học - CÓ KIỂM TRA QUYỀN.
     *
     * Đây là API bảo vệ tài sản số:
     * - STUDENT phải có bản ghi ENROLLED hợp lệ
     * - INSTRUCTOR chỉ xem khóa học của mình
     * - ADMIN xem tất cả
     *
     * @param jwtToken token để truyền tiếp khi gọi Enrollment Service
     */
    @Transactional(readOnly = true)
    public List<Lesson> getAllLessons(Long courseId, Authentication auth, String jwtToken) {
        String currentUser = auth.getName();
        String role = extractRole(auth);

        // Kiểm tra khóa học tồn tại
        Course course = courseService.getCourseById(courseId);

        switch (role) {
            case "ADMIN":
            case "ACADEMIC_ADMIN":
                // Admin xem được tất cả
                break;

            case "INSTRUCTOR":
                // Instructor chỉ xem bài học khóa học của mình
                if (!course.getInstructorUsername().equals(currentUser)) {
                    throw new ForbiddenException(
                            "Bạn không phải tác giả khóa học này");
                }
                break;

            case "STUDENT":
                // Student phải đã ghi danh (mua khóa học)
                // → Gọi Enrollment Service để kiểm tra (Service-to-Service)
                boolean enrolled = enrollmentServiceClient.isStudentEnrolled(
                        currentUser, courseId, jwtToken);
                if (!enrolled) {
                    throw new ForbiddenException(
                            "Bạn chưa ghi danh khóa học này. " +
                                    "Vui lòng mua khóa học để xem toàn bộ bài học.");
                }
                break;

            default:
                throw new ForbiddenException("Vai trò không hợp lệ");
        }

        return lessonRepository.findByCourseIdOrderByOrderIndex(courseId);
    }

    /**
     * Tạo bài học mới (chỉ INSTRUCTOR - chủ khóa học).
     */
    @Transactional
    public Lesson createLesson(Lesson lesson, Authentication auth) {
        String currentUser = auth.getName();
        String role = extractRole(auth);

        // Chỉ INSTRUCTOR hoặc ADMIN mới được tạo
        if (!"INSTRUCTOR".equals(role) && !"ADMIN".equals(role)) {
            throw new ForbiddenException("Chỉ giảng viên mới được tạo bài học");
        }

        // INSTRUCTOR phải là chủ khóa học
        if ("INSTRUCTOR".equals(role)) {
            Course course = courseService.getCourseById(lesson.getCourseId());
            if (!course.getInstructorUsername().equals(currentUser)) {
                throw new ForbiddenException(
                        "Bạn không phải tác giả khóa học này. " +
                                "Không thể tạo bài học cho khóa học của đồng nghiệp.");
            }
        }

        return lessonRepository.save(lesson);
    }

    /**
     * Cập nhật bài học (chỉ INSTRUCTOR chủ khóa học).
     */
    @Transactional
    public Lesson updateLesson(Long lessonId, Lesson updatedData, Authentication auth) {
        String currentUser = auth.getName();
        String role = extractRole(auth);

        Lesson existing = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy bài học với ID: " + lessonId));

        // Kiểm tra quyền sở hữu
        if ("INSTRUCTOR".equals(role)) {
            Course course = courseService.getCourseById(existing.getCourseId());
            if (!course.getInstructorUsername().equals(currentUser)) {
                throw new ForbiddenException(
                        "Bạn không phải tác giả khóa học này. " +
                                "Không thể sửa bài học của đồng nghiệp.");
            }
        } else if (!"ADMIN".equals(role)) {
            throw new ForbiddenException("Bạn không có quyền sửa bài học");
        }

        existing.setTitle(updatedData.getTitle());
        existing.setContent(updatedData.getContent());
        existing.setVideoUrl(updatedData.getVideoUrl());
        existing.setPreview(updatedData.isPreview());
        existing.setOrderIndex(updatedData.getOrderIndex());

        return lessonRepository.save(existing);
    }

    private String extractRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst()
                .orElse("UNKNOWN");
    }
}
