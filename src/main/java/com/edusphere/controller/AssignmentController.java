package com.edusphere.controller;

import com.edusphere.dto.AssignmentForm;
import com.edusphere.dto.ReviewForm;
import com.edusphere.dto.SubmissionForm;
import com.edusphere.entity.Submission;
import com.edusphere.security.CustomUserDetails;
import com.edusphere.service.AssignmentService;
import com.edusphere.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;

    public AssignmentController(AssignmentService assignmentService, SubmissionService submissionService) {
        this.assignmentService = assignmentService;
        this.submissionService = submissionService;
    }

    // ---------- Просмотр заданий ----------

    @GetMapping("/courses/{courseId}/assignments")
    public String courseAssignments(@PathVariable Long courseId,
                                    @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("course", assignmentService.getCourseForAssignments(principal.getId(), courseId));
        model.addAttribute("rows", assignmentService.getCourseAssignments(principal.getId(), courseId));
        return "assignments";
    }

    @GetMapping("/assignments/{id}")
    public String details(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("details", assignmentService.getDetails(principal.getId(), id));
        return "assignment-details";
    }

    // ---------- Сдача работы (студент) ----------

    @PostMapping("/assignments/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public String submit(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                         @Valid @ModelAttribute SubmissionForm form, BindingResult result,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", result.getFieldError("answer").getDefaultMessage());
            return "redirect:/assignments/" + id;
        }
        submissionService.submit(principal.getId(), id, form);
        redirect.addFlashAttribute("success", "Работа отправлена на проверку");
        return "redirect:/assignments/" + id;
    }

    // ---------- Создание заданий (преподаватель) ----------

    @GetMapping("/teacher/courses/{courseId}/assignments/new")
    @PreAuthorize("hasRole('TEACHER')")
    public String newAssignment(@PathVariable Long courseId, Model model) {
        model.addAttribute("assignmentForm", new AssignmentForm());
        model.addAttribute("courseId", courseId);
        return "assignment-form";
    }

    @PostMapping("/teacher/courses/{courseId}/assignments")
    @PreAuthorize("hasRole('TEACHER')")
    public String create(@PathVariable Long courseId, @AuthenticationPrincipal CustomUserDetails principal,
                         @Valid @ModelAttribute("assignmentForm") AssignmentForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("courseId", courseId);
            return "assignment-form";
        }
        assignmentService.create(principal.getId(), courseId, form);
        redirect.addFlashAttribute("success", "Задание создано");
        return "redirect:/courses/" + courseId + "/assignments";
    }

    // ---------- Проверка работ (преподаватель) ----------

    @GetMapping("/teacher/assignments/{id}/submissions")
    @PreAuthorize("hasRole('TEACHER')")
    public String submissions(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("view", submissionService.getSubmissionsView(principal.getId(), id));
        return "submissions";
    }

    @GetMapping("/teacher/submissions/{id}/review")
    @PreAuthorize("hasRole('TEACHER')")
    public String reviewPage(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        Submission submission = submissionService.getForReview(principal.getId(), id);
        ReviewForm form = new ReviewForm();
        form.setScore(submission.getScore());
        form.setComment(submission.getTeacherComment());
        model.addAttribute("reviewForm", form);
        fillReviewModel(model, submission);
        return "submission-review";
    }

    @PostMapping("/teacher/submissions/{id}/start-review")
    @PreAuthorize("hasRole('TEACHER')")
    public String startReview(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                              RedirectAttributes redirect) {
        submissionService.startReview(principal.getId(), id);
        redirect.addFlashAttribute("success", "Работа взята на проверку");
        return "redirect:/teacher/submissions/" + id + "/review";
    }

    @PostMapping("/teacher/submissions/{id}/review")
    @PreAuthorize("hasRole('TEACHER')")
    public String review(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                         @Valid @ModelAttribute("reviewForm") ReviewForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            fillReviewModel(model, submissionService.getForReview(principal.getId(), id));
            return "submission-review";
        }
        Submission submission = submissionService.review(principal.getId(), id, form);
        redirect.addFlashAttribute("success", "Оценка выставлена");
        return "redirect:/teacher/assignments/" + submission.getAssignment().getId() + "/submissions";
    }

    @PostMapping("/teacher/submissions/{id}/return")
    @PreAuthorize("hasRole('TEACHER')")
    public String returnForRevision(@PathVariable Long id, @RequestParam(required = false) String comment,
                                    @AuthenticationPrincipal CustomUserDetails principal,
                                    RedirectAttributes redirect) {
        Submission submission = submissionService.returnForRevision(principal.getId(), id, comment);
        redirect.addFlashAttribute("success", "Работа возвращена студенту на доработку");
        return "redirect:/teacher/assignments/" + submission.getAssignment().getId() + "/submissions";
    }

    private void fillReviewModel(Model model, Submission submission) {
        model.addAttribute("submission", submission);
        model.addAttribute("strategies", submissionService.getReviewStrategies());
    }
}
