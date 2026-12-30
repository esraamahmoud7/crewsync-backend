package com.example.Auth.Service.controller;

import com.example.Auth.Service.dto.*;
import com.example.Auth.Service.security.JwtService;
import com.example.Auth.Service.service.AuthService;
import com.example.Auth.Service.service.EmailVerificationService;
import com.example.Auth.Service.service.PasswordResetService;
import com.example.Auth.Service.service.RefreshTokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordResetService passwordResetService;

    public AuthController(RefreshTokenService refreshTokenService, JwtService jwtService, EmailVerificationService emailVerificationService, PasswordResetService passwordResetService) {
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
        this.emailVerificationService = emailVerificationService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        System.out.println("LOGIN CONTROLLER REACHED");

        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @RequestBody RefreshRequest request) {

        var result = refreshTokenService.rotateRefreshToken(request.refreshToken());

        String newAccessToken = jwtService.generateToken(result.email());

        return ResponseEntity.ok(
                new TokenResponse(
                        newAccessToken,
                        result.refreshToken()
                )
        );

    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestBody RefreshRequest request) {

        refreshTokenService.revokeRefreshToken(request.refreshToken());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/verify")
    public ResponseEntity<String> verify(@RequestParam String token)
    {
        emailVerificationService.VerifyEmail(token);
        return ResponseEntity.ok("Email verified successfully");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        passwordResetService.forgotPassword(request.email());

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "If the account exists, a password reset email has been sent."
                )
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(request);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Password has been reset successfully."
                )
        );
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<Map<String, String>> resendVerificationEmail(
            @Valid @RequestBody ForgotPasswordRequest request
    ){
        emailVerificationService.resendVerificationEmail(request.email());

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Email verification email has been sent."
                )
        );
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleLogin(
            @Valid @RequestBody GoogleLoginRequest request) {

        AuthResponse response =
                authService.googleLogin(request.idToken());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/deactivate")
    public ResponseEntity<Void> deactivateAccount(
            @AuthenticationPrincipal String email) {

        authService.deactivateAccount(email);

        return ResponseEntity.noContent().build();
    }

}
