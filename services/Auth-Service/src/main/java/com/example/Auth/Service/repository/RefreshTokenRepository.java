package com.example.Auth.Service.repository;

import com.example.Auth.Service.entity.RefreshToken;
import com.example.Auth.Service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    List<RefreshToken> findAllByTokenFamilyIdAndRevokedFalse(
            UUID tokenFamilyId
    );

    List<RefreshToken> findAllByUserAndRevokedFalse(User user);

}
