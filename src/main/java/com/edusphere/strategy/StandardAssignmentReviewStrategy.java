package com.edusphere.strategy;

import org.springframework.stereotype.Component;

/** Стандартная проверка: если комментарий не введён, система формирует его автоматически по проценту. */
@Component
public class StandardAssignmentReviewStrategy extends AbstractAssignmentReviewStrategy {

    @Override public String getCode() { return "STANDARD"; }

    @Override public String getTitle() { return "Стандартная (с автокомментарием)"; }

    @Override public String getDescription() {
        return "Комментарий необязателен: если его не указать, будет добавлен автоматический отзыв по набранному проценту.";
    }

    @Override
    protected String prepareComment(int score, int maxScore, String teacherComment) {
        if (teacherComment != null && !teacherComment.isBlank()) {
            return teacherComment.trim();
        }
        int percent = maxScore == 0 ? 0 : score * 100 / maxScore;
        if (percent >= 90) return "Отличная работа! Все требования выполнены.";
        if (percent >= 70) return "Хорошая работа, есть небольшие замечания.";
        if (percent >= 50) return "Работа выполнена частично, рекомендуем повторить материал.";
        return "Работа требует существенной доработки.";
    }
}
