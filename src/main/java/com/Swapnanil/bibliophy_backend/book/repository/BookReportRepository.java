package com.Swapnanil.bibliophy_backend.book.repository;

import com.Swapnanil.bibliophy_backend.book.entity.BookReport;
import com.Swapnanil.bibliophy_backend.book.entity.BookReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookReportRepository extends JpaRepository<BookReport,Long> {
    List<BookReport> findByBookId(Long bookId);

    List<BookReport> findByReportedById(Long userId);

    List<BookReport> findByStatus(BookReportStatus status);
}
