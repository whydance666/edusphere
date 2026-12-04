package com.edusphere.entity;

import com.edusphere.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "assignments", indexes = @Index(name = "idx_assignments_course", columnList = "course_id"))
public class Assignment extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "max_score", nullable = false)
    private int maxScore;

    @Column(name = "deadline")
    private LocalDateTime deadline;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    protected Assignment() { }

    /** Создаётся через Course.addAssignment(). */
    Assignment(Course course, String title, String description, int maxScore, LocalDateTime deadline) {
        if (maxScore < 1 || maxScore > 1000) {
            throw new BusinessException("Максимальная оценка должна быть от 1 до 1000");
        }
        this.course = course;
        this.title = requireText(title, "Название", 150);
        this.description = requireText(description, "Описание", 5000);
        this.maxScore = maxScore;
        this.deadline = deadline;
    }

    public boolean isOverdue() {
        return deadline != null && deadline.isBefore(LocalDateTime.now());
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getMaxScore() { return maxScore; }
    public LocalDateTime getDeadline() { return deadline; }
    public Course getCourse() { return course; }
}
