package com.edusphere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordForm {
    @NotBlank(message = "Введите текущий пароль")
    private String currentPassword;

    @NotBlank(message = "Укажите новый пароль")
    @Size(min = 8, max = 72, message = "Пароль должен содержать от 8 до 72 символов")
    @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).*$", message = "Пароль должен содержать буквы и цифры")
    private String newPassword;

    @NotBlank(message = "Повторите новый пароль")
    private String confirmPassword;
}
