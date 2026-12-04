package com.edusphere.service;

import com.edusphere.dto.CourseCard;
import com.edusphere.dto.CourseDetails;
import com.edusphere.dto.CourseForm;
import com.edusphere.entity.Course;

import java.util.List;

public interface CourseService {
    List<CourseCard> getPublishedCards(String query, String category);
    List<CourseCard> getPopularCards(int limit);
    List<String> getCategories();
    CourseDetails getDetails(Long courseId, Long viewerId);
    Course create(Long teacherId, CourseForm form);
    CourseForm getCourseForm(Long teacherId, Long courseId);
    Course update(Long teacherId, Long courseId, CourseForm form);
    void publish(Long teacherId, Long courseId);
    void unpublish(Long teacherId, Long courseId);
    void deleteByTeacher(Long teacherId, Long courseId);
    void deleteByAdmin(Long adminId, Long courseId);
    List<CourseCard> getTeacherCards(Long teacherId);
    List<CourseCard> getAllCards();
}
