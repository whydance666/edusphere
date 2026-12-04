package com.edusphere.entity;

import com.edusphere.enums.Role;
import com.edusphere.exception.BusinessException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "courses", indexes = {
        @Index(name = "idx_courses_published", columnList = "published"),
        @Index(name = "idx_courses_category", columnList = "category"),
        @Index(name = "idx_courses_teacher", columnList = "teacher_id")})
public class Course extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false)
    private boolean published;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    /** Уроки и задания — часть курса (композиция): живут и удаляются вместе с ним. */
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    private List<Lesson> lessons = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<Assignment> assignments = new ArrayList<>();

    protected Course() { }

    public Course(String title, String description, String category, User teacher) {
        Objects.requireNonNull(teacher, "Преподаватель обязателен");
        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessException("Курс может создать только преподаватель");
        }
        this.title = requireText(title, "Название", 150);
        this.description = requireText(description, "Описание", 4000);
        this.category = requireText(category, "Категория", 80);
        this.teacher = teacher;
        this.published = false;
    }

    public void update(String title, String description, String category) {
        this.title = requireText(title, "Название", 150);
        this.description = requireText(description, "Описание", 4000);
        this.category = requireText(category, "Категория", 80);
    }

    public void publish() {
        if (lessons.isEmpty()) {
            throw new BusinessException("Нельзя опубликовать курс без уроков — добавьте хотя бы один урок");
        }
        this.published = true;
    }

    public void unpublish() { this.published = false; }

    /** Фабричный метод: порядковый номер урока вычисляется самим курсом. */
    public Lesson addLesson(String title, String content) {
        int next = lessons.stream().mapToInt(Lesson::getOrderIndex).max().orElse(0) + 1;
        Lesson lesson = new Lesson(this, title, content, next);
        lessons.add(lesson);
        return lesson;
    }

    public Assignment addAssignment(String title, String description, int maxScore, LocalDateTime deadline) {
        Assignment assignment = new Assignment(this, title, description, maxScore, deadline);
        assignments.add(assignment);
        return assignment;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public boolean isPublished() { return published; }
    public User getTeacher() { return teacher; }
    public List<Lesson> getLessons() { return Collections.unmodifiableList(lessons); }
    public List<Assignment> getAssignments() { return Collections.unmodifiableList(assignments); }
}
