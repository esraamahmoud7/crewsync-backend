package com.example.Auth.Service.repository;

import com.example.Auth.Service.entity.PasswordResetToken;
import com.example.Auth.Service.entity.RefreshToken;
import com.example.Auth.Service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);
    List<PasswordResetToken> findAllByUserAndUsedFalse(User user);
//    List<RefreshToken> findAllByUserAndRevokedFalse(User user);
}
