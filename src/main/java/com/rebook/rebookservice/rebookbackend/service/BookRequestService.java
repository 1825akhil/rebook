package com.rebook.rebookservice.rebookbackend.service;

import com.rebook.rebookservice.rebookbackend.domain.entity.AppUser;
import com.rebook.rebookservice.rebookbackend.domain.entity.Book;
import com.rebook.rebookservice.rebookbackend.domain.entity.BookRequest;
import com.rebook.rebookservice.rebookbackend.domain.enums.BookMode;
import com.rebook.rebookservice.rebookbackend.domain.enums.RequestStatus;
import com.rebook.rebookservice.rebookbackend.domain.enums.RequestType;
import com.rebook.rebookservice.rebookbackend.repository.AppUserRepository;
import com.rebook.rebookservice.rebookbackend.repository.BookRepository;
import com.rebook.rebookservice.rebookbackend.repository.BookRequestRepository;
import com.rebook.rebookservice.rebookbackend.request.dto.BookRequestResponse;
import com.rebook.rebookservice.rebookbackend.request.dto.CreateBookRequestDto;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookRequestService {

    private final BookRequestRepository bookRequestRepository;
    private final BookRepository bookRepository;
    private final AppUserRepository appUserRepository;

    public BookRequestService(
            BookRequestRepository bookRequestRepository,
            BookRepository bookRepository,
            AppUserRepository appUserRepository) {
        this.bookRequestRepository = bookRequestRepository;
        this.bookRepository = bookRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public BookRequestResponse createRequest(String senderUserId, CreateBookRequestDto requestDto) {
        AppUser sender = findUserByUserId(senderUserId);
        Book book = findBookById(requestDto.bookId());

        if (book.getOwner().getId().equals(sender.getId())) {
            throw new IllegalArgumentException("You cannot request your own book.");
        }

        if (!book.isAvailable()) {
            throw new IllegalArgumentException("This book is not available.");
        }

        List<RequestStatus> activeStatuses = List.of(
                RequestStatus.PENDING,
                RequestStatus.APPROVED,
                RequestStatus.RETURN_REQUESTED_BY_USER);

        boolean alreadyRequested = bookRequestRepository.existsByBook_IdAndSender_IdAndStatusIn(
                book.getId(),
                sender.getId(),
                activeStatuses);

        if (alreadyRequested) {
            throw new IllegalArgumentException("You already have an active request for this book.");
        }

        if (book.getMode() == BookMode.LENDING && (requestDto.noOfWeeks() == null || requestDto.noOfWeeks() < 1)) {
            throw new IllegalArgumentException("noOfWeeks is required for lending requests.");
        }

        BookRequest bookRequest = new BookRequest();
        bookRequest.setSender(sender);
        bookRequest.setReceiver(book.getOwner());
        bookRequest.setBook(book);
        bookRequest.setRequestType(book.getMode() == BookMode.DONATION ? RequestType.DONATION : RequestType.LENDING);
        bookRequest.setNoOfWeeks(book.getMode() == BookMode.LENDING ? requestDto.noOfWeeks() : null);
        bookRequest.setStatus(RequestStatus.PENDING);

        return toResponse(bookRequestRepository.save(bookRequest));
    }

    @Transactional(readOnly = true)
    public List<BookRequestResponse> getSentRequests(String senderUserId, RequestType requestType) {
        AppUser sender = findUserByUserId(senderUserId);
        List<BookRequest> requests = requestType == null
                ? bookRequestRepository.findBySender_IdOrderByRequestedDateDesc(sender.getId())
                : bookRequestRepository.findBySender_IdAndRequestTypeOrderByRequestedDateDesc(sender.getId(),
                        requestType);

        return requests.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookRequestResponse> getReceivedRequests(String receiverUserId, RequestType requestType) {
        AppUser receiver = findUserByUserId(receiverUserId);
        List<BookRequest> requests = requestType == null
                ? bookRequestRepository.findByReceiver_IdOrderByRequestedDateDesc(receiver.getId())
                : bookRequestRepository.findByReceiver_IdAndRequestTypeOrderByRequestedDateDesc(receiver.getId(),
                        requestType);

        return requests.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BookRequestResponse approveRequest(String receiverUserId, Long requestId) {
        AppUser receiver = findUserByUserId(receiverUserId);
        BookRequest bookRequest = findRequestById(requestId);

        ensureReceiver(receiver, bookRequest);
        if (bookRequest.getStatus() != RequestStatus.PENDING) {
            throw new IllegalArgumentException("Only pending requests can be approved.");
        }

        bookRequest.setStatus(RequestStatus.APPROVED);
        bookRequest.getBook().setAvailable(false);

        for (BookRequest pending : bookRequestRepository.findByBook_IdAndStatus(bookRequest.getBook().getId(),
                RequestStatus.PENDING)) {
            if (!pending.getId().equals(bookRequest.getId())) {
                pending.setStatus(RequestStatus.REJECTED);
            }
        }

        return toResponse(bookRequestRepository.save(bookRequest));
    }

    @Transactional
    public BookRequestResponse rejectRequest(String receiverUserId, Long requestId) {
        AppUser receiver = findUserByUserId(receiverUserId);
        BookRequest bookRequest = findRequestById(requestId);

        ensureReceiver(receiver, bookRequest);
        if (bookRequest.getStatus() != RequestStatus.PENDING) {
            throw new IllegalArgumentException("Only pending requests can be rejected.");
        }

        bookRequest.setStatus(RequestStatus.REJECTED);
        return toResponse(bookRequestRepository.save(bookRequest));
    }

    @Transactional
    public BookRequestResponse markReturnByUser(String senderUserId, Long requestId) {
        AppUser sender = findUserByUserId(senderUserId);
        BookRequest bookRequest = findRequestById(requestId);

        ensureSender(sender, bookRequest);
        if (bookRequest.getRequestType() != RequestType.LENDING) {
            throw new IllegalArgumentException("Return is only valid for lending requests.");
        }
        if (bookRequest.getStatus() != RequestStatus.APPROVED) {
            throw new IllegalArgumentException("Only approved lending requests can be marked as returned.");
        }

        bookRequest.setStatus(RequestStatus.RETURN_REQUESTED_BY_USER);
        return toResponse(bookRequestRepository.save(bookRequest));
    }

    @Transactional
    public BookRequestResponse confirmReturnByOwner(String receiverUserId, Long requestId) {
        AppUser receiver = findUserByUserId(receiverUserId);
        BookRequest bookRequest = findRequestById(requestId);

        ensureReceiver(receiver, bookRequest);
        if (bookRequest.getRequestType() != RequestType.LENDING) {
            throw new IllegalArgumentException("Return confirmation is only valid for lending requests.");
        }
        if (bookRequest.getStatus() != RequestStatus.RETURN_REQUESTED_BY_USER) {
            throw new IllegalArgumentException("Return must be requested by user first.");
        }

        bookRequest.setStatus(RequestStatus.RETURN_CONFIRMED_BY_OWNER);
        bookRequest.getBook().setAvailable(true);

        return toResponse(bookRequestRepository.save(bookRequest));
    }

    private AppUser findUserByUserId(String userId) {
        return appUserRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found."));
    }

    private Book findBookById(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book not found."));
    }

    private BookRequest findRequestById(Long requestId) {
        return bookRequestRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Book request not found."));
    }

    private void ensureReceiver(AppUser receiver, BookRequest bookRequest) {
        if (!bookRequest.getReceiver().getId().equals(receiver.getId())) {
            throw new SecurityException("You are not allowed to modify this request.");
        }
    }

    private void ensureSender(AppUser sender, BookRequest bookRequest) {
        if (!bookRequest.getSender().getId().equals(sender.getId())) {
            throw new SecurityException("You are not allowed to modify this request.");
        }
    }

    private BookRequestResponse toResponse(BookRequest request) {
        return new BookRequestResponse(
                request.getId(),
                request.getBook().getId(),
                request.getBook().getName(),
                request.getBook().getMode().name(),
                request.getSender().getId(),
                request.getSender().getUserId(),
                request.getReceiver().getId(),
                request.getReceiver().getUserId(),
                request.getRequestType(),
                request.getNoOfWeeks(),
                request.getStatus(),
                request.getRequestedDate(),
                request.getUpdatedDate());
    }
}
