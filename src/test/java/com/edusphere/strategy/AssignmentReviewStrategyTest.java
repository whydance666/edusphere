package com.edusphere.strategy;

import com.edusphere.TestData;
import com.edusphere.dto.ReviewCommand;
import com.edusphere.entity.Assignment;
import com.edusphere.entity.Course;
import com.edusphere.entity.Submission;
import com.edusphere.enums.Role;
import com.edusphere.enums.SubmissionStatus;
import com.edusphere.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Демонстрация полиморфизма: одна и та же операция review() — разное поведение у разных стратегий. */
class AssignmentReviewStrategyTest {

    private Submission submission;

    @BeforeEach
    void setUp() {
        Course course = TestData.course(10L, TestData.user(1L, Role.TEACHER));
        Assignment assignment = course.addAssignment("Задание", "Описание", 100, null);
        submission = new Submission(TestData.user(5L, Role.STUDENT), assignment);
        submission.submit("Ответ");
    }

    @Test
    void standardStrategy_withoutComment_generatesAutomaticFeedback() {
        AssignmentReviewStrategy strategy = new StandardAssignmentReviewStrategy();

        strategy.review(submission, new ReviewCommand(95, null));

        assertEquals(SubmissionStatus.GRADED, submission.getStatus());
        assertTrue(submission.getTeacherComment().startsWith("Отличная"));
    }

    @Test
    void standardStrategy_keepsTeacherComment() {
        new StandardAssignmentReviewStrategy().review(submission, new ReviewCommand(40, "Нужно повторить тему"));

        assertEquals("Нужно повторить тему", submission.getTeacherComment());
    }

    @Test
    void manualStrategy_requiresMeaningfulComment() {
        AssignmentReviewStrategy strategy = new ManualAssignmentReviewStrategy();

        assertThrows(BusinessException.class, () -> strategy.review(submission, new ReviewCommand(90, null)));
        assertThrows(BusinessException.class, () -> strategy.review(submission, new ReviewCommand(90, "ок")));
        assertEquals(SubmissionStatus.SUBMITTED, submission.getStatus());

        strategy.review(submission, new ReviewCommand(90, "Развёрнутый комментарий преподавателя"));
        assertEquals(SubmissionStatus.GRADED, submission.getStatus());
    }

    @Test
    void bothStrategies_rejectScoreOutOfRange() {
        assertThrows(BusinessException.class,
                () -> new StandardAssignmentReviewStrategy().review(submission, new ReviewCommand(101, "x")));
        assertThrows(BusinessException.class,
                () -> new ManualAssignmentReviewStrategy().review(submission, new ReviewCommand(-5, "Комментарий к работе")));
    }
}
