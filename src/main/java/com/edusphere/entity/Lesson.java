package com.edusphere.entity;

import com.edusphere.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "lessons", indexes = @Index(name = "idx_lessons_course_order", columnList = "course_id, order_index"))
public class Lesson extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    protected Lesson() { }

    /** Конструктор виден только в пакете: уроки создаются через Course.addLesson(). */
    Lesson(Course course, String title, String content, int orderIndex) {
        this.course = course;
        this.title = requireText(title, "Название", 150);
        this.content = requireText(content, "Содержание", 15000);
        this.orderIndex = orderIndex;
    }

    public void update(String title, String content) {
        this.title = requireText(title, "Название", 150);
        this.content = requireText(content, "Содержание", 15000);
    }

    public void changeOrder(int newIndex) {
        if (newIndex < 1) {
            throw new BusinessException("Порядковый номер урока должен быть положительным");
        }
        this.orderIndex = newIndex;
    }

    public String getTitle() { return title; }
    public String getContent() { return content; }
    public int getOrderIndex() { return orderIndex; }
    public Course getCourse() { return course; }
}
