package com.edusphere.service;

import com.edusphere.entity.Course;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

/**
 * Единое место бизнес-проверок доступа (роль, владелец курса, запись на курс).
 * Сервисы вызывают его, поэтому защита не зависит от того, что пришло из браузера.
 */
@Component
public class AccessPolicy {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AccessPolicy(UserRepository userRepository, EnrollmentRepository enrollmentRepository) {
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new AccessDeniedException("Пользователь не найден"));
    }

    public User requireRole(Long userId, Role role) {
        User user = requireUser(userId);
        if (user.getRole() != role) {
            throw new AccessDeniedException("Недостаточно прав для выполнения операции");
        }
        if (!user.isEnabled()) {
            throw new AccessDeniedException("Учётная запись заблокирована");
        }
        return user;
    }

    /** Преподаватель управляет только собственными курсами. */
    public void requireOwner(Course course, Long teacherId) {
        if (teacherId == null || !course.getTeacher().getId().equals(teacherId)) {
            throw new AccessDeniedException("Вы можете управлять только собственными курсами");
        }
    }

    public void requireEnrolled(Long studentId, Long courseId) {
        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new AccessDeniedException("Доступно только студентам, записанным на курс");
        }
    }

    /** Материалы курса: администратор, преподаватель-владелец или записанный студент. */
    public void requireMaterialsAccess(Long userId, Course course) {
        User user = requireUser(userId);
        switch (user.getRole()) {
            case ADMIN -> { /* расширенные права */ }
            case TEACHER -> requireOwner(course, userId);
            case STUDENT -> requireEnrolled(userId, course.getId());
        }
    }
}
