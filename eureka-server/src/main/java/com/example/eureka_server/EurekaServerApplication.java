package com.example.eureka_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Service Registry trung tâm cho toàn bộ hệ thống Microservices (Bài thực hành số 7).
 *
 * Chức năng cốt lõi:
 * 1. Quản lý trạng thái và danh sách các Microservices (Course Service, Enrollment Service).
 * 2. Tiếp nhận đăng ký (Registration) từ các Provider/Consumer qua cổng 8761.
 * 3. Nhận nhịp tim (Heartbeat) định kỳ 30 giây để duy trì trạng thái "UP".
 * 4. Cung cấp danh bạ dịch vụ để Client-Side LoadBalancer phân phối lưu lượng truy cập.
 *
 * Giao diện quản trị: http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}

