package com.edusphere.dto;

import com.edusphere.entity.Course;
import lombok.Value;

import java.time.LocalDateTime;

@Value
public class EnrolledCourse {
    Course course;
    int totalLessons;
    int completedLessons;
    int percent;
    LocalDateTime enrolledAt;
}
