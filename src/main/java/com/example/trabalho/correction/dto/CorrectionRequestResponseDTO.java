package com.example.trabalho.correction.dto;

import com.example.trabalho.correction.enums.CorrectionStatus;

import java.time.LocalDateTime;

public record CorrectionRequestResponseDTO(
        Long id,
        Long contentId,
        Long ownerId,
        Long requesterId,
        String requesterName,
        String contentTitle,
        String description,
        CorrectionStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}