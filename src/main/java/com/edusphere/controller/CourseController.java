package com.edusphere.controller;

import com.edusphere.security.CustomUserDetails;
import com.edusphere.service.CourseService;
import com.edusphere.service.EnrollmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Публичный каталог и запись на курс. Бизнес-логика — в сервисах. */
@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public CourseController(CourseService courseService, EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public String catalog(@RequestParam(required = false) String q,
                          @RequestParam(required = false) String category, Model model) {
        model.addAttribute("courses", courseService.getPublishedCards(q, category));
        model.addAttribute("categories", courseService.getCategories());
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("category", category == null ? "" : category);
        return "courses";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("details", courseService.getDetails(id, principal == null ? null : principal.getId()));
        return "course-details";
    }

    @PostMapping("/{id}/enroll")
    @PreAuthorize("hasRole('STUDENT')")
    public String enroll(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                         RedirectAttributes redirect) {
        enrollmentService.enroll(principal.getId(), id);
        redirect.addFlashAttribute("success", "Вы успешно записаны на курс!");
        return "redirect:/courses/" + id;
    }
}
