package com.edusphere.enums;

import java.util.List;

public enum SubmissionStatus {
    NOT_SUBMITTED("Не сдано", "bg-secondary"),
    SUBMITTED("Сдано", "bg-primary"),
    UNDER_REVIEW("На проверке", "bg-warning text-dark"),
    GRADED("Оценено", "bg-success");

    /** Статусы, при которых работа ожидает действий преподавателя. */
    public static final List<SubmissionStatus> AWAITING_REVIEW = List.of(SUBMITTED, UNDER_REVIEW);

    private final String displayName;
    private final String badgeClass;

    SubmissionStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() { return displayName; }
    public String getBadgeClass() { return badgeClass; }
}
