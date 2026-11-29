package com.example.course_service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO cho request chấm điểm bài nộp.
 *
 * Giảng viên gửi JSON:
 * {
 *   "grade": 8.5
 * }
 */
public class GradeRequest {

    @NotNull(message = "Điểm không được để trống")
    @Min(value = 0, message = "Điểm tối thiểu là 0")
    @Max(value = 10, message = "Điểm tối đa là 10")
    private Double grade;

    public GradeRequest() {
    }

    public GradeRequest(Double grade) {
        this.grade = grade;
    }

    public Double getGrade() {
        return grade;
    }

    public void setGrade(Double grade) {
        this.grade = grade;
    }
}
