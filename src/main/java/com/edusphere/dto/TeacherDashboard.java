package com.edusphere.dto;

import com.edusphere.entity.User;
import lombok.Value;

import java.util.List;

@Value
public class TeacherDashboard {
    User teacher;
    List<CourseCard> courses;
    long totalEnrollments;
    long totalAssignments;
    long pendingReviews;
}
