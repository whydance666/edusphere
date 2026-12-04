package com.edusphere.dto;

import com.edusphere.entity.Assignment;
import com.edusphere.entity.Course;
import com.edusphere.entity.Lesson;
import lombok.Value;

import java.util.List;
import java.util.Set;

@Value
public class CourseDetails {
    Course course;
    List<Lesson> lessons;
    List<Assignment> assignments;
    long studentCount;
    boolean student;
    boolean enrolled;
    boolean owner;
    boolean admin;
    boolean canViewMaterials;
    Set<Long> completedLessonIds;
    int progressPercent;
    Long nextLessonId;
}
