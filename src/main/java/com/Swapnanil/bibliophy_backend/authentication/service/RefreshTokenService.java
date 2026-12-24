package com.Swapnanil.bibliophy_backend.authentication.service;

import com.Swapnanil.bibliophy_backend.authentication.entity.RefreshToken;
import com.Swapnanil.bibliophy_backend.authentication.repository.RefreshTokenRepository;
import com.Swapnanil.bibliophy_backend.authentication.security.CustomUserDetails;
import com.Swapnanil.bibliophy_backend.authentication.security.JwtProperties;
import com.Swapnanil.bibliophy_backend.authentication.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    @Transactional
    public String createRefreshToken(CustomUserDetails userDetails) {

        String rawToken = jwtService.generateRefreshToken(userDetails);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(userDetails.getUser());
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiresAt(
                Instant.now().plusMillis(
                        jwtProperties.refreshTokenExpiration()
                )
        );

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional(readOnly = true)
    public RefreshToken verifyRefreshToken(String rawToken) {

        if (!jwtService.isRefreshTokenValid(rawToken)) {
            throw new org.springframework.security.authentication.BadCredentialsException(
                    "Invalid refresh token"
            );
        }

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new org.springframework.security.authentication.BadCredentialsException(
                                "Refresh token not found"
                        )
                );

        if (refreshToken.isRevoked()
                || !refreshToken.getExpiresAt().isAfter(Instant.now())
                || !jwtService.extractUsername(rawToken)
                .equals(refreshToken.getUser().getUsername())) {

            throw new org.springframework.security.authentication.BadCredentialsException(
                    "Refresh token is invalid or expired"
            );
        }

        return refreshToken;
    }

    @Transactional
    public void revokeToken(RefreshToken refreshToken) {
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public String rotateRefreshToken(String rawToken) {

        RefreshToken existingToken = verifyRefreshToken(rawToken);

        revokeToken(existingToken);

        CustomUserDetails userDetails =
                new CustomUserDetails(existingToken.getUser());

        return createRefreshToken(userDetails);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }
}
