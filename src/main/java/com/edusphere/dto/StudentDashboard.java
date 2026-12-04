package com.edusphere.dto;

import com.edusphere.entity.Submission;
import com.edusphere.entity.User;
import lombok.Value;

import java.util.List;

@Value
public class StudentDashboard {
    User user;
    List<EnrolledCourse> courses;
    int totalLessons;
    int completedLessons;
    int overallPercent;
    long submittedCount;
    long gradedCount;
    List<Submission> recentSubmissions;
}
