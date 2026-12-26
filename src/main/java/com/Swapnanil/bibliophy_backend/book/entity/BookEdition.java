package com.Swapnanil.bibliophy_backend.book.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "book_editions",
        indexes = {
                @Index(name = "idx_book_edition_isbn", columnList = "isbn")
        }
)
public class BookEdition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Size(max = 13)
    @Column(length = 13, unique = true)
    private String isbn;

    @Size(max = 150)
    @Column(length = 150)
    private String publisher;

    @Size(max = 500)
    @Column(length = 500)
    private String coverImageUrl;

    private LocalDate publicationDate;

    @Size(max = 50)
    @Column(length = 50)
    private String language;

    @Min(1)
    private Integer pageCount;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
