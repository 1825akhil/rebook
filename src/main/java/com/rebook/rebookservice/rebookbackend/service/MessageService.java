package com.rebook.rebookservice.rebookbackend.service;

import com.rebook.rebookservice.rebookbackend.domain.entity.AppUser;
import com.rebook.rebookservice.rebookbackend.domain.entity.UserMessage;
import com.rebook.rebookservice.rebookbackend.message.dto.ConversationSummaryResponse;
import com.rebook.rebookservice.rebookbackend.message.dto.MessageResponse;
import com.rebook.rebookservice.rebookbackend.message.dto.ReplyMessageRequest;
import com.rebook.rebookservice.rebookbackend.message.dto.SendMessageRequest;
import com.rebook.rebookservice.rebookbackend.repository.AppUserRepository;
import com.rebook.rebookservice.rebookbackend.repository.UserMessageRepository;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

    private final UserMessageRepository userMessageRepository;
    private final AppUserRepository appUserRepository;

    public MessageService(UserMessageRepository userMessageRepository, AppUserRepository appUserRepository) {
        this.userMessageRepository = userMessageRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public MessageResponse sendMessage(String senderUserId, SendMessageRequest request) {
        AppUser sender = findUserByUserId(senderUserId);
        AppUser receiver = findUserByUserId(request.receiverUserId().trim());

        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException("You cannot send message to yourself.");
        }

        UserMessage message = new UserMessage();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setMessage(request.message().trim());

        return toResponse(userMessageRepository.save(message));
    }

    @Transactional
    public MessageResponse replyToMessage(String senderUserId, Long messageId, ReplyMessageRequest request) {
        AppUser sender = findUserByUserId(senderUserId);
        UserMessage original = userMessageRepository.findById(messageId)
                .orElseThrow(() -> new NoSuchElementException("Message not found."));

        AppUser receiver;
        if (original.getSender().getId().equals(sender.getId())) {
            receiver = original.getReceiver();
        } else if (original.getReceiver().getId().equals(sender.getId())) {
            receiver = original.getSender();
        } else {
            throw new SecurityException("You are not allowed to reply to this message.");
        }

        UserMessage reply = new UserMessage();
        reply.setSender(sender);
        reply.setReceiver(receiver);
        reply.setMessage(request.message().trim());

        return toResponse(userMessageRepository.save(reply));
    }

    @Transactional(readOnly = true)
    public List<ConversationSummaryResponse> getInbox(String userId) {
        AppUser currentUser = findUserByUserId(userId);
        List<UserMessage> allMessages = userMessageRepository.findAllByUserIdOrderBySentAtDesc(currentUser.getId());

        Map<Long, ConversationSummaryResponse> summaries = new LinkedHashMap<>();
        for (UserMessage message : allMessages) {
            AppUser other = message.getSender().getId().equals(currentUser.getId())
                    ? message.getReceiver()
                    : message.getSender();

            if (summaries.containsKey(other.getId())) {
                continue;
            }

            long unreadCount = userMessageRepository.countByReceiver_IdAndSender_IdAndReadAtIsNull(
                    currentUser.getId(),
                    other.getId());

            summaries.put(other.getId(), new ConversationSummaryResponse(
                    other.getUserId(),
                    other.getName(),
                    message.getMessage(),
                    message.getSender().getUserId(),
                    message.getSentAt(),
                    unreadCount));
        }

        return summaries.values().stream().toList();
    }

    @Transactional
    public List<MessageResponse> getConversation(String userId, String otherUserId) {
        AppUser currentUser = findUserByUserId(userId);
        AppUser otherUser = findUserByUserId(otherUserId);

        List<UserMessage> messages = userMessageRepository.findConversation(currentUser.getId(), otherUser.getId());

        LocalDateTime now = LocalDateTime.now();
        for (UserMessage message : messages) {
            if (message.getReceiver().getId().equals(currentUser.getId()) && message.getReadAt() == null) {
                message.setReadAt(now);
            }
        }

        return messages.stream().map(this::toResponse).toList();
    }

    private AppUser findUserByUserId(String userId) {
        return appUserRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found."));
    }

    private MessageResponse toResponse(UserMessage message) {
        return new MessageResponse(
                message.getId(),
                message.getMessage(),
                message.getSender().getUserId(),
                message.getReceiver().getUserId(),
                message.getSentAt(),
                message.getReadAt());
    }
}
