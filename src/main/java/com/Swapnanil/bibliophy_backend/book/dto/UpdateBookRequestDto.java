package com.Swapnanil.bibliophy_backend.book.dto;

import com.Swapnanil.bibliophy_backend.book.entity.Genre;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class UpdateBookRequestDto {

    @NotBlank
    @Size(max = 300)
    private String title;

    @Size(max = 1000)
    private String description;

    @Size(max = 500)
    private String coverImageUrl;

    private Set<Genre> genres;

    private Set<String> authorNames;
}
