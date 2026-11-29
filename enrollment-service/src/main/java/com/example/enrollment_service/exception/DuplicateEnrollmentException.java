package com.example.enrollment_service.exception;

/**
 * BÀI 6 - Exception khi sinh viên đăng ký trùng khóa học.
 *
 * HTTP Status: 409 Conflict
 */
public class DuplicateEnrollmentException extends RuntimeException {
    public DuplicateEnrollmentException(String message) {
        super(message);
    }
}

