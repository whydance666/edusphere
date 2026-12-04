package com.edusphere.controller;

import com.edusphere.security.CustomUserDetails;
import com.edusphere.service.AssignmentService;
import com.edusphere.service.DashboardService;
import com.edusphere.service.EnrollmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final DashboardService dashboardService;
    private final EnrollmentService enrollmentService;
    private final AssignmentService assignmentService;

    public StudentController(DashboardService dashboardService, EnrollmentService enrollmentService,
                             AssignmentService assignmentService) {
        this.dashboardService = dashboardService;
        this.enrollmentService = enrollmentService;
        this.assignmentService = assignmentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("dash", dashboardService.studentDashboard(principal.getId()));
        return "student-dashboard";
    }

    @GetMapping("/courses")
    public String myCourses(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("courses", enrollmentService.getStudentCourses(principal.getId()));
        return "student-courses";
    }

    @GetMapping("/assignments")
    public String myAssignments(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("rows", assignmentService.getStudentAssignments(principal.getId()));
        return "student-assignments";
    }
}
