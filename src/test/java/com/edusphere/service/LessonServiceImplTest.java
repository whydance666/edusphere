package com.edusphere.service;

import com.edusphere.TestData;
import com.edusphere.dto.LessonForm;
import com.edusphere.entity.Course;
import com.edusphere.entity.Lesson;
import com.edusphere.entity.LessonProgress;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.repository.CourseRepository;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.LessonProgressRepository;
import com.edusphere.repository.LessonRepository;
import com.edusphere.repository.UserRepository;
import com.edusphere.service.impl.LessonServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LessonServiceImplTest {

    @Mock LessonRepository lessonRepository;
    @Mock CourseRepository courseRepository;
    @Mock LessonProgressRepository lessonProgressRepository;
    @Mock UserRepository userRepository;
    @Mock EnrollmentRepository enrollmentRepository;

    private LessonServiceImpl service;
    private User teacher;
    private User student;
    private Course course;

    @BeforeEach
    void setUp() {
        AccessPolicy accessPolicy = new AccessPolicy(userRepository, enrollmentRepository);
        service = new LessonServiceImpl(lessonRepository, courseRepository, lessonProgressRepository, accessPolicy);
        teacher = TestData.user(1L, Role.TEACHER);
        student = TestData.user(5L, Role.STUDENT);
        course = TestData.course(10L, teacher);
    }

    private LessonForm form(String title) {
        LessonForm form = new LessonForm();
        form.setTitle(title);
        form.setContent("Содержание урока");
        return form;
    }

    @Test
    void create_byOwner_assignsSequentialOrderIndex() {
        when(courseRepository.findWithTeacherById(10L)).thenReturn(Optional.of(course));
        when(lessonRepository.save(any(Lesson.class))).thenAnswer(inv -> inv.getArgument(0));

        Lesson first = service.create(1L, 10L, form("Первый"));
        Lesson second = service.create(1L, 10L, form("Второй"));

        assertEquals(1, first.getOrderIndex());
        assertEquals(2, second.getOrderIndex());
        assertEquals(2, course.getLessons().size());
    }

    @Test
    void create_byAnotherTeacher_isDenied() {
        when(courseRepository.findWithTeacherById(10L)).thenReturn(Optional.of(course));

        assertThrows(AccessDeniedException.class, () -> service.create(2L, 10L, form("Чужой урок")));
        verify(lessonRepository, never()).save(any(Lesson.class));
    }

    @Test
    void markCompleted_studentNotEnrolled_isDenied() {
        Lesson lesson = TestData.withId(course.addLesson("Урок", "Текст"), 20L);
        when(userRepository.findById(5L)).thenReturn(Optional.of(student));
        when(lessonRepository.findDetailedById(20L)).thenReturn(Optional.of(lesson));
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 10L)).thenReturn(false);

        assertThrows(AccessDeniedException.class, () -> service.markCompleted(5L, 10L, 20L));
        verify(lessonProgressRepository, never()).save(any(LessonProgress.class));
    }

    @Test
    void markCompleted_enrolledStudent_savesCompletedProgress() {
        Lesson lesson = TestData.withId(course.addLesson("Урок", "Текст"), 20L);
        when(userRepository.findById(5L)).thenReturn(Optional.of(student));
        when(lessonRepository.findDetailedById(20L)).thenReturn(Optional.of(lesson));
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 10L)).thenReturn(true);
        when(lessonProgressRepository.findByStudentIdAndLessonId(5L, 20L)).thenReturn(Optional.empty());

        service.markCompleted(5L, 10L, 20L);

        ArgumentCaptor<LessonProgress> captor = ArgumentCaptor.forClass(LessonProgress.class);
        verify(lessonProgressRepository).save(captor.capture());
        assertTrue(captor.getValue().isCompleted());
        assertEquals(false, captor.getValue().getCompletedAt() == null);
    }
}
