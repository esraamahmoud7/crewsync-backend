package com.example.workspace_service.repository;

import com.example.workspace_service.entity.WorkspaceMember;
import com.example.workspace_service.enums.MembershipStatus;
import com.example.workspace_service.enums.WorkspaceRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, UUID> {

    boolean existsByWorkspace_IdAndUserId(
            UUID workspaceId,
            UUID userId
    );

    List<WorkspaceMember> findAllByWorkspace_IdAndStatus(
            UUID workspaceId,
            MembershipStatus status
    );

    List<WorkspaceMember> findAllByUserIdAndStatus(
            UUID userId,
            MembershipStatus status
    );

    long countByWorkspace_IdAndStatus(
            UUID workspaceId,
            MembershipStatus status
    );

    boolean existsByWorkspaceIdAndUserIdAndStatus(
            UUID workspaceId,
            UUID userId,
            MembershipStatus status
    );
    Optional<WorkspaceMember>
    findByWorkspaceIdAndUserIdAndStatus(
            UUID workspaceId,
            UUID userId,
            MembershipStatus status
    );

    Optional<WorkspaceMember> findByWorkspace_IdAndUserId(
            UUID workspaceId,
            UUID userId
    );
}
