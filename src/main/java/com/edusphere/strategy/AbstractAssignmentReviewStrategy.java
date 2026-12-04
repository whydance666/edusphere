package com.edusphere.strategy;

import com.edusphere.dto.ReviewCommand;
import com.edusphere.entity.Submission;
import com.edusphere.exception.BusinessException;

/**
 * АБСТРАКЦИЯ (абстрактный класс, паттерн Template Method): общий алгоритм проверки задан здесь
 * (final-метод review), а отличающийся шаг — подготовка комментария — реализуют наследники.
 */
public abstract class AbstractAssignmentReviewStrategy implements AssignmentReviewStrategy {

    @Override
    public final void review(Submission submission, ReviewCommand command) {
        int score = validateScore(submission, command.score());
        String comment = prepareComment(score, submission.getAssignment().getMaxScore(), command.comment());
        submission.grade(score, comment);
    }

    /** Шаг, поведение которого отличается в разных стратегиях. */
    protected abstract String prepareComment(int score, int maxScore, String teacherComment);

    private int validateScore(Submission submission, Integer score) {
        if (score == null) {
            throw new BusinessException("Укажите оценку");
        }
        int max = submission.getAssignment().getMaxScore();
        if (score < 0 || score > max) {
            throw new BusinessException("Оценка должна быть в диапазоне от 0 до " + max);
        }
        return score;
    }
}
