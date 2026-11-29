package com.example.course_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * Entity Course - ánh xạ bảng "courses" trong course_db.
 */
@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên khóa học không được để trống")
    @Size(min = 2, max = 200, message = "Tên khóa học phải từ 2 đến 200 ký tự")
    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 1000)
    private String description;

    @Min(value = 0, message = "Giá không được âm")
    @Column(nullable = false)
    private double price;

    @NotBlank(message = "Giảng viên không được để trống")
    @Column(nullable = false, length = 100)
    private String instructor;

    /**
     * BUỔI 5 - Resource Ownership:
     * Liên kết khóa học với tài khoản giảng viên để kiểm tra quyền sở hữu.
     * - Giảng viên A không được sửa khóa học của Giảng viên B
     * - Giảng viên chỉ chấm điểm lớp mình phụ trách
     */
    @Column(name = "instructor_username", length = 50)
    private String instructorUsername;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Tự động gán thời gian tạo và cập nhật
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Course() {
    }

    public Course(String name, String description, double price, String instructor) {
        this(name, description, price, instructor, null);
    }

    public Course(String name, String description, double price, String instructor,
                  String instructorUsername) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.instructor = instructor;
        this.instructorUsername = instructorUsername;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public String getInstructorUsername() {
        return instructorUsername;
    }

    public void setInstructorUsername(String instructorUsername) {
        this.instructorUsername = instructorUsername;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
