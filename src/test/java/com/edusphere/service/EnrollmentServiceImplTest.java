package com.edusphere.service;

import com.edusphere.TestData;
import com.edusphere.entity.Course;
import com.edusphere.entity.Enrollment;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.exception.BusinessException;
import com.edusphere.repository.CourseRepository;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.LessonProgressRepository;
import com.edusphere.repository.LessonRepository;
import com.edusphere.service.impl.EnrollmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock EnrollmentRepository enrollmentRepository;
    @Mock CourseRepository courseRepository;
    @Mock LessonRepository lessonRepository;
    @Mock LessonProgressRepository lessonProgressRepository;
    @Mock AccessPolicy accessPolicy;

    private EnrollmentServiceImpl service;
    private User teacher;
    private User student;

    @BeforeEach
    void setUp() {
        service = new EnrollmentServiceImpl(enrollmentRepository, courseRepository, lessonRepository,
                lessonProgressRepository, accessPolicy);
        teacher = TestData.user(1L, Role.TEACHER);
        student = TestData.user(5L, Role.STUDENT);
    }

    @Test
    void enroll_publishedCourse_savesEnrollmentWithDate() {
        Course course = TestData.publishedCourse(10L, teacher);
        when(accessPolicy.requireRole(5L, Role.STUDENT)).thenReturn(student);
        when(courseRepository.findWithTeacherById(10L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 10L)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));

        Enrollment enrollment = service.enroll(5L, 10L);

        assertSame(student, enrollment.getStudent());
        assertSame(course, enrollment.getCourse());
        assertEquals(false, enrollment.getEnrolledAt() == null);   // дата записи сохраняется
    }

    @Test
    void enroll_twice_isRejected() {
        Course course = TestData.publishedCourse(10L, teacher);
        when(accessPolicy.requireRole(5L, Role.STUDENT)).thenReturn(student);
        when(courseRepository.findWithTeacherById(10L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 10L)).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.enroll(5L, 10L));
        assertEquals("Вы уже записаны на этот курс", ex.getMessage());
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void enroll_unpublishedCourse_isRejected() {
        Course draft = TestData.course(10L, teacher);
        when(accessPolicy.requireRole(5L, Role.STUDENT)).thenReturn(student);
        when(courseRepository.findWithTeacherById(10L)).thenReturn(Optional.of(draft));

        assertThrows(BusinessException.class, () -> service.enroll(5L, 10L));
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }
}
