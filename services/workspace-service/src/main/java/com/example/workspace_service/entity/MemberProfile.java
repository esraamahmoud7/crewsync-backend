package com.example.workspace_service.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Data
@Table(name = "member_profiles")
@NoArgsConstructor
public class MemberProfile {

    @Id
    @Column(
            name = "user_id",
            columnDefinition = "BINARY(16)"
    )
    private UUID userId;

    @Column(
            name = "full_name",
            nullable = false,
            length = 255
    )
    private String fullName;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(
            name = "updated_at",
            nullable = false,
            columnDefinition = "TIMESTAMP(6)"
    )
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void updateTimestamp() {
        updatedAt = Instant.now();
    }
}