package com.example.workspace_service.repository;

import com.example.workspace_service.entity.WorkspaceInvitation;
import com.example.workspace_service.enums.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkspaceInvitationRepository extends JpaRepository<WorkspaceInvitation, UUID> {
    Optional<WorkspaceInvitation> findByTokenHash(
            String tokenHash
    );

    boolean existsByWorkspace_IdAndEmailAndStatus(
            UUID workspaceId,
            String email,
            InvitationStatus status
    );

    Optional<WorkspaceInvitation>
    findByWorkspace_IdAndEmailAndStatus(
            UUID workspaceId,
            String email,
            InvitationStatus status
    );

    List<WorkspaceInvitation> findAllByWorkspace_IdAndStatus(
            UUID workspaceId,
            InvitationStatus status
    );

    List<WorkspaceInvitation> findAllByEmailAndStatus(
            String email,
            InvitationStatus status
    );

    List<WorkspaceInvitation> findAllByStatusAndExpiresAtBefore(
            InvitationStatus status,
            Instant currentTime
    );
}
