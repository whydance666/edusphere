package com.edusphere.dto;

import com.edusphere.entity.Assignment;
import com.edusphere.entity.Submission;
import com.edusphere.enums.SubmissionStatus;
import lombok.Value;

@Value
public class AssignmentDetails {
    Assignment assignment;
    Submission submission;
    boolean student;
    boolean owner;
    boolean canSubmit;
    long submissionCount;

    public SubmissionStatus getStatus() {
        return submission == null ? SubmissionStatus.NOT_SUBMITTED : submission.getStatus();
    }
}
