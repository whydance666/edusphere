package com.edusphere.entity;

import com.edusphere.enums.Role;
import com.edusphere.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/** Сущность-связка «студент — курс». Уникальность пары гарантируется и в БД, и в сервисе. */
@Entity
@Table(name = "enrollments",
        uniqueConstraints = @UniqueConstraint(name = "uk_enrollment_student_course", columnNames = {"student_id", "course_id"}),
        indexes = @Index(name = "idx_enrollments_course", columnList = "course_id"))
public class Enrollment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "enrolled_at", nullable = false)
    private LocalDateTime enrolledAt;

    protected Enrollment() { }

    public Enrollment(User student, Course course) {
        if (student.getRole() != Role.STUDENT) {
            throw new BusinessException("Записаться на курс может только студент");
        }
        if (!course.isPublished()) {
            throw new BusinessException("Нельзя записаться на неопубликованный курс");
        }
        this.student = student;
        this.course = course;
        this.enrolledAt = LocalDateTime.now();
    }

    public User getStudent() { return student; }
    public Course getCourse() { return course; }
    public LocalDateTime getEnrolledAt() { return enrolledAt; }
}
