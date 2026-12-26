package com.Swapnanil.bibliophy_backend.book.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter

public class UpdateBookEditionRequestDto {

    @Size(max = 13)
    private String isbn;

    @Size(max = 150)
    private String publisher;

    private LocalDate publicationDate;

    @Size(max = 50)
    private String language;

    @Min(1)
    private Integer pageCount;

    @Size(max = 500)
    private String coverImageUrl;
}
