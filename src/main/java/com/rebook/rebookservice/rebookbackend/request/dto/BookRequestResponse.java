package com.rebook.rebookservice.rebookbackend.request.dto;

import com.rebook.rebookservice.rebookbackend.domain.enums.RequestStatus;
import com.rebook.rebookservice.rebookbackend.domain.enums.RequestType;
import java.time.LocalDateTime;

public record BookRequestResponse(
        Long id,
        Long bookId,
        String bookName,
        String bookMode,
        Long senderId,
        String senderUserId,
        Long receiverId,
        String receiverUserId,
        RequestType requestType,
        Integer noOfWeeks,
        RequestStatus status,
        LocalDateTime requestedDate,
        LocalDateTime updatedDate) {
}
