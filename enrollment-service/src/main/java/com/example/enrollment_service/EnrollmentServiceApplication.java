package com.example.enrollment_service;

import com.example.enrollment_service.entity.Enrollment;
import com.example.enrollment_service.repository.EnrollmentRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@SpringBootApplication
public class EnrollmentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnrollmentServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initEnrollmentData(EnrollmentRepository enrollmentRepository,
                                         ObjectMapper objectMapper,
                                         @Value("${app.data-source-dir:./data-source}") String dataSourceDir) {
        return args -> {
            if (enrollmentRepository.count() == 0) {
                Path dataDir = Path.of(dataSourceDir);
                if (!java.nio.file.Files.isDirectory(dataDir)) {
                    Path parentPath = Path.of("..").resolve(dataSourceDir).normalize();
                    if (java.nio.file.Files.isDirectory(parentPath)) {
                        dataDir = parentPath;
                    }
                }
                Path path = dataDir.resolve("enrollments.json");
                if (!path.toFile().isFile()) {
                    throw new IllegalStateException("Không tìm thấy file dữ liệu khởi tạo: " + path.toAbsolutePath());
                }
                List<Enrollment> enrollments = objectMapper.readValue(path.toFile(), new TypeReference<List<Enrollment>>() {});
                enrollmentRepository.saveAll(enrollments);
            }
        };
    }
}
