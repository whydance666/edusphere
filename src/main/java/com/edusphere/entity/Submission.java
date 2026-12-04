package com.edusphere.entity;

import com.edusphere.enums.SubmissionStatus;
import com.edusphere.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/**
 * Работа студента. ИНКАПСУЛЯЦИЯ: оценку и статус можно изменить только методами,
 * которые проверяют допустимые переходы (студент не может поставить себе оценку).
 */
@Entity
@Table(name = "submissions",
        uniqueConstraints = @UniqueConstraint(name = "uk_submission_student_assignment", columnNames = {"student_id", "assignment_id"}),
        indexes = @Index(name = "idx_submissions_status", columnList = "status"))
public class Submission extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @Column(columnDefinition = "TEXT")
    private String answer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubmissionStatus status = SubmissionStatus.NOT_SUBMITTED;

    private Integer score;

    @Column(name = "teacher_comment", columnDefinition = "TEXT")
    private String teacherComment;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    protected Submission() { }

    public Submission(User student, Assignment assignment) {
        this.student = student;
        this.assignment = assignment;
    }

    /** Студент сдаёт или редактирует работу — только до начала проверки. */
    public void submit(String answer) {
        if (!canBeEditedByStudent()) {
            throw new BusinessException("Работа уже проверяется или оценена — изменить её нельзя");
        }
        this.answer = requireText(answer, "Ответ", 10000);
        this.status = SubmissionStatus.SUBMITTED;
        this.submittedAt = LocalDateTime.now();
        this.teacherComment = null;
        this.score = null;
        this.reviewedAt = null;
    }

    public boolean canBeEditedByStudent() {
        return status == SubmissionStatus.NOT_SUBMITTED || status == SubmissionStatus.SUBMITTED;
    }

    public void startReview() {
        if (status != SubmissionStatus.SUBMITTED) {
            throw new BusinessException("На проверку можно взять только сданную работу");
        }
        this.status = SubmissionStatus.UNDER_REVIEW;
    }

    public void grade(int score, String comment) {
        if (status == SubmissionStatus.NOT_SUBMITTED) {
            throw new BusinessException("Нельзя оценить работу, которая не сдана");
        }
        int max = assignment.getMaxScore();
        if (score < 0 || score > max) {
            throw new BusinessException("Оценка должна быть в диапазоне от 0 до " + max);
        }
        this.score = score;
        this.teacherComment = comment;
        this.status = SubmissionStatus.GRADED;
        this.reviewedAt = LocalDateTime.now();
    }

    /** Возврат на доработку: студент снова может редактировать ответ. */
    public void returnForRevision(String comment) {
        if (status == SubmissionStatus.NOT_SUBMITTED) {
            throw new BusinessException("Нельзя вернуть работу, которая не сдана");
        }
        if (comment == null || comment.isBlank()) {
            throw new BusinessException("Укажите, что нужно доработать");
        }
        this.status = SubmissionStatus.NOT_SUBMITTED;
        this.teacherComment = comment.trim();
        this.score = null;
        this.reviewedAt = LocalDateTime.now();
    }

    public boolean isReturnedForRevision() {
        return status == SubmissionStatus.NOT_SUBMITTED && teacherComment != null && !teacherComment.isBlank();
    }

    public User getStudent() { return student; }
    public Assignment getAssignment() { return assignment; }
    public String getAnswer() { return answer; }
    public SubmissionStatus getStatus() { return status; }
    public Integer getScore() { return score; }
    public String getTeacherComment() { return teacherComment; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
}
