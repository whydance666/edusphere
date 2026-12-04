package com.edusphere.controller;

import com.edusphere.security.CustomUserDetails;
import com.edusphere.service.CourseService;
import com.edusphere.service.StatisticsService;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CourseService courseService;
    private final StatisticsService statisticsService;

    public HomeController(CourseService courseService, StatisticsService statisticsService) {
        this.courseService = courseService;
        this.statisticsService = statisticsService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("popularCourses", courseService.getPopularCards(3));
        model.addAttribute("stats", statisticsService.getPlatformStats());
        return "index";
    }

    /** Перенаправляет в кабинет в зависимости от роли (роль берётся из Spring Security). */
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal) {
        return switch (principal.getRole()) {
            case ADMIN -> "redirect:/admin/dashboard";
            case TEACHER -> "redirect:/teacher/dashboard";
            case STUDENT -> "redirect:/student/dashboard";
        };
    }
}
