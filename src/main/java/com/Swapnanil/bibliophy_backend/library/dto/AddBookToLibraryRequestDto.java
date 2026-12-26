package com.Swapnanil.bibliophy_backend.library.dto;

import com.Swapnanil.bibliophy_backend.book.dto.NewBookRequestDto;
import com.Swapnanil.bibliophy_backend.library.entity.Ownership;
import com.Swapnanil.bibliophy_backend.library.entity.ReadingStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddBookToLibraryRequestDto {

    private Long editionId;

    @Valid
    private NewBookRequestDto newBook;

    @NotNull
    private ReadingStatus readingStatus;

    @NotNull
    private Ownership ownershipType;
}
