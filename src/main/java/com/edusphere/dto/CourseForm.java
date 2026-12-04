package com.edusphere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseForm {
    @NotBlank(message = "Укажите название курса")
    @Size(max = 150, message = "Не более 150 символов")
    private String title;

    @NotBlank(message = "Укажите описание курса")
    @Size(max = 4000, message = "Не более 4000 символов")
    private String description;

    @NotBlank(message = "Укажите категорию")
    @Size(max = 80, message = "Не более 80 символов")
    private String category;
}
