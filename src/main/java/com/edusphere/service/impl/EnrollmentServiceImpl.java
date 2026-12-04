package com.edusphere.service.impl;

import com.edusphere.dto.CourseStudents;
import com.edusphere.dto.EnrolledCourse;
import com.edusphere.dto.StudentRow;
import com.edusphere.entity.Course;
import com.edusphere.entity.Enrollment;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.exception.BusinessException;
import com.edusphere.exception.ResourceNotFoundException;
import com.edusphere.repository.CourseRepository;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.IdCount;
import com.edusphere.repository.LessonProgressRepository;
import com.edusphere.repository.LessonRepository;
import com.edusphere.service.AccessPolicy;
import com.edusphere.service.EnrollmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final AccessPolicy accessPolicy;

    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository, CourseRepository courseRepository,
                                 LessonRepository lessonRepository, LessonProgressRepository lessonProgressRepository,
                                 AccessPolicy accessPolicy) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public Enrollment enroll(Long studentId, Long courseId) {
        User student = accessPolicy.requireRole(studentId, Role.STUDENT);
        Course course = courseRepository.findWithTeacherById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Курс не найден"));
        if (!course.isPublished()) {
            throw new BusinessException("Нельзя записаться на неопубликованный курс");
        }
        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new BusinessException("Вы уже записаны на этот курс");
        }
        return enrollmentRepository.save(new Enrollment(student, course));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrolledCourse> getStudentCourses(Long studentId) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentWithCourse(studentId);
        if (enrollments.isEmpty()) {
            return List.of();
        }
        List<Long> courseIds = enrollments.stream().map(e -> e.getCourse().getId()).toList();
        Map<Long, Long> totals = IdCount.toMap(lessonRepository.countByCourseIds(courseIds));
        Map<Long, Long> done = IdCount.toMap(lessonProgressRepository.countCompletedByCourse(studentId));
        return enrollments.stream().map(e -> {
            Long id = e.getCourse().getId();
            int total = totals.getOrDefault(id, 0L).intValue();
            int completed = Math.min(done.getOrDefault(id, 0L).intValue(), total);
            int percent = total == 0 ? 0 : completed * 100 / total;
            return new EnrolledCourse(e.getCourse(), total, completed, percent, e.getEnrolledAt());
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseStudents getCourseStudents(Long teacherId, Long courseId) {
        Course course = courseRepository.findWithTeacherById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Курс не найден"));
        accessPolicy.requireOwner(course, teacherId);
        long lessonCount = lessonRepository.countByCourseId(courseId);
        Map<Long, Long> done = IdCount.toMap(lessonProgressRepository.countCompletedByStudent(courseId));
        List<StudentRow> rows = enrollmentRepository.findByCourseWithStudent(courseId).stream().map(e -> {
            long completed = done.getOrDefault(e.getStudent().getId(), 0L);
            int percent = lessonCount == 0 ? 0 : (int) (Math.min(completed, lessonCount) * 100 / lessonCount);
            return new StudentRow(e.getStudent(), e.getEnrolledAt(), completed, percent);
        }).toList();
        return new CourseStudents(course, lessonCount, rows);
    }
}
