package com.example.enrollment_service.service;

import com.example.enrollment_service.client.CourseServiceClient;
import com.example.enrollment_service.dto.CourseDTO;
import com.example.enrollment_service.entity.Enrollment;
import com.example.enrollment_service.exception.DuplicateEnrollmentException;
import com.example.enrollment_service.exception.ResourceNotFoundException;
import com.example.enrollment_service.repository.EnrollmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service Layer cho Enrollment.
 *
 * BÀI 4 - Transaction và nghiệp vụ:
 * Khi tạo Enrollment (đăng ký khóa học):
 * 1. Kiểm tra Course tồn tại (gọi Course Service qua REST)
 * 2. Kiểm tra dữ liệu hợp lệ
 * 3. Lưu Enrollment vào database
 * 4. Nếu một bước thất bại → không tạo Enrollment
 *
 * BÀI 5 - Kết nối hai Service:
 * Enrollment Service
 * │
 * │ GET /api/v1/courses/{id}
 * ↓
 * Course Service
 * │
 * ↓
 * Course DB
 *
 * LƯU Ý QUAN TRỌNG:
 * 
 * @Transactional ở đây chỉ đảm bảo transaction cho enrollment_db.
 *                Nó KHÔNG tạo distributed transaction với Course Service.
 *                Nếu lưu Enrollment thành công nhưng sau đó Course bị xóa,
 *                dữ liệu vẫn tồn tại → đây là thực tế của kiến trúc
 *                microservices.
 */
@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseServiceClient courseServiceClient;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
            CourseServiceClient courseServiceClient) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseServiceClient = courseServiceClient;
    }

    // ===== BÀI 4: Transaction + Nghiệp vụ =====

    /**
     * Đăng ký khóa học cho sinh viên.
     *
     * Nghiệp vụ (BÀI 4 - Bước 1):
     * POST /api/v1/enrollments
     * │
     * ▼
     * EnrollmentService
     * │
     * ├── Bước 1: kiểm tra Course tồn tại (gọi Course Service)
     * │
     * ├── Bước 2: kiểm tra dữ liệu hợp lệ
     * │
     * └── Bước 3: lưu Enrollment
     *
     * @Transactional đảm bảo:
     *                - Nếu bước 3 thất bại → rollback (không lưu gì vào DB)
     *                - Sinh viên có thể tạo lỗi ở bước 3 để quan sát rollback
     */
    @Transactional
    public Enrollment createEnrollment(Enrollment enrollment) {
        // BƯỚC 1: Kiểm tra Course tồn tại (BÀI 5 - Service-to-Service)
        // Gọi REST sang Course Service, KHÔNG truy cập course_db trực tiếp!
        CourseDTO course = courseServiceClient.getCourseById(enrollment.getCourseId());
        // Nếu course không tồn tại → CourseServiceClient throw 404
        // Nếu Course Service tắt → CourseServiceClient throw 503

        // BƯỚC 2: Kiểm tra dữ liệu hợp lệ
        // (Validation cơ bản đã xử lý bởi @Valid ở Controller)
        // BÀI 6: Kiểm tra sinh viên đã đăng ký khóa này chưa (tránh trùng lặp)
        if (enrollment.getStudentUsername() != null) {
            boolean alreadyEnrolled = enrollmentRepository.existsByStudentUsernameAndCourseIdAndStatus(
                    enrollment.getStudentUsername(), enrollment.getCourseId(), "CONFIRMED");
            if (alreadyEnrolled) {
                throw new DuplicateEnrollmentException(
                        "Sinh viên '" + enrollment.getStudentUsername()
                                + "' đã đăng ký khóa học ID " + enrollment.getCourseId() + " rồi.");
            }
        }

        // BƯỚC 3: Lưu Enrollment vào enrollment_db
        enrollment.setStatus("CONFIRMED");
        return enrollmentRepository.save(enrollment);
    }

    // ===== BÀI 6: Service Integration - Check Enrollment =====

    /**
     * Kiểm tra sinh viên đã ghi danh khóa học chưa.
     *
     * Endpoint: GET /api/v1/enrollments/check?studentUsername=X&courseId=Y
     *
     * Flow:
     *   Course Service → GET /enrollments/check → EnrollmentService.checkEnrollment()
     *                                           → EnrollmentRepository.existsBy...()
     *                                           → return { "enrolled": true/false }
     *
     * @param studentUsername username sinh viên (từ JWT subject bên Course Service)
     * @param courseId        ID khóa học
     * @return true nếu sinh viên đã có enrollment với status CONFIRMED
     */
    @Transactional(readOnly = true)
    public boolean checkEnrollment(String studentUsername, Long courseId) {
        return enrollmentRepository.existsByStudentUsernameAndCourseIdAndStatus(
                studentUsername, courseId, "CONFIRMED");
    }

    /**
     * Lấy danh sách enrollments có phân trang.
     */
    @Transactional(readOnly = true)
    public Page<Enrollment> getAllEnrollments(int page, int size, String sortBy) {
        Sort sort = Sort.by(Sort.Direction.ASC, sortBy != null ? sortBy : "id");
        Pageable pageable = PageRequest.of(page, size, sort);
        return enrollmentRepository.findAll(pageable);
    }

    /**
     * Lấy enrollment theo ID.
     */
    @Transactional(readOnly = true)
    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy enrollment với ID: " + id));
    }

    /**
     * Lấy tất cả enrollment của 1 khóa học.
     */
    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollmentsByCourseId(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }

    /**
     * Hủy đăng ký (cập nhật status).
     */
    @Transactional
    public Enrollment cancelEnrollment(Long id) {
        Enrollment enrollment = getEnrollmentById(id);
        enrollment.setStatus("CANCELLED");
        return enrollmentRepository.save(enrollment);
    }

    /**
     * Xóa enrollment.
     */
    @Transactional
    public void deleteEnrollment(Long id) {
        Enrollment enrollment = getEnrollmentById(id);
        enrollmentRepository.delete(enrollment);
    }
}
