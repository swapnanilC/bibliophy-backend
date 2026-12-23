package com.Swapnanil.bibliophy_backend.book.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


public enum Genre {
    FICTION,
    NON_FICTION,
    FANTASY,
    SCIENCE_FICTION,
    MYSTERY,
    THRILLER,
    HORROR,
    ROMANCE,
    HISTORICAL_FICTION,
    ADVENTURE,
    CONTEMPORARY,
    CLASSIC,
    POETRY,
    DRAMA,
    BIOGRAPHY,
    AUTOBIOGRAPHY,
    MEMOIR,
    HISTORY,
    PHILOSOPHY,
    PSYCHOLOGY,
    SELF_HELP,
    BUSINESS,
    SCIENCE,
    TECHNOLOGY,
    EDUCATION,
    RELIGION,
    GRAPHIC_NOVEL,
    COMICS,
    CHILDREN,
    YOUNG_ADULT,
    OTHER
}
