package com.edusphere.service;

import com.edusphere.dto.EnrolledCourse;
import com.edusphere.dto.StudentDashboard;
import com.edusphere.dto.TeacherDashboard;
import com.edusphere.entity.Submission;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.enums.SubmissionStatus;
import com.edusphere.repository.AssignmentRepository;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Собирает данные для кабинетов студента и преподавателя. */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final AccessPolicy accessPolicy;
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final SubmissionRepository submissionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssignmentRepository assignmentRepository;

    public DashboardService(AccessPolicy accessPolicy, EnrollmentService enrollmentService,
                            CourseService courseService, SubmissionRepository submissionRepository,
                            EnrollmentRepository enrollmentRepository, AssignmentRepository assignmentRepository) {
        this.accessPolicy = accessPolicy;
        this.enrollmentService = enrollmentService;
        this.courseService = courseService;
        this.submissionRepository = submissionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public StudentDashboard studentDashboard(Long studentId) {
        User user = accessPolicy.requireRole(studentId, Role.STUDENT);
        List<EnrolledCourse> courses = enrollmentService.getStudentCourses(studentId);
        int totalLessons = courses.stream().mapToInt(EnrolledCourse::getTotalLessons).sum();
        int completed = courses.stream().mapToInt(EnrolledCourse::getCompletedLessons).sum();
        int percent = totalLessons == 0 ? 0 : completed * 100 / totalLessons;

        List<Submission> submissions = submissionRepository.findByStudentWithAssignment(studentId);
        long graded = submissions.stream().filter(s -> s.getStatus() == SubmissionStatus.GRADED).count();
        long submitted = submissions.stream().filter(s -> s.getStatus() != SubmissionStatus.NOT_SUBMITTED).count();
        List<Submission> recent = submissions.stream().limit(5).toList();
        return new StudentDashboard(user, courses, totalLessons, completed, percent, submitted, graded, recent);
    }

    public TeacherDashboard teacherDashboard(Long teacherId) {
        User teacher = accessPolicy.requireRole(teacherId, Role.TEACHER);
        return new TeacherDashboard(teacher, courseService.getTeacherCards(teacherId),
                enrollmentRepository.countByTeacherId(teacherId),
                assignmentRepository.countByTeacherId(teacherId),
                submissionRepository.countByTeacherIdAndStatuses(teacherId, SubmissionStatus.AWAITING_REVIEW));
    }
}
