package com.Swapnanil.bibliophy_backend.authentication.security;


import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Service

public class JwtService {
    private final SecretKey signingKey;
    private final JwtProperties jwtProperties;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;

        byte[] keyBytes = Base64.getUrlDecoder()
                .decode(jwtProperties.secret());

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(CustomUserDetails userDetails) {

        Instant now = Instant.now();
        Instant expiration = now.plusMillis(
                jwtProperties.accessTokenExpiration()
        );

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("tokenType", "access")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(signingKey)
                .compact();
    }

    public String generateRefreshToken(CustomUserDetails userDetails) {

        Instant now = Instant.now();
        Instant expiration = now.plusMillis(
                jwtProperties.refreshTokenExpiration()
        );

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("tokenType", "refresh")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean isTokenValid(String token, CustomUserDetails userDetails) {
        try {
            String username = extractUsername(token);

            return username.equals(userDetails.getUsername())
                    && isAccessToken(token);

        } catch (io.jsonwebtoken.JwtException
                 | IllegalArgumentException exception) {
            return false;
        }
    }

    public boolean isRefreshTokenValid(String token) {
        try {
            String tokenType = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .get("tokenType", String.class);

            return "refresh".equals(tokenType);

        } catch (io.jsonwebtoken.JwtException
                 | IllegalArgumentException exception) {
            return false;
        }
    }

    private boolean isAccessToken(String token) {
        String tokenType = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("tokenType", String.class);

        return "access".equals(tokenType);
    }


}
