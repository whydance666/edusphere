package com.edusphere.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/** Прогресс студента по уроку (сущность-связка). */
@Entity
@Table(name = "lesson_progress",
        uniqueConstraints = @UniqueConstraint(name = "uk_progress_student_lesson", columnNames = {"student_id", "lesson_id"}),
        indexes = @Index(name = "idx_progress_lesson", columnList = "lesson_id"))
public class LessonProgress extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected LessonProgress() { }

    public LessonProgress(User student, Lesson lesson) {
        this.student = student;
        this.lesson = lesson;
    }

    /** Повторная отметка не меняет дату первого завершения. */
    public void markCompleted() {
        if (!completed) {
            this.completed = true;
            this.completedAt = LocalDateTime.now();
        }
    }

    public User getStudent() { return student; }
    public Lesson getLesson() { return lesson; }
    public boolean isCompleted() { return completed; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}
