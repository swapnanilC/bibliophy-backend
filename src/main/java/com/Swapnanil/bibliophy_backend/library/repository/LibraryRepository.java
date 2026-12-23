package com.Swapnanil.bibliophy_backend.library.repository;

import com.Swapnanil.bibliophy_backend.library.entity.Library;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LibraryRepository extends JpaRepository<Library,Long> {
    Optional<Library> findByUserId(Long userId);

    boolean existsByUserId(Long userId);
}
