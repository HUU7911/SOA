package com.example.course_service.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Filter bổ sung Header định danh Instance vào mọi HTTP response.
 *
 * BÀI 7 - Client-Side Load Balancing & Multi-Instance Verification:
 * Khi chạy nhiều instance của Course Service (ví dụ: port 8081 và 8083),
 * filter này gắn header:
 * - X-Instance-Port: Cổng thực tế của instance đang phục vụ request
 * - X-Service-Name: course-service
 *
 * Giúp Consumer (Enrollment Service) và Postman quan sát được sự phân phối
 * request theo cơ chế Round Robin qua 20 lần gọi.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class InstanceInfoFilter implements Filter {

    @Value("${server.port:8081}")
    private String serverPort;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (response instanceof HttpServletResponse httpResponse) {
            httpResponse.setHeader("X-Instance-Port", serverPort);
            httpResponse.setHeader("X-Service-Name", "course-service");
        }
        chain.doFilter(request, response);
    }
}

