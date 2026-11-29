package com.example.course_service.entity;

import jakarta.persistence.*;

/**
 * Entity Lesson - Bài học thuộc khóa học (Hệ thống B - Course Marketplace).
 *
 * BUỔI 5 - Bảo vệ tài sản số:
 * - preview = true: Bài học dùng thử, GUEST có thể xem (Public)
 * - preview = false: Bài học trả phí, chỉ học viên ĐÃ GHI DANH mới được xem
 *
 * Quy tắc bảo mật:
 * - Danh mục khóa học và bài học preview: Công khai
 * - Bài học đầy đủ (video, tài liệu): Yêu cầu ENROLLED hợp lệ
 * - Giảng viên A KHÔNG được sửa bài học của Giảng viên B
 */
@Entity
@Table(name = "lessons")
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 5000)
    private String content; // Nội dung bài học

    @Column(name = "video_url", length = 500)
    private String videoUrl; // Link video (tài sản số cần bảo vệ)

    @Column(name = "is_preview", nullable = false)
    private boolean preview = false; // true = dùng thử miễn phí

    @Column(name = "order_index")
    private int orderIndex; // Thứ tự hiển thị trong khóa học

    // ===== CONSTRUCTORS =====

    public Lesson() {
    }

    public Lesson(Long courseId, String title, String content, String videoUrl,
                  boolean preview, int orderIndex) {
        this.courseId = courseId;
        this.title = title;
        this.content = content;
        this.videoUrl = videoUrl;
        this.preview = preview;
        this.orderIndex = orderIndex;
    }

    // ===== GETTERS & SETTERS =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public boolean isPreview() {
        return preview;
    }

    public void setPreview(boolean preview) {
        this.preview = preview;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }
}
