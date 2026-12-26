package com.Swapnanil.bibliophy_backend.library.service;

import com.Swapnanil.bibliophy_backend.author.entity.Author;
import com.Swapnanil.bibliophy_backend.author.repository.AuthorRepository;
import com.Swapnanil.bibliophy_backend.book.dto.*;
import com.Swapnanil.bibliophy_backend.book.entity.Book;
import com.Swapnanil.bibliophy_backend.book.entity.BookEdition;
import com.Swapnanil.bibliophy_backend.book.repository.BookEditionRepository;
import com.Swapnanil.bibliophy_backend.book.repository.BookRepository;
import com.Swapnanil.bibliophy_backend.common.exception.ResourceConflictException;
import com.Swapnanil.bibliophy_backend.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookCatalogService {

    private final BookRepository bookRepository;
    private final BookEditionRepository bookEditionRepository;
    private final AuthorRepository authorRepository;

    @Transactional
    public BookEdition findOrCreateEdition(NewBookRequestDto request) {

        NewBookEditionRequestDto editionRequest = request.getEdition();

        if (editionRequest == null) {
            throw new IllegalArgumentException(
                    "Edition details are required when adding a new book");
        }

        if (editionRequest.getIsbn() != null
                && !editionRequest.getIsbn().isBlank()) {

            return bookEditionRepository.findByIsbn(
                    editionRequest.getIsbn()
            ).orElseGet(() -> createBookAndEdition(request));
        }

        return createBookAndEdition(request);
    }

    private BookEdition createBookAndEdition(NewBookRequestDto request) {

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setDescription(request.getDescription());
        book.setCoverImageUrl(request.getCoverImageUrl());

        if (request.getGenres() != null) {
            book.setGenres(new HashSet<>(request.getGenres()));
        }

        if (request.getAuthorNames() != null) {
            for (String authorName : request.getAuthorNames()) {

                String normalizedName = authorName.trim();

                if (normalizedName.isEmpty()) {
                    continue;
                }

                Author author = authorRepository
                        .findByNameContainingIgnoreCase(normalizedName)
                        .stream()
                        .filter(existing ->
                                existing.getName().equalsIgnoreCase(normalizedName))
                        .findFirst()
                        .orElseGet(() -> {
                            Author newAuthor = new Author();
                            newAuthor.setName(normalizedName);
                            return authorRepository.save(newAuthor);
                        });

                book.getAuthors().add(author);
            }
        }

        bookRepository.save(book);

        NewBookEditionRequestDto editionRequest = request.getEdition();

        BookEdition edition = new BookEdition();
        edition.setBook(book);
        edition.setIsbn(editionRequest.getIsbn());
        edition.setPublisher(editionRequest.getPublisher());
        edition.setPublicationDate(editionRequest.getPublicationDate());
        edition.setLanguage(editionRequest.getLanguage());
        edition.setPageCount(editionRequest.getPageCount());
        edition.setCoverImageUrl(request.getCoverImageUrl());

        return bookEditionRepository.save(edition);
    }

    @Transactional(readOnly = true)
    public List<BookCatalogSearchResponseDto> searchBooks(String query) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty"
            );
        }

        return bookRepository.searchByTitleOrAuthor(query.trim())
                .stream()
                .map(this::convertToSearchResponseDto)
                .toList();
    }


    private BookCatalogSearchResponseDto convertToSearchResponseDto(Book book) {

        Set<String> authorNames = book.getAuthors()
                .stream()
                .map(Author::getName)
                .collect(Collectors.toSet());

        List<BookEditionResponseDto> editions = book.getEditions()
                .stream()
                .map(edition -> new BookEditionResponseDto(
                        edition.getId(),
                        edition.getIsbn(),
                        edition.getPublisher(),
                        edition.getPublicationDate(),
                        edition.getLanguage(),
                        edition.getPageCount(),
                        edition.getCoverImageUrl() != null
                                ? edition.getCoverImageUrl()
                                : book.getCoverImageUrl()
                ))
                .toList();

        return new BookCatalogSearchResponseDto(
                book.getId(),
                book.getTitle(),
                book.getDescription(),
                book.getCoverImageUrl(),
                authorNames,
                book.getGenres(),
                editions
        );
    }

    private Book findMatchingBook(NewBookRequestDto request) {

        String requestedTitle = normalize(request.getTitle());

        Set<String> requestedAuthors = request.getAuthorNames() == null
                ? new HashSet<>()
                : request.getAuthorNames().stream()
                .map(this::normalize)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<Book> candidates = bookRepository
                .findByTitleContainingIgnoreCase(requestedTitle)
                .stream()
                .filter(book ->
                        requestedTitle.equals(normalize(book.getTitle())))
                .toList();

        // Without author information, reuse only an unambiguous title match.
        if (requestedAuthors.isEmpty()) {
            return candidates.size() == 1 ? candidates.get(0) : null;
        }

        // When authors are provided, compare normalized author-name sets.
        return candidates.stream()
                .filter(book -> {
                    Set<String> existingAuthors = book.getAuthors()
                            .stream()
                            .map(Author::getName)
                            .map(this::normalize)
                            .collect(Collectors.toSet());

                    return existingAuthors.equals(requestedAuthors);
                })
                .findFirst()
                .orElse(null);
    }

    private BookEdition findMatchingEdition(Book book, NewBookEditionRequestDto request) {

        int providedDetails = 0;

        if (normalize(request.getPublisher()) != null) providedDetails++;
        if (request.getPublicationDate() != null) providedDetails++;
        if (normalize(request.getLanguage()) != null) providedDetails++;
        if (request.getPageCount() != null) providedDetails++;

        // Avoid matching an edition using insufficient information.
        if (providedDetails < 2) {
            return null;
        }

        return bookEditionRepository.findByBookId(book.getId())
                .stream()
                .filter(edition ->
                        (normalize(request.getPublisher()) == null
                                || normalize(request.getPublisher()).equals(
                                normalize(edition.getPublisher())))
                                &&
                                (request.getPublicationDate() == null
                                        || request.getPublicationDate().equals(
                                        edition.getPublicationDate()))
                                &&
                                (normalize(request.getLanguage()) == null
                                        || normalize(request.getLanguage()).equals(
                                        normalize(edition.getLanguage())))
                                &&
                                (request.getPageCount() == null
                                        || request.getPageCount().equals(
                                        edition.getPageCount()))
                )
                .findFirst()
                .orElse(null);
    }


    private Book createBook(NewBookRequestDto request) {

        Book book = new Book();

        book.setTitle(request.getTitle().trim());
        book.setDescription(request.getDescription());
        book.setCoverImageUrl(request.getCoverImageUrl());

        if (request.getGenres() != null) {
            book.setGenres(new HashSet<>(request.getGenres()));
        }

        if (request.getAuthorNames() != null) {
            for (String authorName : request.getAuthorNames()) {

                String normalizedName = normalize(authorName);

                if (normalizedName == null) {
                    continue;
                }

                Author author = authorRepository
                        .findByNameContainingIgnoreCase(normalizedName)
                        .stream()
                        .filter(existing ->
                                normalizedName.equals(normalize(existing.getName())))
                        .findFirst()
                        .orElseGet(() -> {
                            Author newAuthor = new Author();
                            newAuthor.setName(authorName.trim());
                            return authorRepository.save(newAuthor);
                        });

                book.getAuthors().add(author);
            }
        }

        return bookRepository.save(book);
    }

    private BookEdition createEdition(Book book, NewBookEditionRequestDto request, String isbn) {

        BookEdition edition = new BookEdition();

        edition.setBook(book);
        edition.setIsbn(isbn);
        edition.setPublisher(request.getPublisher());
        edition.setPublicationDate(request.getPublicationDate());
        edition.setLanguage(request.getLanguage());
        edition.setPageCount(request.getPageCount());

        return bookEditionRepository.save(edition);
    }


    private String normalize(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public BookCatalogSearchResponseDto getBookDetails(Long bookId) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Book not found")
                );

        return convertToSearchResponseDto(book);
    }


    @Transactional
    public BookCatalogSearchResponseDto updateBook(Long bookId, UpdateBookRequestDto request) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Book not found"));

        book.setTitle(request.getTitle().trim());
        book.setDescription(request.getDescription());
        book.setCoverImageUrl(request.getCoverImageUrl());

        if (request.getGenres() != null) {
            book.setGenres(new HashSet<>(request.getGenres()));
        }

        if (request.getAuthorNames() != null) {

            Set<Author> updatedAuthors = new HashSet<>();

            for (String authorName : request.getAuthorNames()) {

                String normalizedName = normalize(authorName);

                if (normalizedName == null) {
                    continue;
                }

                Author author = authorRepository
                        .findByNameContainingIgnoreCase(normalizedName)
                        .stream()
                        .filter(existing ->
                                normalizedName.equals(normalize(existing.getName())))
                        .findFirst()
                        .orElseGet(() -> {
                            Author newAuthor = new Author();
                            newAuthor.setName(authorName.trim());
                            return authorRepository.save(newAuthor);
                        });

                updatedAuthors.add(author);
            }

            book.setAuthors(updatedAuthors);
        }

        return convertToSearchResponseDto(book);
    }


    @Transactional
    public BookEditionResponseDto updateBookEdition(Long editionId, UpdateBookEditionRequestDto request) {

        BookEdition edition = bookEditionRepository.findById(editionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Book edition not found"));

        if (request.getIsbn() != null && !request.getIsbn().isBlank()) {

            String isbn = request.getIsbn().trim();

            bookEditionRepository.findByIsbn(isbn)
                    .filter(existing -> !existing.getId().equals(editionId))
                    .ifPresent(existing -> {
                        throw new ResourceConflictException(
                                "This ISBN is already associated with another edition"
                        );
                    });

            edition.setIsbn(isbn);

        } else {
            edition.setIsbn(null);
        }

        edition.setIsbn(request.getIsbn());
        edition.setPublisher(request.getPublisher());
        edition.setPublicationDate(request.getPublicationDate());
        edition.setLanguage(request.getLanguage());
        edition.setPageCount(request.getPageCount());
        edition.setCoverImageUrl(request.getCoverImageUrl());

        BookEdition updatedEdition = bookEditionRepository.save(edition);

        return new BookEditionResponseDto(
                updatedEdition.getId(),
                updatedEdition.getIsbn(),
                updatedEdition.getPublisher(),
                updatedEdition.getPublicationDate(),
                updatedEdition.getLanguage(),
                updatedEdition.getPageCount(),
                updatedEdition.getCoverImageUrl()
        );
    }
}
