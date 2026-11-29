package com.example.course_service.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO cho request đăng nhập.
 *
 * Client gửi JSON:
 * {
 *   "username": "student01",
 *   "password": "password123"
 * }
 */
public class LoginRequest {

    @NotBlank(message = "Username không được để trống")
    private String username;

    @NotBlank(message = "Password không được để trống")
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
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
}
