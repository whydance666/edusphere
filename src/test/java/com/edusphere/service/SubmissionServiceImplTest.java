package com.edusphere.service;

import com.edusphere.TestData;
import com.edusphere.dto.ReviewForm;
import com.edusphere.dto.SubmissionForm;
import com.edusphere.entity.Assignment;
import com.edusphere.entity.Course;
import com.edusphere.entity.Submission;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.enums.SubmissionStatus;
import com.edusphere.exception.BusinessException;
import com.edusphere.repository.AssignmentRepository;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.SubmissionRepository;
import com.edusphere.repository.UserRepository;
import com.edusphere.service.impl.SubmissionServiceImpl;
import com.edusphere.strategy.ManualAssignmentReviewStrategy;
import com.edusphere.strategy.StandardAssignmentReviewStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceImplTest {

    @Mock SubmissionRepository submissionRepository;
    @Mock AssignmentRepository assignmentRepository;
    @Mock UserRepository userRepository;
    @Mock EnrollmentRepository enrollmentRepository;

    private SubmissionServiceImpl service;
    private User teacher;
    private User student;
    private Assignment assignment;

    @BeforeEach
    void setUp() {
        AccessPolicy accessPolicy = new AccessPolicy(userRepository, enrollmentRepository);
        service = new SubmissionServiceImpl(submissionRepository, assignmentRepository, accessPolicy,
                List.of(new StandardAssignmentReviewStrategy(), new ManualAssignmentReviewStrategy()));
        teacher = TestData.user(1L, Role.TEACHER);
        student = TestData.user(5L, Role.STUDENT);
        Course course = TestData.course(10L, teacher);
        assignment = TestData.withId(course.addAssignment("Задание", "Описание", 100, null), 30L);
    }

    private SubmissionForm answer(String text) {
        SubmissionForm form = new SubmissionForm();
        form.setAnswer(text);
        return form;
    }

    private ReviewForm review(Integer score, String comment, String strategy) {
        ReviewForm form = new ReviewForm();
        form.setScore(score);
        form.setComment(comment);
        form.setStrategy(strategy);
        return form;
    }

    private Submission submittedWork() {
        Submission submission = TestData.withId(new Submission(student, assignment), 40L);
        submission.submit("Мой ответ");
        return submission;
    }

    // ---------- Отправка работы ----------

    @Test
    void submit_enrolledStudent_createsSubmittedWork() {
        when(userRepository.findById(5L)).thenReturn(Optional.of(student));
        when(assignmentRepository.findWithCourseById(30L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 10L)).thenReturn(true);
        when(submissionRepository.findByStudentIdAndAssignmentId(5L, 30L)).thenReturn(Optional.empty());
        when(submissionRepository.save(any(Submission.class))).thenAnswer(inv -> inv.getArgument(0));

        Submission result = service.submit(5L, 30L, answer("Ответ студента"));

        assertEquals(SubmissionStatus.SUBMITTED, result.getStatus());
        assertEquals("Ответ студента", result.getAnswer());
        assertNotNull(result.getSubmittedAt());
    }

    @Test
    void submit_studentNotEnrolled_isDenied() {
        when(userRepository.findById(5L)).thenReturn(Optional.of(student));
        when(assignmentRepository.findWithCourseById(30L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 10L)).thenReturn(false);

        assertThrows(AccessDeniedException.class, () -> service.submit(5L, 30L, answer("Ответ")));
        verify(submissionRepository, never()).save(any(Submission.class));
    }

    @Test
    void submit_afterGraded_cannotChangeWork() {
        Submission graded = submittedWork();
        graded.grade(80, "Хорошо");
        when(userRepository.findById(5L)).thenReturn(Optional.of(student));
        when(assignmentRepository.findWithCourseById(30L)).thenReturn(Optional.of(assignment));
        when(enrollmentRepository.existsByStudentIdAndCourseId(5L, 10L)).thenReturn(true);
        when(submissionRepository.findByStudentIdAndAssignmentId(5L, 30L)).thenReturn(Optional.of(graded));

        assertThrows(BusinessException.class, () -> service.submit(5L, 30L, answer("Новый ответ")));
        assertEquals(80, graded.getScore());   // студент не может изменить оценку
    }

    // ---------- Проверка работы ----------

    @Test
    void review_validScore_gradesWork() {
        Submission work = submittedWork();
        when(submissionRepository.findDetailedById(40L)).thenReturn(Optional.of(work));

        service.review(1L, 40L, review(85, "Хорошая работа, но есть замечания", "STANDARD"));

        assertEquals(SubmissionStatus.GRADED, work.getStatus());
        assertEquals(85, work.getScore());
        assertNotNull(work.getReviewedAt());
    }

    @Test
    void review_scoreAboveMaximum_isRejected() {
        Submission work = submittedWork();
        when(submissionRepository.findDetailedById(40L)).thenReturn(Optional.of(work));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.review(1L, 40L, review(101, "Комментарий", "STANDARD")));
        assertEquals("Оценка должна быть в диапазоне от 0 до 100", ex.getMessage());
        assertEquals(SubmissionStatus.SUBMITTED, work.getStatus());
    }

    @Test
    void review_negativeScore_isRejected() {
        Submission work = submittedWork();
        when(submissionRepository.findDetailedById(40L)).thenReturn(Optional.of(work));

        assertThrows(BusinessException.class, () -> service.review(1L, 40L, review(-1, "Комментарий", "MANUAL")));
    }

    @Test
    void review_byTeacherOfAnotherCourse_isDenied() {
        Submission work = submittedWork();
        when(submissionRepository.findDetailedById(40L)).thenReturn(Optional.of(work));

        assertThrows(AccessDeniedException.class,
                () -> service.review(2L, 40L, review(50, "Комментарий", "STANDARD")));
        assertEquals(SubmissionStatus.SUBMITTED, work.getStatus());
    }

    @Test
    void review_unknownStrategy_isRejected() {
        Submission work = submittedWork();
        when(submissionRepository.findDetailedById(40L)).thenReturn(Optional.of(work));

        assertThrows(BusinessException.class, () -> service.review(1L, 40L, review(50, "Комментарий", "UNKNOWN")));
    }

    @Test
    void returnForRevision_allowsStudentToEditAgain() {
        Submission work = submittedWork();
        when(submissionRepository.findDetailedById(40L)).thenReturn(Optional.of(work));

        service.returnForRevision(1L, 40L, "Добавьте пояснения");

        assertEquals(SubmissionStatus.NOT_SUBMITTED, work.getStatus());
        assertEquals(true, work.canBeEditedByStudent());
        assertEquals(true, work.isReturnedForRevision());
    }
}
