package com.edusphere.dto;

import com.edusphere.entity.Assignment;
import com.edusphere.entity.Submission;
import com.edusphere.enums.SubmissionStatus;
import lombok.Value;

/** Строка списка заданий: само задание + работа студента (если есть) + счётчики для преподавателя. */
@Value
public class AssignmentRow {
    Assignment assignment;
    Submission submission;
    long submissionCount;
    long pendingCount;

    public SubmissionStatus getStatus() {
        return submission == null ? SubmissionStatus.NOT_SUBMITTED : submission.getStatus();
    }
}
