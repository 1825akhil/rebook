package com.rebook.rebookservice.rebookbackend.controller;

import com.rebook.rebookservice.rebookbackend.book.dto.BookCreateRequest;
import com.rebook.rebookservice.rebookbackend.book.dto.BookResponse;
import com.rebook.rebookservice.rebookbackend.book.dto.BookUpdateRequest;
import com.rebook.rebookservice.rebookbackend.domain.enums.BookMode;
import com.rebook.rebookservice.rebookbackend.service.BookService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse createBook(@Valid @RequestBody BookCreateRequest request, Authentication authentication) {
        return bookService.createBook(authentication.getName(), request);
    }

    @GetMapping("/my")
    public List<BookResponse> getMyBooks(Authentication authentication) {
        return bookService.getMyBooks(authentication.getName());
    }

    @GetMapping("/search")
    public List<BookResponse> searchBooks(
            @RequestParam BookMode mode,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city,
            Authentication authentication) {
        return bookService.searchBooks(authentication.getName(), mode, keyword, city);
    }

    @PutMapping("/{bookId}")
    public BookResponse updateMyBook(
            @PathVariable Long bookId,
            @Valid @RequestBody BookUpdateRequest request,
            Authentication authentication) {
        return bookService.updateMyBook(authentication.getName(), bookId, request);
    }

    @DeleteMapping("/{bookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMyBook(@PathVariable Long bookId, Authentication authentication) {
        bookService.deleteMyBook(authentication.getName(), bookId);
    }
}
