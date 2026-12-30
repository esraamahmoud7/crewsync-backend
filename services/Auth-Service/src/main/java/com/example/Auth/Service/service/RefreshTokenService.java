package com.example.Auth.Service.service;

import com.example.Auth.Service.entity.RefreshToken;
import com.example.Auth.Service.entity.User;
import com.example.Auth.Service.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class RefreshTokenService {
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    private static final long REFRESH_TOKEN_DAYS = 7;

    private final SecureRandom secureRandom = new SecureRandom();

    public record RefreshResult(String email, String refreshToken) {}

    private String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64
                .getEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // Hash the token using SHA-256
    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not hash refresh token", e
            );
        }
    }

    @Transactional
//    public String createRefreshToken(User user) {
//        return createRefreshToken(user, UUID.randomUUID());
//    }
    String createRefreshToken(User user, UUID familyId) {

        String rawToken = generateToken();

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiryDate(
                Instant.now().plus(REFRESH_TOKEN_DAYS, ChronoUnit.DAYS)
        );
        refreshToken.setRevoked(false);
        refreshToken.setTokenFamilyId(familyId);


        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional
    public RefreshResult  rotateRefreshToken(String rawToken) {
        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHash(hashToken(rawToken))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid refresh token"
                ));



        // Detect reuse of an already revoked token
        if (oldToken.isRevoked()) {

            revokeTokenFamily(oldToken.getTokenFamilyId());

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token reuse detected. Session revoked."
            );
        }

        if (!oldToken.getExpiryDate().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token expired"
            );
        }

        User user = oldToken.getUser();

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Account is deactivated"
            );
        }

        oldToken.setRevoked(true);
        refreshTokenRepository.save(oldToken);

        String newRefreshToken = createRefreshToken(
                user,
                oldToken.getTokenFamilyId()
        );

        return new RefreshResult(
                user.getEmail(),
                newRefreshToken
        );

    }


    @Transactional
    public void revokeTokenFamily(UUID familyId) {

        List<RefreshToken> activeTokens =
                refreshTokenRepository
                        .findAllByTokenFamilyIdAndRevokedFalse(familyId);

        activeTokens.forEach(token -> token.setRevoked(true));

        refreshTokenRepository.saveAll(activeTokens);
    }


    @Transactional
    public void revokeRefreshToken(String rawToken)
    {

        RefreshToken token = refreshTokenRepository.findByTokenHash(hashToken(rawToken))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid refresh token"
                ));

        if (token.isRevoked()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token already revoked"
            );
        }

        token.setRevoked(true);

        refreshTokenRepository.save(token);
    }

}
