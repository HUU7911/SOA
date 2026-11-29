package com.example.course_service.service;

import com.example.course_service.entity.Course;
import com.example.course_service.exception.ForbiddenException;
import com.example.course_service.exception.ResourceNotFoundException;
import com.example.course_service.repository.CourseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Layer xử lý logic nghiệp vụ cho Course.
 *
 * BUỔI 5 - Bổ sung kiểm tra quyền sở hữu (Resource Ownership):
 * - Giảng viên A không được sửa/xóa khóa học của Giảng viên B
 * - Học viên không được tạo/sửa khóa học
 */
@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    // Lấy danh sách khóa học có hỗ trợ lọc, sắp xếp và phân trang
    @Transactional(readOnly = true)
    public Page<Course> getAllCourses(String name, String instructor,
                                      int page, int size, String sortBy) {
        Sort sort = Sort.by(Sort.Direction.ASC, sortBy != null ? sortBy : "id");
        Pageable pageable = PageRequest.of(page, size, sort);

        if (name != null && !name.trim().isEmpty()) {
            return courseRepository.findByNameContainingIgnoreCase(name.trim(), pageable);
        }

        if (instructor != null && !instructor.trim().isEmpty()) {
            return courseRepository.findByInstructorContainingIgnoreCase(instructor.trim(), pageable);
        }

        return courseRepository.findAll(pageable);
    }

    // Lấy chi tiết khóa học theo ID
    @Transactional(readOnly = true)
    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy khóa học với ID: " + id));
    }

    // Thêm mới khóa học
    @Transactional
    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    /**
     * Cập nhật thông tin khóa học - CÓ KIỂM TRA QUYỀN SỞ HỮU.
     *
     * BUỔI 5 - ABAC:
     * - INSTRUCTOR: chỉ sửa khóa học do MÌNH tạo
     * - ADMIN/ACADEMIC_ADMIN: sửa được tất cả
     * - STUDENT: không được sửa (đã chặn ở SecurityConfig)
     */
    @Transactional
    public Course updateCourse(Long id, Course updatedData, Authentication auth) {
        Course existing = getCourseById(id);

        // Kiểm tra quyền sở hữu nếu là INSTRUCTOR
        if (auth != null) {
            String role = extractRole(auth);
            String currentUser = auth.getName();

            if ("INSTRUCTOR".equals(role)) {
                if (existing.getInstructorUsername() != null
                        && !existing.getInstructorUsername().equals(currentUser)) {
                    throw new ForbiddenException(
                            "Bạn không phải tác giả khóa học này. " +
                            "Không thể sửa khóa học của đồng nghiệp.");
                }
            }
        }

        existing.setName(updatedData.getName());
        existing.setDescription(updatedData.getDescription());
        existing.setPrice(updatedData.getPrice());
        existing.setInstructor(updatedData.getInstructor());

        return courseRepository.save(existing);
    }

    /**
     * Xóa khóa học - CÓ KIỂM TRA QUYỀN SỞ HỮU.
     */
    @Transactional
    public void deleteCourse(Long id, Authentication auth) {
        Course course = getCourseById(id);

        if (auth != null) {
            String role = extractRole(auth);
            String currentUser = auth.getName();

            if ("INSTRUCTOR".equals(role)) {
                if (course.getInstructorUsername() != null
                        && !course.getInstructorUsername().equals(currentUser)) {
                    throw new ForbiddenException(
                            "Bạn không phải tác giả khóa học này. " +
                            "Không thể xóa khóa học của đồng nghiệp.");
                }
            }
        }

        courseRepository.delete(course);
    }

    // Kiểm tra khóa học có tồn tại hay không
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return courseRepository.existsById(id);
    }

    /**
     * Trích xuất role từ Authentication (bỏ prefix "ROLE_").
     */
    private String extractRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst()
                .orElse("UNKNOWN");
    }
}
