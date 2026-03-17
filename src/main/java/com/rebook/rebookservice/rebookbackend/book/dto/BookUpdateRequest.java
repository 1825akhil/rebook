package com.rebook.rebookservice.rebookbackend.book.dto;

import com.rebook.rebookservice.rebookbackend.domain.enums.BookMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookUpdateRequest(
        @NotBlank @Size(max = 160) String name,
        @Size(max = 160) String author,
        @Size(max = 160) String publisher,
        String coverPage,
        @Size(max = 32) String isbnNo,
        String keywords,
        @NotNull BookMode mode,
        @NotNull Boolean available) {
}
