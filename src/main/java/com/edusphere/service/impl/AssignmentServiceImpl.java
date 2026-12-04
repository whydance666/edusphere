package com.edusphere.service.impl;

import com.edusphere.dto.AssignmentDetails;
import com.edusphere.dto.AssignmentForm;
import com.edusphere.dto.AssignmentRow;
import com.edusphere.entity.Assignment;
import com.edusphere.entity.Course;
import com.edusphere.entity.Enrollment;
import com.edusphere.entity.Submission;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.enums.SubmissionStatus;
import com.edusphere.exception.ResourceNotFoundException;
import com.edusphere.repository.AssignmentRepository;
import com.edusphere.repository.CourseRepository;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.IdCount;
import com.edusphere.repository.SubmissionRepository;
import com.edusphere.service.AccessPolicy;
import com.edusphere.service.AssignmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;
    private final AccessPolicy accessPolicy;

    public AssignmentServiceImpl(AssignmentRepository assignmentRepository, CourseRepository courseRepository,
                                 EnrollmentRepository enrollmentRepository, SubmissionRepository submissionRepository,
                                 AccessPolicy accessPolicy) {
        this.assignmentRepository = assignmentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.submissionRepository = submissionRepository;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public Assignment create(Long teacherId, Long courseId, AssignmentForm form) {
        Course course = findCourse(courseId);
        accessPolicy.requireOwner(course, teacherId);
        Assignment assignment = course.addAssignment(form.getTitle(), form.getDescription(),
                form.getMaxScore(), form.getDeadline());
        return assignmentRepository.save(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public Course getCourseForAssignments(Long userId, Long courseId) {
        Course course = findCourse(courseId);
        accessPolicy.requireMaterialsAccess(userId, course);
        return course;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentRow> getCourseAssignments(Long userId, Long courseId) {
        Course course = findCourse(courseId);
        accessPolicy.requireMaterialsAccess(userId, course);
        User user = accessPolicy.requireUser(userId);
        List<Assignment> assignments = assignmentRepository.findByCourseIdOrderByCreatedAtAsc(courseId);
        return buildRows(assignments, user);
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentDetails getDetails(Long userId, Long assignmentId) {
        Assignment assignment = assignmentRepository.findWithCourseById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Задание не найдено"));
        Course course = assignment.getCourse();
        accessPolicy.requireMaterialsAccess(userId, course);
        User user = accessPolicy.requireUser(userId);

        boolean student = user.getRole() == Role.STUDENT;
        boolean owner = user.getRole() == Role.TEACHER && course.getTeacher().getId().equals(userId);
        Submission submission = student
                ? submissionRepository.findByStudentIdAndAssignmentId(userId, assignmentId).orElse(null)
                : null;
        boolean canSubmit = student && (submission == null || submission.canBeEditedByStudent());
        long count = IdCount.toMap(submissionRepository.countSubmittedByAssignmentIds(List.of(assignmentId)))
                .getOrDefault(assignmentId, 0L);
        return new AssignmentDetails(assignment, submission, student, owner, canSubmit, count);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentRow> getStudentAssignments(Long studentId) {
        User student = accessPolicy.requireRole(studentId, Role.STUDENT);
        List<Long> courseIds = enrollmentRepository.findByStudentWithCourse(studentId).stream()
                .map(Enrollment::getCourse).map(Course::getId).toList();
        if (courseIds.isEmpty()) {
            return List.of();
        }
        List<Assignment> assignments = assignmentRepository.findByCourseIds(courseIds);
        // Сначала с ближайшим сроком, задания без срока — в конце.
        List<Assignment> sorted = assignments.stream()
                .sorted(Comparator.comparing(Assignment::getDeadline,
                        Comparator.nullsLast(Comparator.<LocalDateTime>naturalOrder())))
                .toList();
        return buildRows(sorted, student);
    }

    private List<AssignmentRow> buildRows(List<Assignment> assignments, User user) {
        if (assignments.isEmpty()) {
            return List.of();
        }
        List<Long> ids = assignments.stream().map(Assignment::getId).toList();
        if (user.getRole() == Role.STUDENT) {
            Map<Long, Submission> byAssignment = new HashMap<>();
            for (Submission s : submissionRepository.findByStudentAndAssignmentIds(user.getId(), ids)) {
                byAssignment.put(s.getAssignment().getId(), s);
            }
            return assignments.stream()
                    .map(a -> new AssignmentRow(a, byAssignment.get(a.getId()), 0L, 0L)).toList();
        }
        Map<Long, Long> submitted = IdCount.toMap(submissionRepository.countSubmittedByAssignmentIds(ids));
        Map<Long, Long> pending = IdCount.toMap(
                submissionRepository.countByAssignmentIdsAndStatuses(ids, SubmissionStatus.AWAITING_REVIEW));
        return assignments.stream()
                .map(a -> new AssignmentRow(a, null, submitted.getOrDefault(a.getId(), 0L),
                        pending.getOrDefault(a.getId(), 0L))).toList();
    }

    private Course findCourse(Long courseId) {
        return courseRepository.findWithTeacherById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Курс не найден"));
    }
}
