package com.example.course_service.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT Authentication Filter - Bộ lọc xác thực JWT trên MỖI request.
 *
 * BUỔI 5 - Security Filter Chain Flow:
 *
 * Client Request
 * │
 * ▼
 * ┌──────────────────────────┐
 * │ JwtAuthenticationFilter │ ← Bộ lọc này
 * │ │
 * │ 1. Đọc header │
 * │ "Authorization: │
 * │ Bearer <token>" │
 * │ │
 * │ 2. Giải mã JWT │
 * │ → username, role │
 * │ │
 * │ 3. Tạo Authentication │
 * │ object với authorities│
 * │ │
 * │ 4. Đặt vào │
 * │ SecurityContext │
 * └──────────┬───────────────┘
 * │
 * ▼
 * ┌──────────────────────────┐
 * │ AuthorizationFilter │ ← Spring Security kiểm tra quyền
 * │ (requestMatchers rules) │
 * └──────────┬───────────────┘
 * │
 * ▼
 * Controller
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // Bỏ "Bearer " (7 ký tự)

            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.getUsernameFromToken(token);
                String role = jwtUtil.getRoleFromToken(token);

                List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        authorities);

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}
