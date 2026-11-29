package com.example.course_service.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * REST Client gọi sang Enrollment Service để kiểm tra trạng thái ghi danh.
 *
 * BÀI 6 - Service Integration (Consumer hoàn chỉnh):
 *
 *   Course Service (Consumer)            Enrollment Service (Provider)
 *   │                                    │
 *   │ GET /api/v1/enrollments/check      │
 *   │ ?studentUsername=student1           │
 *   │ &courseId=1                         │
 *   │ Authorization: Bearer <jwt>        │
 *   │ ──────────────────────────────────→ │
 *   │                                    │ Query enrollment_db
 *   │ ←────────────────────────────────── │
 *   │ { "enrolled": true }               │
 *
 * Xử lý lỗi toàn diện (BÀI 6):
 * ┌─────────────────────────────┬──────────────────────────────────┐
 * │ Tình huống                  │ Xử lý                           │
 * ├─────────────────────────────┼──────────────────────────────────┤
 * │ Response 200 + enrolled     │ return true                     │
 * │ Response 200 + not enrolled │ return false                    │
 * │ Response 400 Bad Request    │ log warning + return false      │
 * │ Response 404 Not Found      │ log warning + return false      │
 * │ Response 5xx Server Error   │ log error + return false        │
 * │ Connection refused          │ log error + return false        │
 * │ Timeout (connect/read)      │ log error + return false        │
 * │ Null response body          │ log warning + return false      │
 * └─────────────────────────────┴──────────────────────────────────┘
 *
 * LƯU Ý THIẾT KẾ:
 * - JWT token được TRUYỀN TIẾP (Token Propagation) từ client request
 * - Method trả về boolean (fail-safe: false khi lỗi)
 * - Trong production: nên thêm Circuit Breaker (Resilience4j) và retry
 */
@Component
public class EnrollmentServiceClient {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentServiceClient.class);

    private final RestTemplate restTemplate;
    private final String enrollmentServiceUrl;

    public EnrollmentServiceClient(RestTemplate restTemplate,
            @Value("${enrollment-service.url}") String enrollmentServiceUrl) {
        this.restTemplate = restTemplate;
        this.enrollmentServiceUrl = enrollmentServiceUrl;
    }

    /**
     * Kiểm tra học viên đã ghi danh khóa học chưa.
     *
     * @param studentUsername username sinh viên (lấy từ JWT subject)
     * @param courseId        ID khóa học cần kiểm tra
     * @param jwtToken        JWT token để truyền tiếp sang Enrollment Service
     * @return true nếu sinh viên đã enrolled, false nếu chưa hoặc có lỗi
     */
    @SuppressWarnings("unchecked")
    public boolean isStudentEnrolled(String studentUsername, Long courseId, String jwtToken) {
        String url = enrollmentServiceUrl
                + "/api/v1/enrollments/check?studentUsername=" + studentUsername
                + "&courseId=" + courseId;

        log.info(">>> [S2S] Gọi Enrollment Service: GET {}", url);

        try {
            // Truyền JWT token sang Enrollment Service (Token Propagation)
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(jwtToken);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, Map.class);

            String servedByPort = response.getHeaders().getFirst("X-Instance-Port");
            if (response.getBody() != null) {
                boolean enrolled = Boolean.TRUE.equals(response.getBody().get("enrolled"));
                log.info("<<< [S2S - LoadBalanced] Enrollment Service phản hồi (instance port: {}): enrolled={} (studentUsername={}, courseId={})",
                        servedByPort, enrolled, studentUsername, courseId);
                return enrolled;
            }

            log.warn("<<< [S2S] Enrollment Service trả về response body null");
            return false;

        } catch (HttpClientErrorException e) {
            // 4xx errors: Bad Request, Not Found, Forbidden, etc.
            log.warn("<<< [S2S] Enrollment Service trả lỗi client {}: {}",
                    e.getStatusCode(), e.getResponseBodyAsString());
            return false;

        } catch (HttpServerErrorException e) {
            // 5xx errors: Internal Server Error, Service Unavailable
            log.error("<<< [S2S] Enrollment Service lỗi server {}: {}",
                    e.getStatusCode(), e.getResponseBodyAsString());
            return false;

        } catch (ResourceAccessException e) {
            // Connection refused, timeout, DNS failure
            // Phân biệt timeout vs connection refused
            String cause = e.getCause() != null ? e.getCause().getClass().getSimpleName() : "Unknown";
            log.error("<<< [S2S] Enrollment Service không khả dụng ({}): {}",
                    cause, e.getMessage());
            // Trong production: có thể throw ServiceUnavailableException
            // thay vì return false, tùy nghiệp vụ
            return false;

        } catch (Exception e) {
            // Bắt tất cả lỗi không mong đợi
            log.error("<<< [S2S] Lỗi không xác định khi gọi Enrollment Service: {}",
                    e.getMessage(), e);
            return false;
        }
    }
}
