package com.edusphere.dto;

import com.edusphere.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Создание пользователя администратором (в том числе TEACHER и ADMIN). */
@Getter
@Setter
public class AdminUserForm {
    @NotBlank(message = "Укажите имя")
    @Size(max = 60, message = "Не более 60 символов")
    private String firstName;

    @NotBlank(message = "Укажите фамилию")
    @Size(max = 60, message = "Не более 60 символов")
    private String lastName;

    @NotBlank(message = "Укажите email")
    @Email(message = "Некорректный email")
    @Size(max = 120, message = "Не более 120 символов")
    private String email;

    @NotBlank(message = "Укажите пароль")
    @Size(min = 8, max = 72, message = "Пароль должен содержать от 8 до 72 символов")
    @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).*$", message = "Пароль должен содержать буквы и цифры")
    private String password;

    @NotNull(message = "Выберите роль")
    private Role role = Role.TEACHER;
}
