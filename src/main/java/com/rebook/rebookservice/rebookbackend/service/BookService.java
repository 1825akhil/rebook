package com.rebook.rebookservice.rebookbackend.service;

import com.rebook.rebookservice.rebookbackend.book.dto.BookCreateRequest;
import com.rebook.rebookservice.rebookbackend.book.dto.BookResponse;
import com.rebook.rebookservice.rebookbackend.book.dto.BookUpdateRequest;
import com.rebook.rebookservice.rebookbackend.domain.entity.AppUser;
import com.rebook.rebookservice.rebookbackend.domain.entity.Book;
import com.rebook.rebookservice.rebookbackend.domain.enums.BookMode;
import com.rebook.rebookservice.rebookbackend.repository.AppUserRepository;
import com.rebook.rebookservice.rebookbackend.repository.BookRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AppUserRepository appUserRepository;

    public BookService(BookRepository bookRepository, AppUserRepository appUserRepository) {
        this.bookRepository = bookRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public BookResponse createBook(String userId, BookCreateRequest request) {
        AppUser owner = findUserByUserId(userId);

        Book book = new Book();
        applyCreate(book, request);
        book.setOwner(owner);

        return toResponse(bookRepository.save(book));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getMyBooks(String userId) {
        AppUser owner = findUserByUserId(userId);
        return bookRepository.findByOwner_IdOrderByCreatedAtDesc(owner.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> searchBooks(String userId, BookMode mode, String keyword, String city) {
        AppUser currentUser = findUserByUserId(userId);

        return bookRepository.searchAvailableBooksForUser(
                mode,
                currentUser.getId(),
                normalize(keyword),
                normalize(city)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BookResponse updateMyBook(String userId, Long bookId, BookUpdateRequest request) {
        AppUser owner = findUserByUserId(userId);
        Book book = findBookById(bookId);
        ensureOwner(owner, book);

        applyUpdate(book, request);
        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public void deleteMyBook(String userId, Long bookId) {
        AppUser owner = findUserByUserId(userId);
        Book book = findBookById(bookId);
        ensureOwner(owner, book);
        bookRepository.delete(book);
    }

    private AppUser findUserByUserId(String userId) {
        return appUserRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found."));
    }

    private Book findBookById(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book not found."));
    }

    private void ensureOwner(AppUser owner, Book book) {
        if (!book.getOwner().getId().equals(owner.getId())) {
            throw new SecurityException("You are not allowed to modify this book.");
        }
    }

    private void applyCreate(Book book, BookCreateRequest request) {
        book.setName(request.name().trim());
        book.setAuthor(normalize(request.author()));
        book.setPublisher(normalize(request.publisher()));
        book.setCoverPage(normalize(request.coverPage()));
        book.setIsbnNo(normalize(request.isbnNo()));
        book.setKeywords(normalize(request.keywords()));
        book.setMode(request.mode());
        book.setAvailable(request.available() == null || request.available());
    }

    private void applyUpdate(Book book, BookUpdateRequest request) {
        book.setName(request.name().trim());
        book.setAuthor(normalize(request.author()));
        book.setPublisher(normalize(request.publisher()));
        book.setCoverPage(normalize(request.coverPage()));
        book.setIsbnNo(normalize(request.isbnNo()));
        book.setKeywords(normalize(request.keywords()));
        book.setMode(request.mode());
        book.setAvailable(request.available());
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getName(),
                book.getAuthor(),
                book.getPublisher(),
                book.getCoverPage(),
                book.getIsbnNo(),
                book.getKeywords(),
                book.getMode(),
                book.isAvailable(),
                book.getOwner().getId(),
                book.getCreatedAt(),
                book.getUpdatedAt());
    }
}
