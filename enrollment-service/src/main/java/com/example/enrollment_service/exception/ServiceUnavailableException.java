package com.example.enrollment_service.exception;

/**
 * Exception khi service bên ngoài không khả dụng (HTTP 503).
 *
 * BÀI 5 - Test C:
 * Khi Course Service tắt, Enrollment Service phải trả lỗi có kiểm soát:
 * {
 *   "status": 503,
 *   "message": "Course Service tạm thời không khả dụng"
 * }
 *
 * KHÔNG để exception stack trace xuất hiện trực tiếp cho client!
 */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String message) {
        super(message);
    }
}
