package com.example.course_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Xử lý ngoại lệ tập trung cho Course Service.
 *
 * BUỔI 5 - Bổ sung xử lý lỗi bảo mật:
 * - 401 Unauthorized: Xử lý ở SecurityConfig (AuthenticationEntryPoint)
 * - 403 Forbidden: Xử lý ở đây (ForbiddenException) + SecurityConfig (AccessDeniedHandler)
 * - 404 Not Found: Che giấu tài nguyên nhạy cảm (trả 404 thay vì 403 trong một số trường hợp)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404 - Không tìm thấy dữ liệu
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // 409 - Dữ liệu bị trùng lặp
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateResource(DuplicateResourceException ex) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * 403 Forbidden - Không có quyền truy cập (BUỔI 5 - ABAC/BOLA).
     *
     * Được throw khi:
     * - Student xem bài nộp của student khác
     * - Instructor chấm điểm lớp không phụ trách
     * - Instructor sửa khóa học của đồng nghiệp
     * - Student chưa ghi danh xem bài học trả phí
     */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Map<String, Object>> handleForbidden(ForbiddenException ex) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    /**
     * 401 Unauthorized - Lỗi xác thực (BUỔI 5).
     *
     * Xử lý RuntimeException từ AuthService khi sai username/password.
     * Lưu ý: 401 từ JWT không hợp lệ được xử lý ở SecurityConfig.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        // Kiểm tra xem có phải lỗi đăng nhập không
        if (ex.getMessage() != null && ex.getMessage().contains("không chính xác")) {
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
        if (ex.getMessage() != null && ex.getMessage().contains("vô hiệu hóa")) {
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
        // Các RuntimeException khác → 500
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Đã xảy ra lỗi hệ thống: " + ex.getMessage());
    }

    // 400 - Dữ liệu validation không hợp lệ
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }

        Map<String, Object> body = new HashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation Failed");
        body.put("message", "Dữ liệu đầu vào không hợp lệ");
        body.put("fieldErrors", fieldErrors);
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // 500 - Lỗi hệ thống ngoài ý muốn
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Đã xảy ra lỗi hệ thống: " + ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.status(status).body(body);
    }
}
