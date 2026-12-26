package com.Swapnanil.bibliophy_backend.book.controller;

import com.Swapnanil.bibliophy_backend.book.dto.BookCatalogSearchResponseDto;
import com.Swapnanil.bibliophy_backend.book.dto.BookEditionResponseDto;
import com.Swapnanil.bibliophy_backend.book.dto.UpdateBookEditionRequestDto;
import com.Swapnanil.bibliophy_backend.book.dto.UpdateBookRequestDto;
import com.Swapnanil.bibliophy_backend.library.service.BookCatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookCatalogController {

    private final BookCatalogService bookCatalogService;

    @GetMapping("/search")
    public List<BookCatalogSearchResponseDto> searchBooks(@RequestParam String q) {

        return bookCatalogService.searchBooks(q);
    }

    @GetMapping("/{bookId}")
    public BookCatalogSearchResponseDto getBookDetails(@PathVariable Long bookId) {

        return bookCatalogService.getBookDetails(bookId);
    }

    @PutMapping("/{bookId}")
    public BookCatalogSearchResponseDto updateBook(@PathVariable Long bookId, @Valid @RequestBody UpdateBookRequestDto request) {

        return bookCatalogService.updateBook(bookId, request);
    }

    @PutMapping("/editions/{editionId}")
    public BookEditionResponseDto updateBookEdition(@PathVariable Long editionId, @Valid @RequestBody UpdateBookEditionRequestDto request) {

        return bookCatalogService.updateBookEdition(editionId, request);
    }
}
