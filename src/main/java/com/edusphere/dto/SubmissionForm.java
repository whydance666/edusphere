package com.edusphere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubmissionForm {
    @NotBlank(message = "Ответ не может быть пустым")
    @Size(max = 10000, message = "Ответ не должен превышать 10000 символов")
    private String answer;
}
