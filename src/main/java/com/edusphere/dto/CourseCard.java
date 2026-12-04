package com.edusphere.dto;

import lombok.Value;

import java.time.LocalDateTime;

/** Данные карточки курса для списков (счётчики посчитаны пакетными запросами). */
@Value
public class CourseCard {
    Long id;
    String title;
    String description;
    String category;
    String teacherName;
    boolean published;
    LocalDateTime createdAt;
    long studentCount;
    long lessonCount;
    long assignmentCount;
    long pendingCount;
}
