package com.example.course_service.exception;

/**
 * Exception khi người dùng không có quyền truy cập tài nguyên (HTTP 403 Forbidden).
 *
 * BUỔI 5 - Phân biệt 401 vs 403:
 * - 401 Unauthorized: Chưa xác thực (không có token hoặc token không hợp lệ)
 * - 403 Forbidden: Đã xác thực nhưng KHÔNG CÓ QUYỀN truy cập tài nguyên này
 *
 * Sử dụng trong các tình huống ABAC/BOLA:
 * - Student xem bài nộp của student khác → 403
 * - Instructor chấm điểm lớp không phụ trách → 403
 * - Instructor sửa khóa học của đồng nghiệp → 403
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
