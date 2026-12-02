package com.example.trabalho.correction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCorrectionRequestDTO(
        @NotNull(message = "O documento é obrigatório.")
        Long contentId,
        @NotBlank(message = "A descrição da correção é obrigatória.")
        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres.")
        String description
) {}