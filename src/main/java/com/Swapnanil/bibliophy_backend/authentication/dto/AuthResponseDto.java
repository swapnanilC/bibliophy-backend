package com.Swapnanil.bibliophy_backend.authentication.dto;

public record AuthResponseDto(
        String accessToken,
        String refreshToken,
        String tokenType,
        long accessTokenExpiresIn
) {
}
