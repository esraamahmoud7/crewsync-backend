
package com.example.Auth.Service.service;

import com.example.Auth.Service.dto.ResetPasswordRequest;
import com.example.Auth.Service.entity.PasswordResetToken;
import com.example.Auth.Service.entity.RefreshToken;
import com.example.Auth.Service.entity.User;
import com.example.Auth.Service.exceptions.UserNotFoundException;
import com.example.Auth.Service.repository.PasswordResetTokenRepository;
import com.example.Auth.Service.repository.RefreshTokenRepository;
import com.example.Auth.Service.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final PasswordEncoder encoder;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.password-reset-url}")
    private String passwordResetUrl;

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not hash password reset token", e
            );
        }
    }

    public String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    @Transactional
    public void forgotPassword(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        // Invalidate previous unused reset tokens.
        List<PasswordResetToken> tokens =
                tokenRepository.findAllByUserAndUsedFalse(user);

        tokens.forEach(token -> token.setUsed(true));
        tokenRepository.saveAll(tokens);

        // Generate a new token.
        String rawToken = generateToken();

        PasswordResetToken passwordResetToken =
                new PasswordResetToken();

        passwordResetToken.setUser(user);
        passwordResetToken.setTokenHash(hashToken(rawToken));
        passwordResetToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(15)
        );

        tokenRepository.save(passwordResetToken);

        // Send the raw token to the user's email.
        sendPasswordResetEmail(user, rawToken);
    }

    public void sendPasswordResetEmail(User user, String rawToken) {

        String resetLink = passwordResetUrl + "?token=" + rawToken;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Reset your CrewSync password");

        message.setText(
                "Hello,\n\n" +
                        "We received a request to reset your CrewSync password.\n\n" +
                        "Use the following link to reset it:\n" +
                        resetLink + "\n\n" +
                        "This link expires in 15 minutes.\n\n" +
                        "If you did not request a password reset, you can ignore this email."
        );

        mailSender.send(message);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHash(hashToken(request.token()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid or expired password reset token"
                ));

        // Check whether the token was already used or has expired.
        if (resetToken.isUsed() ||
                !resetToken.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid or expired password reset token"
            );
        }

        // Get the user associated with this token.
        User user = resetToken.getUser();

        // Encode and save the new password.
        user.setPasswordHash(encoder.encode(request.newPassword()));
        userRepository.save(user);

        // Mark this token as used.
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        // Invalidate all other unused reset tokens.
        List<PasswordResetToken> otherTokens =
                tokenRepository.findAllByUserAndUsedFalse(user);

        otherTokens.forEach(token -> token.setUsed(true));
        tokenRepository.saveAll(otherTokens);

        // Revoke all active refresh tokens.
        List<RefreshToken> activeRefreshTokens =
                refreshTokenRepository.findAllByUserAndRevokedFalse(user);

        activeRefreshTokens.forEach(token -> token.setRevoked(true));
        refreshTokenRepository.saveAll(activeRefreshTokens);
    }
}
