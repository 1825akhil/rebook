package com.rebook.rebookservice.rebookbackend.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReplyMessageRequest(
        @NotBlank @Size(max = 10000) String message) {
}
