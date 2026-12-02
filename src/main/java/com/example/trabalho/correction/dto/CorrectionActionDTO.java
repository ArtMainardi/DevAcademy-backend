package com.example.trabalho.correction.dto;

import jakarta.validation.constraints.Size;

public record CorrectionActionDTO(
        @Size(max = 1000, message = "A observação deve ter no máximo 1000 caracteres.")
        String note
) {}