package com.example.workspace_service.entity;

import com.example.workspace_service.enums.InvitationStatus;
import com.example.workspace_service.enums.WorkspaceRole;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "invitations")
@Data
@NoArgsConstructor
public class WorkspaceInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workspace_id", nullable = false)
    private Workspace workspace;

    @Column(
            name = "invited_by",
            nullable = false,
            updatable = false,
            columnDefinition = "BINARY(16)"
    )
    private UUID invitedBy;

    @Column(nullable = false, length = 255)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WorkspaceRole role;

    @Column(
            name = "token_hash",
            nullable = false,
            unique = true,
            length = 255
    )
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InvitationStatus status;

    @Column(
            name = "expires_at",
            nullable = false,
            columnDefinition = "TIMESTAMP(6)"
    )
    private Instant expiresAt;

    @Column(
            name = "accepted_by",
            columnDefinition = "BINARY(16)"
    )
    private UUID acceptedBy;

    @Column(
            name = "accepted_at",
            columnDefinition = "TIMESTAMP(6)"
    )
    private Instant acceptedAt;

    @Column(
            name = "revoked_at",
            columnDefinition = "TIMESTAMP(6)"
    )
    private Instant revokedAt;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false,
            columnDefinition = "TIMESTAMP(6)"
    )
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();

        if (role == null) {
            role = WorkspaceRole.MEMBER;
        }

        if (status == null) {
            status = InvitationStatus.PENDING;
        }
    }
}