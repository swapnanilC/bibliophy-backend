package com.Swapnanil.bibliophy_backend.library.entity;

import com.Swapnanil.bibliophy_backend.book.entity.Book;
import com.Swapnanil.bibliophy_backend.book.entity.BookEdition;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(
        name = "library_books",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_library_edition",
                        columnNames = {"library_id", "edition_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class LibraryBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "library_id", nullable = false)
    private Library library;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "edition_id", nullable = false)
    private BookEdition edition;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReadingStatus readingStatus = ReadingStatus.WANT_TO_READ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Ownership ownershipType = Ownership.UNKNOWN;

    @Min(0)
    @Max(100)
    @Column(nullable = false)
    private Integer progressPercentage = 0;

    private LocalDate startedAt;

    private LocalDate completedAt;

    @Column(nullable = false, updatable = false)
    private Instant addedAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        addedAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
