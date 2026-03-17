package com.rebook.rebookservice.rebookbackend.message.dto;

import java.time.LocalDateTime;

public record MessageResponse(
        Long id,
        String message,
        String senderUserId,
        String receiverUserId,
        LocalDateTime sentAt,
        LocalDateTime readAt) {
}
