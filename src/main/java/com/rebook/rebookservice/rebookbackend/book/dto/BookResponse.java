package com.rebook.rebookservice.rebookbackend.book.dto;

import com.rebook.rebookservice.rebookbackend.domain.enums.BookMode;
import java.time.LocalDateTime;

public record BookResponse(
        Long id,
        String name,
        String author,
        String publisher,
        String coverPage,
        String isbnNo,
        String keywords,
        BookMode mode,
        boolean available,
        Long ownerId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
