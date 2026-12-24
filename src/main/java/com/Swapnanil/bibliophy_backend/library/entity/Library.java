package com.Swapnanil.bibliophy_backend.library.entity;

import com.Swapnanil.bibliophy_backend.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "libraries")
public class Library {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true
    )
    private User user;

    @OneToMany(
            mappedBy = "library",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<LibraryBook> books = new ArrayList<>();

    public void addBook(LibraryBook libraryBook) {
        books.add(libraryBook);
        libraryBook.setLibrary(this);
    }

    public void removeBook(LibraryBook libraryBook) {
        books.remove(libraryBook);
        libraryBook.setLibrary(null);
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
