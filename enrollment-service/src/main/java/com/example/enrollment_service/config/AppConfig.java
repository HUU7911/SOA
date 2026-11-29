package com.example.enrollment_service.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Cấu hình RestTemplate để gọi REST API sang service khác.
 *
 * BÀI 7 - Client-Side LoadBalancer & Service Discovery:
 *
 * @LoadBalanced:
 * - Kích hoạt Spring Cloud LoadBalancer cho RestTemplate.
 * - Cho phép gọi service bằng Service ID: http://COURSE-SERVICE/api/v1/courses/{id}
 * - Tự động tra cứu danh sách instances từ Eureka Server (http://localhost:8761).
 * - Tự động cân bằng tải (Round Robin) khi có nhiều instances (ví dụ 8081 và 8083).
 *
 * Timeout (5 giây):
 * - Connect Timeout (5s) & Read Timeout (5s) bảo vệ chống treo thread khi service đối tác ngắt.
 */
@Configuration
public class AppConfig {

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(5));
        return new RestTemplate(factory);
    }
}
