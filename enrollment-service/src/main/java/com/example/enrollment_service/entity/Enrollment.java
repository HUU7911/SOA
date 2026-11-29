package com.example.enrollment_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity Enrollment - ánh xạ bảng "enrollments" trong enrollment_db.
 */
@Entity
@Table(name = "enrollments")
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Lưu ID tham chiếu logic, không tạo Foreign Key vật lý sang Course Service
    @NotNull(message = "Course ID không được để trống")
    @Column(name = "course_id", nullable = false)
    private Long courseId;

    /**
     * BÀI 6 - Username từ hệ thống User của Course Service.
     * Dùng để mapping giữa Enrollment ↔ User khi kiểm tra quyền truy cập bài học.
     * Đây là tham chiếu logic (không có FK vật lý) - đặc trưng kiến trúc
     * microservices.
     */
    @Column(name = "student_username", length = 50)
    private String studentUsername;

    @NotBlank(message = "Tên sinh viên không được để trống")
    @Size(min = 2, max = 100, message = "Tên sinh viên phải từ 2 đến 100 ký tự")
    @Column(name = "student_name", nullable = false, length = 100)
    private String studentName;

    @Email(message = "Email không hợp lệ")
    @Column(name = "student_email", length = 100)
    private String studentEmail;

    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;

    @Column(nullable = false, length = 20)
    private String status = "PENDING"; // PENDING, CONFIRMED, CANCELLED

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.enrollmentDate == null) {
            this.enrollmentDate = LocalDate.now();
        }
    }

    public Enrollment() {
    }

    public Enrollment(Long courseId, String studentName, String studentEmail,
            LocalDate enrollmentDate) {
        this.courseId = courseId;
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.enrollmentDate = enrollmentDate;
    }

    public Enrollment(Long courseId, String studentUsername, String studentName,
            String studentEmail, LocalDate enrollmentDate) {
        this.courseId = courseId;
        this.studentUsername = studentUsername;
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.enrollmentDate = enrollmentDate;
    }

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

    public String getStudentUsername() {
        return studentUsername;
    }

    public void setStudentUsername(String studentUsername) {
        this.studentUsername = studentUsername;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
