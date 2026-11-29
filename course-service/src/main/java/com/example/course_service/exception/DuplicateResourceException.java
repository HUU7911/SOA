package com.example.course_service.exception;

/**
 * Exception khi dữ liệu bị trùng lặp (HTTP 409).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
