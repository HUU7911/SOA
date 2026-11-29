package com.example.course_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity Submission - Bài nộp của học viên (Hệ thống A - Academic LMS).
 *
 * BUỔI 5 - Resource Ownership (ABAC / BOLA Prevention):
 * - studentUsername: Xác định ai là chủ sở hữu bài nộp
 * - courseId: Liên kết với khóa học để kiểm tra quyền giảng viên
 * - submissionCode: Mã bài nộp (VD: SUB1001) dùng trong URL
 *
 * Quy tắc bảo mật:
 * - STUDENT chỉ xem được bài nộp của CHÍNH MÌNH
 * - INSTRUCTOR chỉ chấm điểm bài nộp của lớp MÌNH PHỤ TRÁCH
 * - Thay đổi submissionCode trên URL để xem bài người khác = IDOR/BOLA attack
 */
@Entity
@Table(name = "submissions")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "submission_code", unique = true, nullable = false, length = 20)
    private String submissionCode; // VD: SUB1001, SUB1002

    @Column(name = "student_username", nullable = false, length = 50)
    private String studentUsername; // Chủ sở hữu bài nộp

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "assignment_title", nullable = false, length = 200)
    private String assignmentTitle;

    @Column(length = 5000)
    private String content; // Nội dung bài làm

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    // ===== PHẦN CHẤM ĐIỂM (chỉ INSTRUCTOR được phép) =====
    @Column
    private Double grade; // Điểm số (null nếu chưa chấm)

    @Column(name = "graded_by", length = 50)
    private String gradedBy; // Username giảng viên chấm điểm

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

    // ===== LIFECYCLE =====
    @PrePersist
    protected void onCreate() {
        if (this.submittedAt == null) {
            this.submittedAt = LocalDateTime.now();
        }
    }

    // ===== CONSTRUCTORS =====

    public Submission() {
    }

    public Submission(String submissionCode, String studentUsername, Long courseId,
                      String assignmentTitle, String content) {
        this.submissionCode = submissionCode;
        this.studentUsername = studentUsername;
        this.courseId = courseId;
        this.assignmentTitle = assignmentTitle;
        this.content = content;
    }

    // ===== GETTERS & SETTERS =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSubmissionCode() {
        return submissionCode;
    }

    public void setSubmissionCode(String submissionCode) {
        this.submissionCode = submissionCode;
    }

    public String getStudentUsername() {
        return studentUsername;
    }

    public void setStudentUsername(String studentUsername) {
        this.studentUsername = studentUsername;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public void setAssignmentTitle(String assignmentTitle) {
        this.assignmentTitle = assignmentTitle;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Double getGrade() {
        return grade;
    }

    public void setGrade(Double grade) {
        this.grade = grade;
    }

    public String getGradedBy() {
        return gradedBy;
    }

    public void setGradedBy(String gradedBy) {
        this.gradedBy = gradedBy;
    }

    public LocalDateTime getGradedAt() {
        return gradedAt;
    }

    public void setGradedAt(LocalDateTime gradedAt) {
        this.gradedAt = gradedAt;
    }
}
