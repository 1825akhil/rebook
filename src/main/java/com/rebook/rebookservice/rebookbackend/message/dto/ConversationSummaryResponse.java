package com.rebook.rebookservice.rebookbackend.message.dto;

import java.time.LocalDateTime;

public record ConversationSummaryResponse(
        String otherUserId,
        String otherUserName,
        String lastMessage,
        String lastMessageSenderUserId,
        LocalDateTime lastMessageAt,
        long unreadCount) {
}
