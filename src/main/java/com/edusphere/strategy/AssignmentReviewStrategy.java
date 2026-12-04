package com.edusphere.strategy;

import com.edusphere.dto.ReviewCommand;
import com.edusphere.entity.Submission;

/**
 * АБСТРАКЦИЯ + ПОЛИМОРФИЗМ (паттерн Strategy): сервис работает с этим контрактом
 * и не знает, какая именно реализация проверки будет применена.
 */
public interface AssignmentReviewStrategy {

    /** Уникальный код режима (приходит из формы и сопоставляется с реализацией). */
    String getCode();

    String getTitle();

    String getDescription();

    /** Проверяет работу по правилам конкретной стратегии и выставляет оценку. */
    void review(Submission submission, ReviewCommand command);
}
