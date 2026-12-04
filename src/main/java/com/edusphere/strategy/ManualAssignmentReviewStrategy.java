package com.edusphere.strategy;

import com.edusphere.exception.BusinessException;
import org.springframework.stereotype.Component;

/** Ручная проверка: преподаватель обязан написать развёрнутый комментарий, автотекст не добавляется. */
@Component
public class ManualAssignmentReviewStrategy extends AbstractAssignmentReviewStrategy {

    private static final int MIN_COMMENT_LENGTH = 10;

    @Override public String getCode() { return "MANUAL"; }

    @Override public String getTitle() { return "Ручная (комментарий обязателен)"; }

    @Override public String getDescription() {
        return "Нужен собственный комментарий преподавателя (не короче 10 символов).";
    }

    @Override
    protected String prepareComment(int score, int maxScore, String teacherComment) {
        if (teacherComment == null || teacherComment.trim().length() < MIN_COMMENT_LENGTH) {
            throw new BusinessException("В ручном режиме комментарий обязателен (не менее "
                    + MIN_COMMENT_LENGTH + " символов)");
        }
        return teacherComment.trim();
    }
}
