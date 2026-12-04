package com.edusphere.controller;

import com.edusphere.dto.PasswordForm;
import com.edusphere.dto.ProfileForm;
import com.edusphere.entity.User;
import com.edusphere.security.CustomUserDetails;
import com.edusphere.service.UserService;
import com.edusphere.validator.PasswordFormValidator;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    private final UserService userService;
    private final PasswordFormValidator passwordFormValidator;

    public ProfileController(UserService userService, PasswordFormValidator passwordFormValidator) {
        this.userService = userService;
        this.passwordFormValidator = passwordFormValidator;
    }

    @InitBinder("passwordForm")
    void initPasswordBinder(WebDataBinder binder) {
        binder.addValidators(passwordFormValidator);
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User user = userService.getById(principal.getId());
        ProfileForm form = new ProfileForm();
        form.setFirstName(user.getFirstName());
        form.setLastName(user.getLastName());
        fill(model, user, form, new PasswordForm());
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails principal,
                                @Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult result,
                                Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            fill(model, userService.getById(principal.getId()), null, new PasswordForm());
            return "profile";
        }
        userService.updateProfile(principal.getId(), form);
        redirect.addFlashAttribute("success", "Профиль обновлён (в шапке имя обновится после повторного входа)");
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(@AuthenticationPrincipal CustomUserDetails principal,
                                 @Valid @ModelAttribute("passwordForm") PasswordForm form, BindingResult result,
                                 Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            User user = userService.getById(principal.getId());
            ProfileForm profile = new ProfileForm();
            profile.setFirstName(user.getFirstName());
            profile.setLastName(user.getLastName());
            fill(model, user, profile, null);
            return "profile";
        }
        userService.changePassword(principal.getId(), form);
        redirect.addFlashAttribute("success", "Пароль изменён");
        return "redirect:/profile";
    }

    private void fill(Model model, User user, ProfileForm profileForm, PasswordForm passwordForm) {
        model.addAttribute("user", user);
        if (profileForm != null) model.addAttribute("profileForm", profileForm);
        if (passwordForm != null) model.addAttribute("passwordForm", passwordForm);
    }
}
