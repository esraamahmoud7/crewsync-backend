package com.example.Auth.Service.service;

import com.example.Auth.Service.dto.AuthResponse;
import com.example.Auth.Service.dto.LoginRequest;
import com.example.Auth.Service.entity.RefreshToken;
import com.example.Auth.Service.entity.User;
import com.example.Auth.Service.mapper.UserMapper;
import com.example.Auth.Service.repository.RefreshTokenRepository;
import com.example.Auth.Service.repository.UserRepository;
import com.example.Auth.Service.security.JwtService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AuthService {
    @Autowired
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final GoogleTokenService googleTokenService;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.email())
                .orElseThrow(()->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password"
                        )

                );

        System.out.println("Email found: " + user.getEmail());
        System.out.println("Password hash exists: " +
                (user.getPasswordHash() != null));
        System.out.println("Password matches: " +
                passwordEncoder.matches(
                        loginRequest.password(),
                        user.getPasswordHash()
                ));

        if(user.getPasswordHash() == null ||
        !passwordEncoder.matches(loginRequest.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(user.getEmail());

        String refreshToken =
                refreshTokenService.createRefreshToken(user, UUID.randomUUID());

        return new AuthResponse(
                token,
                refreshToken,
                "Bearer",
                jwtService.getExpiration()/1000,
                userMapper.toResponse(user)
        );
    }


    @Transactional
    public AuthResponse googleLogin(String rawIdToken) {

        // 1. Verify the ID token with Google.
        GoogleTokenService.GoogleUserInfo googleUser =
                googleTokenService.verifyToken(rawIdToken);

        // 2. Check whether this Google account is already linked.
        User user = userRepository
                .findByGoogleId(googleUser.googleId())
                .orElse(null);

        if (user == null) {

            // 3. Check whether the email belongs to another account.
            User existingUser = userRepository
                    .findByEmail(googleUser.email())
                    .orElse(null);

            if (existingUser != null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "An account with this email already exists. Please log in using your existing method."
                );
            }

            // 4. Create a new CrewSync user.
            user = new User();

            user.setGoogleId(googleUser.googleId());
            user.setEmail(googleUser.email());
            user.setFullName(googleUser.fullName());
            user.setAvatarUrl(googleUser.avatarUrl());

            // Google has already verified this email.
            user.setEmailVerified(true);
            user.setActive(true);

            // No password is required for Google registration.
            user.setPasswordHash(null);

            user = userRepository.save(user);
        }

        // 5. Check whether the account is active.
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is deactivated"
            );
        }

        // 6. Check email verification.
        if (!Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Email is not verified"
            );
        }

        // 7. Generate CrewSync access and refresh tokens.
        String accessToken = jwtService.generateToken(user.getEmail());

        String refreshToken =
                refreshTokenService.createRefreshToken(user, UUID.randomUUID());

        // 8. Return the same response structure as normal login.
        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getExpiration() / 1000,
                userMapper.toResponse(user)
        );
    }

    public void deactivateAccount(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // 2. Check whether the account is already deactivated.
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Account is already deactivated"
            );
        }

        user.setActive(false);
        userRepository.save(user);

        // Revoke all refresh tokens associated with this user
        List<RefreshToken> activeTokens =
                refreshTokenRepository.findAllByUserAndRevokedFalse(user);


        // 5. Revoke them.
        activeTokens.forEach(token -> token.setRevoked(true));

        refreshTokenRepository.saveAll(activeTokens);
    }



}
