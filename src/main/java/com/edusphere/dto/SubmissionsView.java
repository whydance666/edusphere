package com.edusphere.dto;

import com.edusphere.entity.Assignment;
import com.edusphere.entity.Submission;
import lombok.Value;

import java.util.List;

@Value
public class SubmissionsView {
    Assignment assignment;
    List<Submission> submissions;
}
