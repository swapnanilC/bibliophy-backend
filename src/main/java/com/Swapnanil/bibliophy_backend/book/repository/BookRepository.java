package com.Swapnanil.bibliophy_backend.book.repository;

import com.Swapnanil.bibliophy_backend.book.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);

    @Query("""
        SELECT DISTINCT b
        FROM Book b
        LEFT JOIN b.authors a
        WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(a.name) LIKE LOWER(CONCAT('%', :query, '%'))
        """)
    List<Book> searchByTitleOrAuthor(@Param("query") String query);
}
