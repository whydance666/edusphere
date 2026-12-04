package com.edusphere.service;

import com.edusphere.dto.AssignmentDetails;
import com.edusphere.dto.AssignmentForm;
import com.edusphere.dto.AssignmentRow;
import com.edusphere.entity.Assignment;
import com.edusphere.entity.Course;

import java.util.List;

public interface AssignmentService {
    Assignment create(Long teacherId, Long courseId, AssignmentForm form);
    Course getCourseForAssignments(Long userId, Long courseId);
    List<AssignmentRow> getCourseAssignments(Long userId, Long courseId);
    AssignmentDetails getDetails(Long userId, Long assignmentId);
    List<AssignmentRow> getStudentAssignments(Long studentId);
}
