package com.Swapnanil.bibliophy_backend.authentication.service;

import com.Swapnanil.bibliophy_backend.authentication.dto.AuthResponseDto;
import com.Swapnanil.bibliophy_backend.authentication.dto.LoginRequestDto;
import com.Swapnanil.bibliophy_backend.authentication.dto.RegisterRequestDto;
import com.Swapnanil.bibliophy_backend.authentication.entity.RefreshToken;
import com.Swapnanil.bibliophy_backend.authentication.repository.RefreshTokenRepository;
import com.Swapnanil.bibliophy_backend.authentication.security.CustomUserDetails;
import com.Swapnanil.bibliophy_backend.authentication.security.JwtProperties;
import com.Swapnanil.bibliophy_backend.authentication.security.JwtService;
import com.Swapnanil.bibliophy_backend.common.exception.ResourceConflictException;
import com.Swapnanil.bibliophy_backend.user.entity.User;
import com.Swapnanil.bibliophy_backend.user.entity.UserRole;
import com.Swapnanil.bibliophy_backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final JwtProperties jwtProperties;

    @Transactional
    public void register(RegisterRequestDto request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResourceConflictException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceConflictException("Email is already registered");
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of(UserRole.READER));

        userRepository.save(user);
    }

    @Transactional
    public AuthResponseDto login(LoginRequestDto request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getIdentifier(),
                        request.getPassword()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(userDetails);

        String refreshToken = refreshTokenService.createRefreshToken(userDetails);

        return new AuthResponseDto(
                accessToken,
                refreshToken,
                "Bearer",
                jwtProperties.accessTokenExpiration()
        );
    }

    @Transactional
    public AuthResponseDto refreshAccessToken(String rawRefreshToken) {

        RefreshToken existingToken = refreshTokenService.verifyRefreshToken(rawRefreshToken);

        CustomUserDetails userDetails = new CustomUserDetails(existingToken.getUser());

        String newAccessToken = jwtService.generateAccessToken(userDetails);

        String newRefreshToken =
                refreshTokenService.rotateRefreshToken(existingToken);

        return new AuthResponseDto(
                newAccessToken,
                newRefreshToken,
                "Bearer",
                jwtProperties.accessTokenExpiration()
        );
    }

    @Transactional
    public void logout(String rawRefreshToken) {

        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(rawRefreshToken);

        refreshTokenService.revokeToken(refreshToken);
    }



}
