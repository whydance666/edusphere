package com.edusphere.dto;

import com.edusphere.entity.User;
import lombok.Value;

import java.time.LocalDateTime;

@Value
public class StudentRow {
    User student;
    LocalDateTime enrolledAt;
    long completedLessons;
    int percent;
}
