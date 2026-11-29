package com.example.course_service.controller;

import com.example.course_service.dto.LoginRequest;
import com.example.course_service.dto.LoginResponse;
import com.example.course_service.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Auth Controller - API xác thực và phát hành JWT.
 *
 * BUỔI 5 - Endpoint:
 * POST /api/v1/auth/login → Đăng nhập, nhận JWT token
 *
 * Ví dụ request (Postman):
 * POST http://localhost:8081/api/v1/auth/login
 * Content-Type: application/json
 * {
 *   "username": "student01",
 *   "password": "password123"
 * }
 *
 * Ví dụ response:
 * {
 *   "token": "eyJhbGciOiJIUzI1NiJ9...",
 *   "username": "student01",
 *   "role": "STUDENT",
 *   "tokenType": "Bearer",
 *   "expiresIn": 86400000
 * }
 */
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * API Đăng nhập.
     * Public - không yêu cầu JWT.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * API kiểm tra Auth Service hoạt động.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Auth Service");
        response.put("message", "Hệ thống xác thực hoạt động bình thường");
        return ResponseEntity.ok(response);
    }
}
