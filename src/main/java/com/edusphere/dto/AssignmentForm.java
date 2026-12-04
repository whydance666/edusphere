package com.edusphere.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssignmentForm {
    @NotBlank(message = "Укажите название задания")
    @Size(max = 150, message = "Не более 150 символов")
    private String title;

    @NotBlank(message = "Укажите описание задания")
    @Size(max = 5000, message = "Не более 5000 символов")
    private String description;

    @NotNull(message = "Укажите максимальную оценку")
    @Min(value = 1, message = "Не менее 1")
    @Max(value = 1000, message = "Не более 1000")
    private Integer maxScore = 100;

    /** Необязательное поле. */
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime deadline;
}
