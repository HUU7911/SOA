package com.example.course_service.entity;

import jakarta.persistence.*;

/**
 * Entity User - Bảng người dùng cho xác thực và phân quyền.
 *
 * BUỔI 5 - Authentication & Authorization:
 * - username/password: Dùng cho đăng nhập (Authentication - "Ai đang gọi?")
 * - role: Phân quyền theo vai trò (Authorization - RBAC - "Được phép làm gì?")
 * - Mật khẩu được băm bằng BCrypt trước khi lưu vào database
 *
 * Các vai trò hỗ trợ:
 * - STUDENT: Học viên (Hệ thống A + B)
 * - INSTRUCTOR: Giảng viên (Hệ thống A + B)
 * - ACADEMIC_ADMIN: Quản trị học vụ (Hệ thống A)
 * - ADMIN: Quản trị nền tảng (Hệ thống B)
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false)
    private String password; // Lưu trữ dưới dạng BCrypt hash, KHÔNG BAO GIỜ lưu plain text

    @Column(nullable = false, length = 30)
    private String role; // STUDENT, INSTRUCTOR, ACADEMIC_ADMIN, ADMIN

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(length = 100)
    private String email;

    @Column(nullable = false)
    private boolean enabled = true;

    // ===== CONSTRUCTORS =====

    public User() {
    }

    public User(String username, String password, String role, String fullName, String email) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
    }

    // ===== GETTERS & SETTERS =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
