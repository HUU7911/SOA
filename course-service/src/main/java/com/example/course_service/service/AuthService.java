package com.example.course_service.service;

import com.example.course_service.dto.LoginRequest;
import com.example.course_service.dto.LoginResponse;
import com.example.course_service.entity.User;
import com.example.course_service.repository.UserRepository;
import com.example.course_service.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Auth Service - Xử lý logic xác thực người dùng.
 *
 * 
 *
 * Client POST /api/v1/auth/login
 * │ { "username": "student01", "password": "password123" }
 * ▼
 * AuthService.login()
 * │
 * ├── 1. Tìm user trong DB theo username
 * │
 * ├── 2. So sánh password với BCrypt hash
 * │ passwordEncoder.matches(plain, hash)
 * │
 * ├── 3. Nếu khớp → JwtUtil.generateToken(username, role)
 * │
 * └── 4. Trả về LoginResponse chứa JWT token
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final long jwtExpiration;

    public AuthService(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            @Value("${jwt.expiration}") long jwtExpiration) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.jwtExpiration = jwtExpiration;
    }

    /**
     * Xác thực người dùng và phát hành JWT.
     *
     * @param request
     * @return
     * @throws RuntimeException
     */
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException(
                        "Tên đăng nhập hoặc mật khẩu không chính xác"));

        if (!user.isEnabled()) {
            throw new RuntimeException("Tài khoản đã bị vô hiệu hóa");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Tên đăng nhập hoặc mật khẩu không chính xác");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

        return new LoginResponse(token, user.getUsername(), user.getRole(), jwtExpiration);
    }
}
