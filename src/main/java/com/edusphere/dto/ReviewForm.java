package com.edusphere.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Форма проверки работы. Верхняя граница оценки зависит от задания и проверяется стратегией/сущностью. */
@Getter
@Setter
public class ReviewForm {
    @NotNull(message = "Укажите оценку")
    @Min(value = 0, message = "Оценка не может быть отрицательной")
    private Integer score;

    @Size(max = 2000, message = "Комментарий не более 2000 символов")
    private String comment;

    @NotBlank(message = "Выберите режим проверки")
    private String strategy = "STANDARD";
}
