package com.Swapnanil.bibliophy_backend.library.repository;

import com.Swapnanil.bibliophy_backend.library.entity.LibraryBook;
import com.Swapnanil.bibliophy_backend.library.entity.ReadingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LibraryBookRepository extends JpaRepository<LibraryBook, Long> {
    List<LibraryBook> findByLibraryId(Long libraryId);

    List<LibraryBook> findByLibraryIdAndReadingStatus(Long libraryId, ReadingStatus readingStatus);

    Optional<LibraryBook> findByLibraryIdAndEditionId(Long libraryId, Long editionId);

    boolean existsByLibraryIdAndEditionId(Long libraryId, Long editionId);

    Optional<LibraryBook> findByIdAndLibraryId(Long id, Long libraryId);
}
