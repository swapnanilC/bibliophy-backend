package com.Swapnanil.bibliophy_backend.library.dto;

import com.Swapnanil.bibliophy_backend.library.entity.Ownership;
import com.Swapnanil.bibliophy_backend.library.entity.ReadingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class AddBookToLibraryRequestDto {
    @NotNull
    private Long bookId;

    @NotNull
    private ReadingStatus readingStatus;

    @NotNull
    private Ownership ownershipType;
}
