package com.example.base_spring_boot.models.services.impl;

import com.example.base_spring_boot.exceptions.HttpBadRequestException;
import com.example.base_spring_boot.exceptions.HttpNotFoundException;
import com.example.base_spring_boot.models.entities.RefreshToken;
import com.example.base_spring_boot.models.entities.User;
import com.example.base_spring_boot.models.repositories.IUserRepository;
import com.example.base_spring_boot.models.repositories.RefreshTokenRepository;
import com.example.base_spring_boot.models.services.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl
        implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final IUserRepository userRepository;

    @Value("${jwt.expired.refresh}")
    private Long refreshExpired;

    @Override
    public RefreshToken createRefreshToken(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new HttpNotFoundException("User not found"));

        RefreshToken token = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(
                        Instant.now().plusMillis(refreshExpired)
                )
                .revoked(false)
                .build();

        return refreshTokenRepository.save(token);
    }

    @Override
    public RefreshToken verifyExpiration(
            RefreshToken token) {

        if (token.getExpiryDate().isBefore(Instant.now())) {

            refreshTokenRepository.delete(token);

            throw new HttpBadRequestException(
                    "Refresh token expired"
            );
        }

//        if (Boolean.TRUE.equals(token.getRevoked())) {
//            throw new HttpBadRequestException(
//                    "Refresh token revoked"
//            );
//        }

        if (token.getRevoked())
        {
            throw new HttpBadRequestException("Refresh token revoked");
        }

        return token;
    }

    @Override
    public RefreshToken findByToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new HttpNotFoundException(
                                "Refresh token not found"
                        ));
    }

    @Override
        public void revokeAllUserTokens(User user) {
//        refreshTokenRepository.deleteByUser(user);
        refreshTokenRepository.revokeAllByUserId(user.getId());
    }
}
