package com.example.course_service.repository;

import com.example.course_service.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository cho Submission Entity (Hệ thống A - LMS).
 */
@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    // Tìm bài nộp theo mã (VD: SUB1001) - dùng trong URL
    Optional<Submission> findBySubmissionCode(String submissionCode);

    // Tìm tất cả bài nộp của một học viên
    List<Submission> findByStudentUsername(String studentUsername);

    // Tìm tất cả bài nộp của một khóa học
    List<Submission> findByCourseId(Long courseId);

    // Tìm bài nộp theo khóa học VÀ học viên
    List<Submission> findByCourseIdAndStudentUsername(Long courseId, String studentUsername);
}
