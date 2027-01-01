package com.example.workspace_service.repository;

import com.example.workspace_service.entity.MemberProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberProfileRepository extends JpaRepository<MemberProfile, UUID> {

    Optional<MemberProfile> findByEmail(String email);

    boolean existsByEmail(String email);

    List<MemberProfile> findAllByUserIdIn(
            Collection<UUID> userIds
    );
}
