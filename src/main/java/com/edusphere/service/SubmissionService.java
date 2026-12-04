package com.edusphere.service;

import com.edusphere.dto.ReviewForm;
import com.edusphere.dto.SubmissionForm;
import com.edusphere.dto.SubmissionsView;
import com.edusphere.entity.Submission;
import com.edusphere.strategy.AssignmentReviewStrategy;

import java.util.List;

public interface SubmissionService {
    Submission submit(Long studentId, Long assignmentId, SubmissionForm form);
    SubmissionsView getSubmissionsView(Long teacherId, Long assignmentId);
    Submission getForReview(Long teacherId, Long submissionId);
    void startReview(Long teacherId, Long submissionId);
    Submission review(Long teacherId, Long submissionId, ReviewForm form);
    Submission returnForRevision(Long teacherId, Long submissionId, String comment);
    List<AssignmentReviewStrategy> getReviewStrategies();
}
