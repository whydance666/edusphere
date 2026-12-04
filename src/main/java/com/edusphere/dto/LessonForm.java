package com.edusphere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LessonForm {
    @NotBlank(message = "Укажите название урока")
    @Size(max = 150, message = "Не более 150 символов")
    private String title;

    @NotBlank(message = "Добавьте содержание урока")
    @Size(max = 15000, message = "Не более 15000 символов")
    private String content;
}
