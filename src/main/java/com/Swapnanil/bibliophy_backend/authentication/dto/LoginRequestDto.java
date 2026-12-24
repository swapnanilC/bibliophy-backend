package com.Swapnanil.bibliophy_backend.authentication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LoginRequestDto {
    @NotBlank
    @Size(max = 150)
    private String identifier;

    @NotBlank
    @Size(min = 8, max = 100)
    private String password;
}
