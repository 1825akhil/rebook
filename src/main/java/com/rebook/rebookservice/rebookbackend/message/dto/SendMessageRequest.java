package com.rebook.rebookservice.rebookbackend.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
        @NotBlank @Size(max = 50) String receiverUserId,
        @NotBlank @Size(max = 10000) String message) {
}
