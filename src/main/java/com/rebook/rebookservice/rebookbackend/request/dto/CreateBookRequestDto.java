package com.rebook.rebookservice.rebookbackend.request.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateBookRequestDto(
        @NotNull Long bookId,
        @Min(1) Integer noOfWeeks) {
}
