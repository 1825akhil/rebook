package com.rebook.rebookservice.rebookbackend.controller;

import com.rebook.rebookservice.rebookbackend.message.dto.ConversationSummaryResponse;
import com.rebook.rebookservice.rebookbackend.message.dto.MessageResponse;
import com.rebook.rebookservice.rebookbackend.message.dto.ReplyMessageRequest;
import com.rebook.rebookservice.rebookbackend.message.dto.SendMessageRequest;
import com.rebook.rebookservice.rebookbackend.service.MessageService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse sendMessage(@Valid @RequestBody SendMessageRequest request, Authentication authentication) {
        return messageService.sendMessage(authentication.getName(), request);
    }

    @PostMapping("/{messageId}/reply")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse replyMessage(
            @PathVariable Long messageId,
            @Valid @RequestBody ReplyMessageRequest request,
            Authentication authentication) {
        return messageService.replyToMessage(authentication.getName(), messageId, request);
    }

    @GetMapping
    public List<ConversationSummaryResponse> getInbox(Authentication authentication) {
        return messageService.getInbox(authentication.getName());
    }

    @GetMapping("/conversation/{otherUserId}")
    public List<MessageResponse> getConversation(@PathVariable String otherUserId, Authentication authentication) {
        return messageService.getConversation(authentication.getName(), otherUserId);
    }
}
