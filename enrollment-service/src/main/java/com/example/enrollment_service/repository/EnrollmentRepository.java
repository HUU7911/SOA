package com.example.enrollment_service.repository;

import com.example.enrollment_service.entity.Enrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository cho Enrollment Entity.
 *
 * BÀI 6 - Thêm query methods phục vụ kiểm tra enrollment
 * cho Service-to-Service communication.
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // Tìm tất cả enrollment của 1 course
    List<Enrollment> findByCourseId(Long courseId);

    // Tìm theo tên sinh viên
    Page<Enrollment> findByStudentNameContainingIgnoreCase(String studentName, Pageable pageable);

    // Tìm theo course ID + phân trang
    Page<Enrollment> findByCourseId(Long courseId, Pageable pageable);

    // Tìm theo trạng thái
    List<Enrollment> findByStatus(String status);

    // Đếm số enrollment của 1 course
    long countByCourseId(Long courseId);

    // ===== BÀI 6: Service Integration - Phục vụ /check endpoint =====

    /**
     * Kiểm tra nhanh: sinh viên đã ghi danh khóa học chưa (với trạng thái cụ thể).
     * Dùng cho endpoint GET /api/v1/enrollments/check
     *
     * @param studentUsername username sinh viên (từ JWT subject)
     * @param courseId        ID khóa học
     * @param status          trạng thái ghi danh (CONFIRMED, PENDING, CANCELLED)
     * @return true nếu tồn tại bản ghi phù hợp
     */
    boolean existsByStudentUsernameAndCourseIdAndStatus(String studentUsername, Long courseId, String status);

    /**
     * Tìm enrollment theo studentUsername, courseId và status.
     */
    Optional<Enrollment> findByStudentUsernameAndCourseIdAndStatus(String studentUsername, Long courseId, String status);

    /**
     * Tìm tất cả enrollment của 1 sinh viên theo username.
     */
    List<Enrollment> findByStudentUsername(String studentUsername);

    /**
     * Kiểm tra nhanh (không kèm status).
     */
    boolean existsByStudentUsernameAndCourseId(String studentUsername, Long courseId);
}
