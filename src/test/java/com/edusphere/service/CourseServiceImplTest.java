package com.edusphere.service;

import com.edusphere.TestData;
import com.edusphere.dto.CourseForm;
import com.edusphere.entity.Course;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.exception.BusinessException;
import com.edusphere.repository.AssignmentRepository;
import com.edusphere.repository.CourseRepository;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.LessonProgressRepository;
import com.edusphere.repository.LessonRepository;
import com.edusphere.repository.SubmissionRepository;
import com.edusphere.repository.UserRepository;
import com.edusphere.service.impl.CourseServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock CourseRepository courseRepository;
    @Mock EnrollmentRepository enrollmentRepository;
    @Mock LessonRepository lessonRepository;
    @Mock AssignmentRepository assignmentRepository;
    @Mock SubmissionRepository submissionRepository;
    @Mock LessonProgressRepository lessonProgressRepository;
    @Mock UserRepository userRepository;

    private CourseServiceImpl service;
    private User teacher;
    private User otherTeacher;

    @BeforeEach
    void setUp() {
        teacher = TestData.user(1L, Role.TEACHER);
        otherTeacher = TestData.user(2L, Role.TEACHER);
        // Реальная политика доступа: проверяем настоящую логику владельца курса
        AccessPolicy accessPolicy = new AccessPolicy(userRepository, enrollmentRepository);
        service = new CourseServiceImpl(courseRepository, enrollmentRepository, lessonRepository,
                assignmentRepository, submissionRepository, lessonProgressRepository, userRepository, accessPolicy);
    }

    private CourseForm form() {
        CourseForm form = new CourseForm();
        form.setTitle("Java");
        form.setDescription("Курс по Java");
        form.setCategory("Программирование");
        return form;
    }

    @Test
    void create_makesUnpublishedCourseOwnedByTeacher() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));

        Course course = service.create(1L, form());

        assertFalse(course.isPublished());
        assertSame(teacher, course.getTeacher());
        assertEquals("Java", course.getTitle());
    }

    @Test
    void create_byStudent_isDenied() {
        when(userRepository.findById(5L)).thenReturn(Optional.of(TestData.user(5L, Role.STUDENT)));

        assertThrows(AccessDeniedException.class, () -> service.create(5L, form()));
        verify(courseRepository, never()).save(any(Course.class));
    }

    @Test
    void publish_courseWithoutLessons_isRejected() {
        Course course = TestData.course(10L, teacher);
        when(courseRepository.findWithTeacherById(10L)).thenReturn(Optional.of(course));

        assertThrows(BusinessException.class, () -> service.publish(1L, 10L));
        assertFalse(course.isPublished());
    }

    @Test
    void publish_courseWithLesson_becomesPublished() {
        Course course = TestData.course(10L, teacher);
        course.addLesson("Урок", "Текст");
        when(courseRepository.findWithTeacherById(10L)).thenReturn(Optional.of(course));

        service.publish(1L, 10L);

        assertTrue(course.isPublished());
    }

    @Test
    void update_byAnotherTeacher_isDenied() {
        Course course = TestData.course(10L, teacher);
        when(courseRepository.findWithTeacherById(10L)).thenReturn(Optional.of(course));

        assertThrows(AccessDeniedException.class, () -> service.update(2L, 10L, form()));
        assertEquals("Курс 10", course.getTitle());
    }

    @Test
    void deleteByTeacher_publishedCourse_isRejected() {
        Course course = TestData.publishedCourse(10L, teacher);
        when(courseRepository.findWithTeacherById(10L)).thenReturn(Optional.of(course));

        assertThrows(BusinessException.class, () -> service.deleteByTeacher(1L, 10L));
        verify(courseRepository, never()).deleteById(anyLong());
    }

    @Test
    void deleteByTeacher_draftCourse_removesDependenciesThenCourse() {
        Course course = TestData.course(10L, teacher);
        when(courseRepository.findWithTeacherById(10L)).thenReturn(Optional.of(course));

        service.deleteByTeacher(1L, 10L);

        verify(submissionRepository).deleteByCourseId(10L);
        verify(lessonProgressRepository).deleteByCourseId(10L);
        verify(enrollmentRepository).deleteByCourseId(10L);
        verify(courseRepository).deleteById(10L);
    }
}
