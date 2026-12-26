package com.Swapnanil.bibliophy_backend.book.dto;

import com.Swapnanil.bibliophy_backend.book.entity.Genre;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.Set;

@Getter
@AllArgsConstructor
public class BookCatalogSearchResponseDto {

    private Long id;
    private String title;
    private String description;
    private String coverImageUrl;
    private Set<String> authors;
    private Set<Genre> genres;
    private List<BookEditionResponseDto> editions;
}
