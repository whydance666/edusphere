package com.edusphere.controller;

import com.edusphere.dto.LessonForm;
import com.edusphere.entity.Lesson;
import com.edusphere.security.CustomUserDetails;
import com.edusphere.service.LessonService;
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
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    // ---------- Просмотр урока (студент курса, владелец, администратор) ----------

    @GetMapping("/courses/{courseId}/lessons/{lessonId}")
    public String view(@PathVariable Long courseId, @PathVariable Long lessonId,
                       @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("view", lessonService.getLessonView(principal.getId(), courseId, lessonId));
        return "lesson";
    }

    @PostMapping("/courses/{courseId}/lessons/{lessonId}/complete")
    @PreAuthorize("hasRole('STUDENT')")
    public String complete(@PathVariable Long courseId, @PathVariable Long lessonId,
                           @AuthenticationPrincipal CustomUserDetails principal, RedirectAttributes redirect) {
        lessonService.markCompleted(principal.getId(), courseId, lessonId);
        redirect.addFlashAttribute("success", "Урок отмечен как завершённый");
        return "redirect:/courses/" + courseId + "/lessons/" + lessonId;
    }

    // ---------- Управление уроками (преподаватель) ----------

    @GetMapping("/teacher/courses/{courseId}/lessons/new")
    @PreAuthorize("hasRole('TEACHER')")
    public String newLesson(@PathVariable Long courseId, Model model) {
        prepareForm(model, new LessonForm(), "Новый урок", "/teacher/courses/" + courseId + "/lessons", courseId);
        return "lesson-form";
    }

    @PostMapping("/teacher/courses/{courseId}/lessons")
    @PreAuthorize("hasRole('TEACHER')")
    public String create(@PathVariable Long courseId, @AuthenticationPrincipal CustomUserDetails principal,
                         @Valid @ModelAttribute("lessonForm") LessonForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, null, "Новый урок", "/teacher/courses/" + courseId + "/lessons", courseId);
            return "lesson-form";
        }
        lessonService.create(principal.getId(), courseId, form);
        redirect.addFlashAttribute("success", "Урок добавлен");
        return "redirect:/courses/" + courseId;
    }

    @GetMapping("/teacher/lessons/{lessonId}/edit")
    @PreAuthorize("hasRole('TEACHER')")
    public String edit(@PathVariable Long lessonId, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        Lesson lesson = lessonService.getForEdit(principal.getId(), lessonId);
        LessonForm form = new LessonForm();
        form.setTitle(lesson.getTitle());
        form.setContent(lesson.getContent());
        prepareForm(model, form, "Редактирование урока", "/teacher/lessons/" + lessonId, lesson.getCourse().getId());
        return "lesson-form";
    }

    @PostMapping("/teacher/lessons/{lessonId}")
    @PreAuthorize("hasRole('TEACHER')")
    public String update(@PathVariable Long lessonId, @AuthenticationPrincipal CustomUserDetails principal,
                         @Valid @ModelAttribute("lessonForm") LessonForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            Lesson lesson = lessonService.getForEdit(principal.getId(), lessonId);
            prepareForm(model, null, "Редактирование урока", "/teacher/lessons/" + lessonId, lesson.getCourse().getId());
            return "lesson-form";
        }
        Lesson lesson = lessonService.update(principal.getId(), lessonId, form);
        redirect.addFlashAttribute("success", "Урок обновлён");
        return "redirect:/courses/" + lesson.getCourse().getId();
    }

    @PostMapping("/teacher/lessons/{lessonId}/move")
    @PreAuthorize("hasRole('TEACHER')")
    public String move(@PathVariable Long lessonId, @RequestParam String direction,
                       @AuthenticationPrincipal CustomUserDetails principal) {
        Lesson lesson = lessonService.move(principal.getId(), lessonId, "up".equals(direction));
        return "redirect:/courses/" + lesson.getCourse().getId();
    }

    private void prepareForm(Model model, LessonForm form, String title, String action, Long courseId) {
        if (form != null) {
            model.addAttribute("lessonForm", form);
        }
        model.addAttribute("pageTitle", title);
        model.addAttribute("formAction", action);
        model.addAttribute("courseId", courseId);
    }
}
