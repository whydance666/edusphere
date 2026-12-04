package com.edusphere.service;

import com.edusphere.dto.LessonForm;
import com.edusphere.dto.LessonView;
import com.edusphere.entity.Lesson;

public interface LessonService {
    Lesson create(Long teacherId, Long courseId, LessonForm form);
    Lesson getForEdit(Long teacherId, Long lessonId);
    Lesson update(Long teacherId, Long lessonId, LessonForm form);
    Lesson move(Long teacherId, Long lessonId, boolean up);
    LessonView getLessonView(Long userId, Long courseId, Long lessonId);
    void markCompleted(Long studentId, Long courseId, Long lessonId);
}
