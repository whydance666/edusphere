package com.edusphere.controller;

import com.edusphere.dto.CourseForm;
import com.edusphere.entity.Course;
import com.edusphere.security.CustomUserDetails;
import com.edusphere.service.CourseService;
import com.edusphere.service.DashboardService;
import com.edusphere.service.EnrollmentService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Кабинет преподавателя и управление курсами. Владелец курса проверяется в сервисах (AccessPolicy). */
@Controller
@RequestMapping("/teacher")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherController {

    private final DashboardService dashboardService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public TeacherController(DashboardService dashboardService, CourseService courseService,
                             EnrollmentService enrollmentService) {
        this.dashboardService = dashboardService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("dash", dashboardService.teacherDashboard(principal.getId()));
        return "teacher-dashboard";
    }

    @GetMapping("/courses/new")
    public String newCourse(Model model) {
        prepareForm(model, new CourseForm(), "Новый курс", "/teacher/courses");
        return "course-form";
    }

    @PostMapping("/courses")
    public String create(@AuthenticationPrincipal CustomUserDetails principal,
                         @Valid @ModelAttribute("courseForm") CourseForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, null, "Новый курс", "/teacher/courses");
            return "course-form";
        }
        Course course = courseService.create(principal.getId(), form);
        redirect.addFlashAttribute("success", "Курс создан. Добавьте уроки и опубликуйте его.");
        return "redirect:/courses/" + course.getId();
    }

    @GetMapping("/courses/{id}/edit")
    public String edit(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        prepareForm(model, courseService.getCourseForm(principal.getId(), id),
                "Редактирование курса", "/teacher/courses/" + id);
        return "course-form";
    }

    @PostMapping("/courses/{id}")
    public String update(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                         @Valid @ModelAttribute("courseForm") CourseForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, null, "Редактирование курса", "/teacher/courses/" + id);
            return "course-form";
        }
        courseService.update(principal.getId(), id, form);
        redirect.addFlashAttribute("success", "Изменения сохранены");
        return "redirect:/courses/" + id;
    }

    @PostMapping("/courses/{id}/publish")
    public String publish(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                          RedirectAttributes redirect) {
        courseService.publish(principal.getId(), id);
        redirect.addFlashAttribute("success", "Курс опубликован и доступен в каталоге");
        return "redirect:/courses/" + id;
    }

    @PostMapping("/courses/{id}/unpublish")
    public String unpublish(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                            RedirectAttributes redirect) {
        courseService.unpublish(principal.getId(), id);
        redirect.addFlashAttribute("success", "Курс снят с публикации");
        return "redirect:/courses/" + id;
    }

    @PostMapping("/courses/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                         RedirectAttributes redirect) {
        courseService.deleteByTeacher(principal.getId(), id);
        redirect.addFlashAttribute("success", "Курс удалён");
        return "redirect:/teacher/dashboard";
    }

    @GetMapping("/courses/{id}/students")
    public String students(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("view", enrollmentService.getCourseStudents(principal.getId(), id));
        return "course-students";
    }

    private void prepareForm(Model model, CourseForm form, String title, String action) {
        if (form != null) {
            model.addAttribute("courseForm", form);
        }
        model.addAttribute("pageTitle", title);
        model.addAttribute("formAction", action);
        model.addAttribute("categories", courseService.getCategories());
    }
}
