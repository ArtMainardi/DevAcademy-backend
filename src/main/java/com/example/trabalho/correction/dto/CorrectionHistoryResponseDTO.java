package com.example.trabalho.correction.dto;

import com.example.trabalho.correction.enums.CorrectionStatus;

import java.time.LocalDateTime;

public record CorrectionHistoryResponseDTO(
        Long id,
        Long correctionRequestId,
        CorrectionStatus previousStatus,
        CorrectionStatus newStatus,
        Long actorId,
        String actorName,
        LocalDateTime changedAt,
        String note
) {}