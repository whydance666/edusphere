package com.edusphere.service;

import com.edusphere.TestData;
import com.edusphere.entity.Course;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/** Ограничение доступа по ролям на уровне бизнес-логики. */
@ExtendWith(MockitoExtension.class)
class AccessPolicyTest {

    @Mock UserRepository userRepository;
    @Mock EnrollmentRepository enrollmentRepository;

    private AccessPolicy policy;
    private Course course;

    @BeforeEach
    void setUp() {
        policy = new AccessPolicy(userRepository, enrollmentRepository);
        course = TestData.course(10L, TestData.user(1L, Role.TEACHER));
    }

    private void login(User user) {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
    }

    @Test
    void owner_teacherHasAccess() {
        login(TestData.user(1L, Role.TEACHER));
        assertDoesNotThrow(() -> policy.requireMaterialsAccess(1L, course));
    }

    @Test
    void anotherTeacher_isDenied() {
        login(TestData.user(2L, Role.TEACHER));
        assertThrows(AccessDeniedException.class, () -> policy.requireMaterialsAccess(2L, course));
    }

    @Test
    void enrolledStudent_hasAccess() {
        login(TestData.user(5L, Role.STUDENT));
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 10L)).thenReturn(true);
        assertDoesNotThrow(() -> policy.requireMaterialsAccess(5L, course));
    }

    @Test
    void notEnrolledStudent_isDenied() {
        login(TestData.user(5L, Role.STUDENT));
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 10L)).thenReturn(false);
        assertThrows(AccessDeniedException.class, () -> policy.requireMaterialsAccess(5L, course));
    }

    @Test
    void admin_hasExtendedAccess() {
        login(TestData.user(9L, Role.ADMIN));
        assertDoesNotThrow(() -> policy.requireMaterialsAccess(9L, course));
    }

    @Test
    void requireRole_wrongRole_isDenied() {
        login(TestData.user(5L, Role.STUDENT));
        assertThrows(AccessDeniedException.class, () -> policy.requireRole(5L, Role.TEACHER));
    }

    @Test
    void requireRole_blockedUser_isDenied() {
        User blocked = TestData.user(7L, Role.STUDENT);
        blocked.block();
        login(blocked);
        assertThrows(AccessDeniedException.class, () -> policy.requireRole(7L, Role.STUDENT));
    }
}
