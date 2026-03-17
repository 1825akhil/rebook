package com.rebook.rebookservice.rebookbackend.controller;

import com.rebook.rebookservice.rebookbackend.domain.enums.RequestType;
import com.rebook.rebookservice.rebookbackend.request.dto.BookRequestResponse;
import com.rebook.rebookservice.rebookbackend.request.dto.CreateBookRequestDto;
import com.rebook.rebookservice.rebookbackend.service.BookRequestService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requests")
public class BookRequestController {

    private final BookRequestService bookRequestService;

    public BookRequestController(BookRequestService bookRequestService) {
        this.bookRequestService = bookRequestService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookRequestResponse createRequest(
            @Valid @RequestBody CreateBookRequestDto request,
            Authentication authentication) {
        return bookRequestService.createRequest(authentication.getName(), request);
    }

    @GetMapping("/sent")
    public List<BookRequestResponse> getSentRequests(
            @RequestParam(required = false) RequestType type,
            Authentication authentication) {
        return bookRequestService.getSentRequests(authentication.getName(), type);
    }

    @GetMapping("/received")
    public List<BookRequestResponse> getReceivedRequests(
            @RequestParam(required = false) RequestType type,
            Authentication authentication) {
        return bookRequestService.getReceivedRequests(authentication.getName(), type);
    }

    @PutMapping("/{requestId}/approve")
    public BookRequestResponse approveRequest(@PathVariable Long requestId, Authentication authentication) {
        return bookRequestService.approveRequest(authentication.getName(), requestId);
    }

    @PutMapping("/{requestId}/reject")
    public BookRequestResponse rejectRequest(@PathVariable Long requestId, Authentication authentication) {
        return bookRequestService.rejectRequest(authentication.getName(), requestId);
    }

    @PutMapping("/{requestId}/return-by-user")
    public BookRequestResponse markReturnByUser(@PathVariable Long requestId, Authentication authentication) {
        return bookRequestService.markReturnByUser(authentication.getName(), requestId);
    }

    @PutMapping("/{requestId}/return-confirm-by-owner")
    public BookRequestResponse confirmReturnByOwner(@PathVariable Long requestId, Authentication authentication) {
        return bookRequestService.confirmReturnByOwner(authentication.getName(), requestId);
    }
}
