package com.example.course_service.config;

import com.example.course_service.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Cấu hình Spring Security cho Course Service.
 *
 * BUỔI 5 - Security Filter Chain:
 *
 * Request → JwtFilter → AuthorizationFilter → Controller
 *
 * Các quy tắc:
 * 1. API Auth (login): Công khai
 * 2. API GET danh sách/preview: Công khai (Hệ thống B - Guest access)
 * 3. API khác: Yêu cầu JWT hợp lệ
 * 4. Session: STATELESS (không lưu session, mỗi request tự xác thực bằng JWT)
 * 5. CSRF: Disabled (vì dùng JWT, không dùng cookie)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Cho phép dùng @PreAuthorize trên method
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * Cấu hình Security Filter Chain.
     *
     * Quy tắc phân quyền URL:
     * - /api/v1/auth/** → Public (login, register)
     * - GET /api/v1/courses/** → Public (Hệ thống B: Guest xem danh mục)
     * - GET /api/v1/lessons/preview/** → Public (Hệ thống B: xem bài thử)
     * - /h2-console/** → Public (dev tools)
     * - /swagger-ui/**, /api-docs/** → Public (documentation)
     * - Tất cả còn lại → Yêu cầu JWT hợp lệ (authenticated)
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http

                .csrf(csrf -> csrf.disable())

                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/courses/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/courses/hello").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/courses/instance-info").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/lessons/preview/**").permitAll()

                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html",
                                "/api-docs/**", "/v3/api-docs/**")
                        .permitAll()

                        .anyRequest().authenticated())

                .exceptionHandling(ex -> ex
                        // 401 Unauthorized: Không có token hoặc token không hợp lệ
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write(
                                    "{\"status\":401," +
                                            "\"error\":\"Unauthorized\"," +
                                            "\"message\":\"Vui lòng đăng nhập để truy cập tài nguyên này\"," +
                                            "\"timestamp\":\"" + LocalDateTime.now() + "\"}");
                        })
                        // 403 Forbidden: Đã xác thực nhưng không đủ quyền
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write(
                                    "{\"status\":403," +
                                            "\"error\":\"Forbidden\"," +
                                            "\"message\":\"Bạn không có quyền truy cập tài nguyên này\"," +
                                            "\"timestamp\":\"" + LocalDateTime.now() + "\"}");
                        }))

                // 5. Cho phép H2 Console hiển thị trong iframe
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))

                // 6. Thêm JwtFilter TRƯỚC UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * BÀI 7 - RestTemplate với Client-Side LoadBalancer & Timeout.
     *
     * @LoadBalanced:
     * - Tự động chặn các URL dạng "http://SERVICE-ID/path"
     * - Tra cứu danh sách IP:PORT của service từ Eureka Service Registry
     * - Áp dụng thuật toán cân bằng tải (mặc định: Round Robin) để chọn instance
     * - Tự động thay thế SERVICE-ID thành IP:PORT thực tế trước khi gửi HTTP request
     */
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(5));
        return new RestTemplate(factory);
    }
}
