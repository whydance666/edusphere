package com.edusphere.dto;

import com.edusphere.entity.Course;
import com.edusphere.entity.Lesson;
import lombok.Value;

import java.util.List;
import java.util.Set;

@Value
public class LessonView {
    Course course;
    Lesson lesson;
    List<Lesson> lessons;
    Lesson previous;
    Lesson next;
    Set<Long> completedLessonIds;
    boolean student;

    public boolean isCompleted() {
        return completedLessonIds.contains(lesson.getId());
    }
}
