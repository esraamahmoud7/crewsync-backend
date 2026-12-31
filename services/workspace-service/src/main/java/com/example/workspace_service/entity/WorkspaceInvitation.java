package com.example.workspace_service.entity;

import com.example.workspace_service.enums.InvitationStatus;
import com.example.workspace_service.enums.WorkspaceRole;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "workspace_invitations",
        indexes = {
                @Index(name = "idx_invitation_email", columnList = "email")
        }
)
@Data
@NoArgsConstructor
public class WorkspaceInvitation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workspace_id", nullable = false)
    private Workspace workspace;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WorkspaceRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvitationStatus status;

    @Column(nullable = false, updatable = false)
    private UUID invitedBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant acceptedAt;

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
