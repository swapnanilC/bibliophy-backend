package com.Swapnanil.bibliophy_backend.library.dto;

import com.Swapnanil.bibliophy_backend.library.entity.Ownership;
import com.Swapnanil.bibliophy_backend.library.entity.ReadingStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UpdateLibraryBookRequestDto {
    @NotNull
    private ReadingStatus readingStatus;

    @NotNull
    private Ownership ownershipType;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer progressPercentage;

    private LocalDate startedAt;

    private LocalDate completedAt;
}
