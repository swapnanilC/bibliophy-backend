package com.Swapnanil.bibliophy_backend.book.repository;

import com.Swapnanil.bibliophy_backend.book.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);
}
