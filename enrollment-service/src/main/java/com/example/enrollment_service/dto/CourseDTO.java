package com.example.enrollment_service.dto;

import java.time.LocalDateTime;

/**
 * DTO để nhận dữ liệu Course từ Course Service.
 *
 * BÀI 5: Khi Enrollment Service gọi GET /api/v1/courses/{id},
 * nó nhận về JSON và map vào DTO này.
 *
 * Tại sao dùng DTO thay vì Course Entity?
 * - Enrollment Service KHÔNG có Course Entity (đó là của Course Service)
 * - DTO chỉ chứa các field cần thiết
 * - Giữ hai service hoàn toàn độc lập
 */
public class CourseDTO {

    private Long id;
    private String name;
    private String description;
    private double price;
    private String instructor;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ===== CONSTRUCTORS =====

    public CourseDTO() {
    }

    // ===== GETTERS & SETTERS =====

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
