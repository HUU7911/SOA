package com.example.course_service.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Tiện ích JWT - Tạo và xác thực JSON Web Token.
 *
 * 1. User đăng nhập thành công → generateToken(username, role)
 * 2. Client gửi token trong header: Authorization: Bearer <token>
 * 3. Filter gọi validateToken() → getUsernameFromToken() + getRoleFromToken()
 * 4. Thiết lập SecurityContext cho request hiện tại
 *
 * Cấu trúc JWT payload:
 * {
 * "sub": "student01", ← subject (username)
 * "role": "STUDENT", ← vai trò để phân quyền RBAC
 * "iat": 1698765432, ← issued at (thời điểm phát hành)
 * "exp": 1698851832 ← expiration (thời điểm hết hạn)
 * }
 */
@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final long expiration;

    public JwtUtil(@Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration) {
        // Tạo SecretKey từ chuỗi bí mật (HMAC-SHA256 yêu cầu >= 256 bits = 32 bytes)
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    /**
     * Tạo JWT token cho user đã xác thực.
     *
     * @param username
     * @param role
     * @return
     */
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(secretKey)
                .compact();
    }

    /**
     * Trích xuất username từ token.
     */
    public String getUsernameFromToken(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * Trích xuất role từ token.
     */
    public String getRoleFromToken(String token) {
        return getClaims(token).get("role", String.class);
    }

    /**
     * Kiểm tra token có hợp lệ không
     */
    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            // Token đã hết hạn
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            // Token không hợp lệ (sai chữ ký, sai format, ...)
            return false;
        }
    }

    /**
     * Giải mã và xác thực token, trả về payload (Claims).
     */
    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
