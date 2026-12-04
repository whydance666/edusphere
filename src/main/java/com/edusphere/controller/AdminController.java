package com.edusphere.controller;

import com.edusphere.dto.AdminUserForm;
import com.edusphere.enums.Role;
import com.edusphere.exception.EmailAlreadyUsedException;
import com.edusphere.security.CustomUserDetails;
import com.edusphere.service.CourseService;
import com.edusphere.service.StatisticsService;
import com.edusphere.service.UserService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final StatisticsService statisticsService;
    private final UserService userService;
    private final CourseService courseService;

    public AdminController(StatisticsService statisticsService, UserService userService, CourseService courseService) {
        this.statisticsService = statisticsService;
        this.userService = userService;
        this.courseService = courseService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", statisticsService.getPlatformStats());
        return "admin-dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("userForm", new AdminUserForm());
        fillUsers(model, q);
        return "admin-users";
    }

    @PostMapping("/users")
    public String createUser(@AuthenticationPrincipal CustomUserDetails principal,
                             @Valid @ModelAttribute("userForm") AdminUserForm form, BindingResult result,
                             Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                userService.createByAdmin(principal.getId(), form);
                redirect.addFlashAttribute("success", "Пользователь создан");
                return "redirect:/admin/users";
            } catch (EmailAlreadyUsedException ex) {
                result.rejectValue("email", "email.duplicate", ex.getMessage());
            }
        }
        fillUsers(model, null);
        model.addAttribute("showCreateForm", true);
        return "admin-users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam Role role,
                             @AuthenticationPrincipal CustomUserDetails principal, RedirectAttributes redirect) {
        userService.changeRole(principal.getId(), id, role);
        redirect.addFlashAttribute("success", "Роль изменена. Она применится при следующем входе пользователя");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/block")
    public String block(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                        RedirectAttributes redirect) {
        userService.setEnabled(principal.getId(), id, false);
        redirect.addFlashAttribute("success", "Пользователь заблокирован");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/unblock")
    public String unblock(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                          RedirectAttributes redirect) {
        userService.setEnabled(principal.getId(), id, true);
        redirect.addFlashAttribute("success", "Пользователь разблокирован");
        return "redirect:/admin/users";
    }

    @GetMapping("/courses")
    public String courses(Model model) {
        model.addAttribute("courses", courseService.getAllCards());
        return "admin-courses";
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                               RedirectAttributes redirect) {
        courseService.deleteByAdmin(principal.getId(), id);
        redirect.addFlashAttribute("success", "Курс удалён");
        return "redirect:/admin/courses";
    }

    private void fillUsers(Model model, String q) {
        model.addAttribute("users", userService.search(q));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("roles", Role.values());
    }
}
