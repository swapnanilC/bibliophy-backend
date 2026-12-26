package com.Swapnanil.bibliophy_backend.library.controller;

import com.Swapnanil.bibliophy_backend.library.dto.AddBookToLibraryRequestDto;
import com.Swapnanil.bibliophy_backend.library.dto.LibraryBookResponseDto;
import com.Swapnanil.bibliophy_backend.library.dto.UpdateLibraryBookRequestDto;
import com.Swapnanil.bibliophy_backend.library.entity.ReadingStatus;
import com.Swapnanil.bibliophy_backend.library.service.LibraryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/library")
@RequiredArgsConstructor

public class LibraryController {

    private final LibraryService libraryService;

    @PostMapping("/books")
    public ResponseEntity<LibraryBookResponseDto> addBook(@Valid @RequestBody AddBookToLibraryRequestDto request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(libraryService.addBook(request));
    }

    @GetMapping("/books")
    public ResponseEntity<List<LibraryBookResponseDto>> getMyBooks() {

        return ResponseEntity.ok(libraryService.getMyBooks());
    }

    @GetMapping("/books/status/{status}")
    public ResponseEntity<List<LibraryBookResponseDto>> getMyBooksByStatus(@PathVariable ReadingStatus status) {

        return ResponseEntity.ok(
                libraryService.getMyBooksByStatus(status));
    }

    @PutMapping("/books/{libraryBookId}")
    public ResponseEntity<LibraryBookResponseDto> updateBook(
            @PathVariable Long libraryBookId,
            @Valid @RequestBody UpdateLibraryBookRequestDto request) {

        return ResponseEntity.ok(
                libraryService.updateBook(libraryBookId, request));
    }

    @DeleteMapping("/books/{libraryBookId}")
    public ResponseEntity<Void> removeBook(@PathVariable Long libraryBookId) {

        libraryService.removeBook(libraryBookId);

        return ResponseEntity.noContent().build();
    }
}
