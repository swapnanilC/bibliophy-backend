package com.Swapnanil.bibliophy_backend.authentication.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class LogoutRequestDto {

    @NotBlank
    private String refreshToken;
}
