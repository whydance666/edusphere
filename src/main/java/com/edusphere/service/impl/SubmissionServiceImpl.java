package com.edusphere.service.impl;

import com.edusphere.dto.ReviewCommand;
import com.edusphere.dto.ReviewForm;
import com.edusphere.dto.SubmissionForm;
import com.edusphere.dto.SubmissionsView;
import com.edusphere.entity.Assignment;
import com.edusphere.entity.Submission;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.exception.BusinessException;
import com.edusphere.exception.ResourceNotFoundException;
import com.edusphere.repository.AssignmentRepository;
import com.edusphere.repository.SubmissionRepository;
import com.edusphere.service.AccessPolicy;
import com.edusphere.service.SubmissionService;
import com.edusphere.strategy.AssignmentReviewStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final AccessPolicy accessPolicy;
    /** ПОЛИМОРФИЗМ + DI: Spring внедряет ВСЕ реализации интерфейса стратегии, а выбор делается во время работы. */
    private final Map<String, AssignmentReviewStrategy> strategies = new LinkedHashMap<>();

    public SubmissionServiceImpl(SubmissionRepository submissionRepository, AssignmentRepository assignmentRepository,
                                 AccessPolicy accessPolicy, List<AssignmentReviewStrategy> strategyBeans) {
        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.accessPolicy = accessPolicy;
        strategyBeans.forEach(s -> strategies.put(s.getCode(), s));
    }

    @Override
    public Submission submit(Long studentId, Long assignmentId, SubmissionForm form) {
        User student = accessPolicy.requireRole(studentId, Role.STUDENT);
        Assignment assignment = findAssignment(assignmentId);
        // Сдавать работы можно только на курсах, на которые студент записан.
        accessPolicy.requireEnrolled(studentId, assignment.getCourse().getId());
        Submission submission = submissionRepository.findByStudentIdAndAssignmentId(studentId, assignmentId)
                .orElseGet(() -> new Submission(student, assignment));
        submission.submit(form.getAnswer());
        return submissionRepository.save(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionsView getSubmissionsView(Long teacherId, Long assignmentId) {
        Assignment assignment = findAssignment(assignmentId);
        accessPolicy.requireOwner(assignment.getCourse(), teacherId);
        List<Submission> submissions = submissionRepository.findByAssignmentWithStudent(assignmentId).stream()
                .filter(s -> s.getStatus() != com.edusphere.enums.SubmissionStatus.NOT_SUBMITTED
                        || s.isReturnedForRevision())
                .toList();
        return new SubmissionsView(assignment, submissions);
    }

    @Override
    @Transactional(readOnly = true)
    public Submission getForReview(Long teacherId, Long submissionId) {
        return loadOwned(teacherId, submissionId);
    }

    @Override
    public void startReview(Long teacherId, Long submissionId) {
        loadOwned(teacherId, submissionId).startReview();
    }

    @Override
    public Submission review(Long teacherId, Long submissionId, ReviewForm form) {
        Submission submission = loadOwned(teacherId, submissionId);
        AssignmentReviewStrategy strategy = strategies.get(form.getStrategy());
        if (strategy == null) {
            throw new BusinessException("Неизвестный режим проверки");
        }
        strategy.review(submission, new ReviewCommand(form.getScore(), form.getComment()));
        return submission;
    }

    @Override
    public Submission returnForRevision(Long teacherId, Long submissionId, String comment) {
        Submission submission = loadOwned(teacherId, submissionId);
        submission.returnForRevision(comment);
        return submission;
    }

    @Override
    public List<AssignmentReviewStrategy> getReviewStrategies() {
        return List.copyOf(strategies.values());
    }

    /** Преподаватель имеет доступ только к работам по заданиям своих курсов. */
    private Submission loadOwned(Long teacherId, Long submissionId) {
        Submission submission = submissionRepository.findDetailedById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Работа не найдена"));
        accessPolicy.requireOwner(submission.getAssignment().getCourse(), teacherId);
        return submission;
    }

    private Assignment findAssignment(Long assignmentId) {
        return assignmentRepository.findWithCourseById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Задание не найдено"));
    }
}
