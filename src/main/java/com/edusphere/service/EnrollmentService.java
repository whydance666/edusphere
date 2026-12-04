package com.edusphere.service;

import com.edusphere.dto.CourseStudents;
import com.edusphere.dto.EnrolledCourse;
import com.edusphere.entity.Enrollment;

import java.util.List;

public interface EnrollmentService {
    Enrollment enroll(Long studentId, Long courseId);
    List<EnrolledCourse> getStudentCourses(Long studentId);
    CourseStudents getCourseStudents(Long teacherId, Long courseId);
}
