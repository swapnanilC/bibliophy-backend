package com.Swapnanil.bibliophy_backend.book.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;


    @Getter
    @AllArgsConstructor
    public class BookEditionResponseDto {

        private Long id;
        private String isbn;
        private String publisher;
        private LocalDate publicationDate;
        private String language;
        private Integer pageCount;
        private String coverImageUrl;
    }

