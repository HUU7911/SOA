package com.example.enrollment_service.exception;

/**
 * Exception khi không tìm thấy resource (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
