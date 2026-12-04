package com.edusphere.dto;

import lombok.Value;

@Value
public class PlatformStats {
    long totalUsers;
    long students;
    long teachers;
    long admins;
    long courses;
    long publishedCourses;
    long assignments;
}
