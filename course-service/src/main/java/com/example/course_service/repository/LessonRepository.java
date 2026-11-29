package com.example.course_service.repository;

import com.example.course_service.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository cho Lesson Entity (Hệ thống B - Course Marketplace).
 */
@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    // Tìm tất cả bài học của một khóa học (sắp xếp theo orderIndex)
    List<Lesson> findByCourseIdOrderByOrderIndex(Long courseId);

    // Tìm các bài học preview (dùng thử) của một khóa học
    List<Lesson> findByCourseIdAndPreviewTrueOrderByOrderIndex(Long courseId);
}
