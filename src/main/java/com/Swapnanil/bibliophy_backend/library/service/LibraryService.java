package com.Swapnanil.bibliophy_backend.library.service;

import com.Swapnanil.bibliophy_backend.book.entity.Book;
import com.Swapnanil.bibliophy_backend.book.entity.BookEdition;
import com.Swapnanil.bibliophy_backend.book.repository.BookEditionRepository;
import com.Swapnanil.bibliophy_backend.book.repository.BookRepository;
import com.Swapnanil.bibliophy_backend.common.context.CurrentUserContext;
import com.Swapnanil.bibliophy_backend.common.exception.ResourceConflictException;
import com.Swapnanil.bibliophy_backend.common.exception.ResourceNotFoundException;
import com.Swapnanil.bibliophy_backend.library.dto.AddBookToLibraryRequestDto;
import com.Swapnanil.bibliophy_backend.library.dto.LibraryBookResponseDto;
import com.Swapnanil.bibliophy_backend.library.dto.UpdateLibraryBookRequestDto;
import com.Swapnanil.bibliophy_backend.library.entity.Library;
import com.Swapnanil.bibliophy_backend.library.entity.LibraryBook;
import com.Swapnanil.bibliophy_backend.library.entity.Ownership;
import com.Swapnanil.bibliophy_backend.library.entity.ReadingStatus;
import com.Swapnanil.bibliophy_backend.library.repository.LibraryBookRepository;
import com.Swapnanil.bibliophy_backend.library.repository.LibraryRepository;
import com.Swapnanil.bibliophy_backend.user.entity.User;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibraryService {
    private final LibraryRepository libraryRepository;
    private final LibraryBookRepository libraryBookRepository;
    private final BookRepository bookRepository;
    private final CurrentUserContext currentUserContext;
    private final BookEditionRepository bookEditionRepository;
    private final BookCatalogService bookCatalogService;

    @Transactional
    public LibraryBookResponseDto addBook(AddBookToLibraryRequestDto request) {

        User currentUser = currentUserContext.getCurrentUser();
        Library library = getOrCreateLibrary(currentUser);
        if ((request.getEditionId() == null && request.getNewBook() == null)
                || (request.getEditionId() != null && request.getNewBook() != null)) {

            throw new IllegalArgumentException(
                    "Provide either an existing edition ID or new book details"
            );
        }

        BookEdition edition;

        // Scenario 1: Existing edition
        if (request.getEditionId() != null) {

            edition = bookEditionRepository.findById(
                    request.getEditionId()
            ).orElseThrow(() ->
                    new ResourceNotFoundException("Book edition not found")
            );

        } else {

            // Scenario 2: New book details
            edition = bookCatalogService.findOrCreateEdition(
                    request.getNewBook()
            );
        }

        // Prevent duplicate entries in the same library
        if (libraryBookRepository.existsByLibraryIdAndEditionId(
                library.getId(), edition.getId())) {

            throw new ResourceConflictException(
                    "This edition is already in your library"
            );
        }

        LibraryBook libraryBook = new LibraryBook();

        libraryBook.setLibrary(library);
        libraryBook.setEdition(edition);
        libraryBook.setReadingStatus(request.getReadingStatus());
        libraryBook.setOwnershipType(request.getOwnershipType());

        return convertToDto(
                libraryBookRepository.save(libraryBook)
        );
    }

    @Transactional(readOnly = true)
    public List<LibraryBookResponseDto> getMyBooks() {

        Library library = getExistingLibrary();

        return libraryBookRepository.findByLibraryId(library.getId())
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LibraryBookResponseDto> getMyBooksByStatus(
            ReadingStatus readingStatus) {

        Library library = getExistingLibrary();

        return libraryBookRepository
                .findByLibraryIdAndReadingStatus(
                        library.getId(), readingStatus)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Transactional
    public LibraryBookResponseDto updateBook(
            Long libraryBookId,
            UpdateLibraryBookRequestDto request) {

        Library library = getExistingLibrary();

        LibraryBook libraryBook = getLibraryBook(
                libraryBookId, library.getId());

        libraryBook.setReadingStatus(request.getReadingStatus());
        libraryBook.setOwnershipType(request.getOwnershipType());
        libraryBook.setProgressPercentage(request.getProgressPercentage());
        libraryBook.setStartedAt(request.getStartedAt());
        libraryBook.setCompletedAt(request.getCompletedAt());

        return convertToDto(libraryBookRepository.save(libraryBook));
    }

    @Transactional
    public void removeBook(Long libraryBookId) {

        Library library = getExistingLibrary();

        LibraryBook libraryBook = getLibraryBook(
                libraryBookId, library.getId());

        libraryBookRepository.delete(libraryBook);
    }

    private Library getOrCreateLibrary(User user) {

        return libraryRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Library library = new Library();
                    user.setLibrary(library);
                    return libraryRepository.save(library);
                });
    }

    private Library getExistingLibrary() {

        User currentUser = currentUserContext.getCurrentUser();

        return libraryRepository.findByUserId(currentUser.getId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Library not found"));
    }

    private LibraryBook getLibraryBook(
            Long libraryBookId, Long libraryId) {

        LibraryBook libraryBook = libraryBookRepository.findById(
                libraryBookId
        ).orElseThrow(() ->
                new EntityNotFoundException("Library book not found"));

        if (!libraryBook.getLibrary().getId().equals(libraryId)) {
            throw new EntityNotFoundException("Library book not found");
        }

        return libraryBook;
    }

    private LibraryBookResponseDto convertToDto(LibraryBook libraryBook) {

        return new LibraryBookResponseDto(
                libraryBook.getId(),
                libraryBook.getEdition().getBook().getId(),
                libraryBook.getEdition().getId(),
                libraryBook.getEdition().getBook().getTitle(),
                libraryBook.getEdition().getCoverImageUrl() != null
                        ? libraryBook.getEdition().getCoverImageUrl()
                        : libraryBook.getEdition().getBook().getCoverImageUrl(),
                libraryBook.getEdition().getIsbn(),
                libraryBook.getEdition().getPublisher(),
                libraryBook.getReadingStatus(),
                libraryBook.getOwnershipType(),
                libraryBook.getProgressPercentage(),
                libraryBook.getStartedAt(),
                libraryBook.getCompletedAt(),
                libraryBook.getAddedAt(),
                libraryBook.getUpdatedAt()
        );
    }
}
