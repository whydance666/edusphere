package com.edusphere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileForm {
    @NotBlank(message = "Укажите имя")
    @Size(max = 60, message = "Не более 60 символов")
    private String firstName;

    @NotBlank(message = "Укажите фамилию")
    @Size(max = 60, message = "Не более 60 символов")
    private String lastName;
}
