package com.Swapnanil.bibliophy_backend.author.repository;

import com.Swapnanil.bibliophy_backend.author.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuthorRepository extends JpaRepository<Author,Long> {

    List<Author> findByNameContainingIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
