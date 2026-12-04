package com.edusphere.service;

import com.edusphere.dto.PlatformStats;
import com.edusphere.enums.Role;
import com.edusphere.repository.AssignmentRepository;
import com.edusphere.repository.CourseRepository;
import com.edusphere.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Простая агрегация счётчиков; отдельный интерфейс здесь не нужен (единственная реализация). */
@Service
@Transactional(readOnly = true)
public class StatisticsService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;

    public StatisticsService(UserRepository userRepository, CourseRepository courseRepository,
                             AssignmentRepository assignmentRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public PlatformStats getPlatformStats() {
        return new PlatformStats(userRepository.count(),
                userRepository.countByRole(Role.STUDENT), userRepository.countByRole(Role.TEACHER),
                userRepository.countByRole(Role.ADMIN),
                courseRepository.count(), courseRepository.countByPublishedTrue(), assignmentRepository.count());
    }
}
