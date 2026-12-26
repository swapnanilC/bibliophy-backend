package com.Swapnanil.bibliophy_backend.library.dto;

import com.Swapnanil.bibliophy_backend.library.entity.Ownership;
import com.Swapnanil.bibliophy_backend.library.entity.ReadingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class LibraryBookResponseDto {

    private Long id;
    private Long bookId;
    private Long editionId;
    private String title;
    private String coverImageUrl;
    private String isbn;
    private String publisher;
    private ReadingStatus readingStatus;
    private Ownership ownershipType;
    private Integer progressPercentage;
    private LocalDate startedAt;
    private LocalDate completedAt;
    private Instant addedAt;
    private Instant updatedAt;
}
