package com.example.course_service;

import com.example.course_service.entity.Course;
import com.example.course_service.entity.Lesson;
import com.example.course_service.entity.Submission;
import com.example.course_service.entity.User;
import com.example.course_service.repository.CourseRepository;
import com.example.course_service.repository.LessonRepository;
import com.example.course_service.repository.SubmissionRepository;
import com.example.course_service.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@SpringBootApplication
public class CourseServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourseServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(CourseRepository courseRepository,
                                   UserRepository userRepository,
                                   LessonRepository lessonRepository,
                                   SubmissionRepository submissionRepository,
                                   PasswordEncoder passwordEncoder,
                                   ObjectMapper objectMapper,
                                   @Value("${app.data-source-dir:./data-source}") String dataSourceDir) {
        return args -> {
            Path dataDir = resolveDataDirectory(dataSourceDir);

            if (userRepository.count() == 0) {
                List<User> users = readJson(objectMapper, dataDir.resolve("users.json"), new TypeReference<List<User>>() {});
                users.forEach(user -> user.setPassword(passwordEncoder.encode(user.getPassword())));
                userRepository.saveAll(users);
            }

            if (courseRepository.count() == 0) {
                courseRepository.saveAll(readJson(objectMapper, dataDir.resolve("courses.json"), new TypeReference<List<Course>>() {}));
            }

            if (lessonRepository.count() == 0) {
                lessonRepository.saveAll(readJson(objectMapper, dataDir.resolve("lessons.json"), new TypeReference<List<Lesson>>() {}));
            }

            if (submissionRepository.count() == 0) {
                submissionRepository.saveAll(readJson(objectMapper, dataDir.resolve("submissions.json"), new TypeReference<List<Submission>>() {}));
            }
        };
    }

    private Path resolveDataDirectory(String configuredPath) {
        Path path = Path.of(configuredPath);
        if (java.nio.file.Files.isDirectory(path)) {
            return path;
        }
        Path parentPath = Path.of("..").resolve(configuredPath).normalize();
        return java.nio.file.Files.isDirectory(parentPath) ? parentPath : path;
    }

    private <T> List<T> readJson(ObjectMapper objectMapper, Path path, TypeReference<List<T>> type) throws IOException {
        if (!path.toFile().isFile()) {
            throw new IllegalStateException("Không tìm thấy file dữ liệu khởi tạo: " + path.toAbsolutePath());
        }
        return objectMapper.readValue(path.toFile(), type);
    }
}
