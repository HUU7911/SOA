package com.example.course_service.repository;

import com.example.course_service.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    // Tìm kiếm theo tên khóa học
    List<Course> findByNameContainingIgnoreCase(String name);

    // Tìm kiếm theo tên giảng viên
    List<Course> findByInstructorContainingIgnoreCase(String instructor);

    // Tìm kiếm kết hợp phân trang
    Page<Course> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Course> findByInstructorContainingIgnoreCase(String instructor, Pageable pageable);
}
