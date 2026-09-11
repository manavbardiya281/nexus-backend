package com.nexus.assessment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class SubmitAssessmentRequest {
    @NotEmpty
    @Valid
    private List<Answer> answers;

    @Data
    public static class Answer {
        @NotNull
        private Long questionId;
        @NotBlank
        private String answer; // selected option key (e.g., "A")
    }
}
