package com.Swapnanil.bibliophy_backend.book.repository;

import com.Swapnanil.bibliophy_backend.book.entity.BookEdition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookEditionRepository extends JpaRepository<BookEdition, Long> {

    Optional<BookEdition> findByIsbn(String isbn);

    List<BookEdition> findByBookId(Long bookId);

    boolean existsByIsbn(String isbn);
}
