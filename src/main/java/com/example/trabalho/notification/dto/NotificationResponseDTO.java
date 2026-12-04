package com.example.trabalho.notification.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NotificationResponseDTO {
    private Long id;
    private Long recipientId;
    private String type;
    private String message;
    private Boolean read;
    private LocalDateTime createdAt;
}