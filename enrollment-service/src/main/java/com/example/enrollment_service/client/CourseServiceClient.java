package com.example.enrollment_service.client;

import com.example.enrollment_service.dto.CourseDTO;
import com.example.enrollment_service.exception.ServiceUnavailableException;
import com.example.enrollment_service.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Client gọi sang Course Service qua Service ID và Spring Cloud LoadBalancer.
 *
 * BÀI 7 - Service Discovery & Client-Side Load Balancing:
 *
 *   Enrollment Service (Consumer)         Course Service (Provider)
 *   │                                     ├── Instance 1 (:8081)
 *   │ GET http://COURSE-SERVICE/...       └── Instance 2 (:8083)
 *   │ ──────────────────────────────────→  │
 *   │ Eureka Server giải quyết Service ID  │ Phục vụ luân phiên
 *   │ LoadBalancer chọn Instance           │ theo thuật toán Round Robin
 *   │ ←──────────────────────────────────  │
 *   │ X-Instance-Port: 8081 hoặc 8083      │
 */
@Component
public class CourseServiceClient {

    private static final Logger log = LoggerFactory.getLogger(CourseServiceClient.class);

    private final RestTemplate restTemplate;
    private final String courseServiceUrl;

    public CourseServiceClient(RestTemplate restTemplate,
                               @Value("${course-service.url}") String courseServiceUrl) {
        this.restTemplate = restTemplate;
        this.courseServiceUrl = courseServiceUrl;
    }

    /**
     * Lấy thông tin khóa học theo ID từ Course Service (sử dụng Service ID COURSE-SERVICE).
     */
    public CourseDTO getCourseById(Long courseId) {
        String url = courseServiceUrl + "/api/v1/courses/" + courseId;

        log.info(">>> [S2S - LoadBalanced] Gọi Course Service qua Service ID: GET {}", url);

        try {
            ResponseEntity<CourseDTO> response = restTemplate.getForEntity(url, CourseDTO.class);
            CourseDTO course = response.getBody();
            String servedByPort = response.getHeaders().getFirst("X-Instance-Port");

            if (course == null) {
                log.warn("<<< [S2S] Course Service trả về null cho courseId={}", courseId);
                throw new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + courseId);
            }

            log.info("<<< [S2S - LoadBalanced] Course Service phản hồi từ port {}: course.name='{}' (id={})",
                    servedByPort, course.getName(), course.getId());
            return course;

        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("<<< [S2S] Course Service trả 404: courseId={} không tồn tại", courseId);
            throw new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + courseId);

        } catch (HttpClientErrorException ex) {
            log.warn("<<< [S2S] Course Service trả lỗi client {}: {}",
                    ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new ResourceNotFoundException("Lỗi khi truy vấn khóa học ID: " + courseId);

        } catch (HttpServerErrorException ex) {
            log.error("<<< [S2S] Course Service lỗi server {}: {}",
                    ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new ServiceUnavailableException(
                    "Course Service đang gặp sự cố nội bộ. Vui lòng thử lại sau.");

        } catch (ResourceAccessException ex) {
            String cause = ex.getCause() != null ? ex.getCause().getClass().getSimpleName() : "Unknown";
            log.error("<<< [S2S] Course Service không khả dụng ({}) qua Service ID: {}",
                    cause, ex.getMessage());
            throw new ServiceUnavailableException(
                    "Course Service tạm thời không khả dụng (" + cause + "). Vui lòng kiểm tra Eureka Server và các instances.");
        }
    }

    /**
     * BÀI 7: Lấy thông tin khóa học kèm port của instance đã phục vụ request.
     * Hỗ trợ kiểm thử cân bằng tải Round Robin qua 20 requests.
     */
    public Map<String, Object> getCourseWithInstanceInfo(Long courseId) {
        String url = courseServiceUrl + "/api/v1/courses/" + courseId;
        ResponseEntity<CourseDTO> response = restTemplate.getForEntity(url, CourseDTO.class);

        String servedByPort = response.getHeaders().getFirst("X-Instance-Port");
        CourseDTO course = response.getBody();

        Map<String, Object> result = new HashMap<>();
        result.put("course", course);
        result.put("servedByPort", servedByPort != null ? servedByPort : "unknown");
        result.put("serviceId", "COURSE-SERVICE");
        return result;
    }
}
