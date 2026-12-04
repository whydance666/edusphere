package com.edusphere.dto;

import com.edusphere.entity.Course;
import lombok.Value;

import java.util.List;

@Value
public class CourseStudents {
    Course course;
    long lessonCount;
    List<StudentRow> students;
}
