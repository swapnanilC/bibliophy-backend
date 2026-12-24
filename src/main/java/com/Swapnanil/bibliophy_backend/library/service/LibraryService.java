package com.Swapnanil.bibliophy_backend.library.service;

import com.Swapnanil.bibliophy_backend.book.entity.Book;
import com.Swapnanil.bibliophy_backend.book.repository.BookRepository;
import com.Swapnanil.bibliophy_backend.library.entity.Library;
import com.Swapnanil.bibliophy_backend.library.entity.LibraryBook;
import com.Swapnanil.bibliophy_backend.library.entity.Ownership;
import com.Swapnanil.bibliophy_backend.library.entity.ReadingStatus;
import com.Swapnanil.bibliophy_backend.library.repository.LibraryBookRepository;
import com.Swapnanil.bibliophy_backend.library.repository.LibraryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LibraryService {
    private final LibraryRepository libraryRepository;
    private final LibraryBookRepository libraryBookRepository;
    private final BookRepository bookRepository;

    @Transactional
    public LibraryBook addBookToLibrary(Long userId, Long bookId, ReadingStatus readingStatus, Ownership ownershipType) {
        Library library = libraryRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Library not found for user: " + userId
                ));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Book not found with id: " + bookId
                ));

        if (libraryBookRepository.existsByLibraryIdAndBookId(
                library.getId(), bookId)) {
            throw new IllegalStateException(
                    "Book already exists in this library"
            );
        }

        LibraryBook libraryBook = new LibraryBook();
        libraryBook.setBook(book);
        libraryBook.setReadingStatus(readingStatus);
        libraryBook.setOwnershipType(ownershipType);

        library.addBook(libraryBook);

        return libraryBookRepository.save(libraryBook);
    }
}
