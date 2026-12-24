package com.Swapnanil.bibliophy_backend.library.dto;

import com.Swapnanil.bibliophy_backend.library.entity.Ownership;
import com.Swapnanil.bibliophy_backend.library.entity.ReadingStatus;

import java.time.Instant;
import java.time.LocalDate;

public record LibraryBookResponseDto(
        Long id,
        Long bookId,
        String bookTitle,
        ReadingStatus readingStatus,
        Ownership ownershipType,
        Integer progressPercentage,
        LocalDate startedAt,
        LocalDate completedAt,
        Instant addedAt,
        Instant updatedAt
) {
}
