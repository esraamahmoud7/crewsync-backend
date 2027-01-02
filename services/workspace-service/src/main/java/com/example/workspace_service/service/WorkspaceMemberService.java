package com.example.workspace_service.service;

import com.example.workspace_service.dto.requests.ChangeRoleRequest;
import com.example.workspace_service.dto.requests.RemoveMemberRequest;
import com.example.workspace_service.dto.responses.WorkspaceMemberResponse;
import com.example.workspace_service.entity.MemberProfile;
import com.example.workspace_service.entity.WorkspaceMember;
import com.example.workspace_service.enums.MembershipStatus;
import com.example.workspace_service.enums.WorkspaceRole;
import com.example.workspace_service.exception.CannotChangeOwnRoleException;
import com.example.workspace_service.exception.WorkspaceAccessDeniedException;
import com.example.workspace_service.repository.MemberProfileRepository;
import com.example.workspace_service.repository.WorkspaceMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class WorkspaceMemberService {

    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final MemberProfileRepository memberProfileRepository;

    public WorkspaceMemberService(WorkspaceMemberRepository workspaceMemberRepository, MemberProfileRepository memberProfileRepository) {
        this.workspaceMemberRepository = workspaceMemberRepository;
        this.memberProfileRepository = memberProfileRepository;
    }

    public List<WorkspaceMemberResponse> getWorkspaceMembers(UUID workspaceId) {

        // 1. Get all active members of this workspace
        List<WorkspaceMember> members =
                workspaceMemberRepository.findAllByWorkspace_IdAndStatus(
                        workspaceId,
                        MembershipStatus.ACTIVE
                );

        List<UUID> memberIds = members.stream()
                .map(WorkspaceMember::getUserId)
                .collect(Collectors.toList());

        // 3. Get all profiles belonging to these users
        List<MemberProfile> profiles =
                memberProfileRepository.findAllByUserIdIn(memberIds);

        Map<UUID,MemberProfile> profileMap = profiles.stream()
                .collect(Collectors.toMap(MemberProfile::getUserId, p -> p));

        return members.stream()
                .map(member ->{
                    MemberProfile profile = profileMap.get(member.getUserId());

                    return new WorkspaceMemberResponse(
                            member.getId(),
                            workspaceId,
                            member.getUserId(),
                            profile != null ? profile.getFullName() : null,
                            profile != null ? profile.getEmail() : null,
                            profile != null ? profile.getAvatarUrl() : null,
                            member.getRole(),
                            member.getStatus(),
                            member.getJoinedAt()
                    );
                        }
                ).toList();

    }

    public WorkspaceMemberResponse updateMemberRole(
            ChangeRoleRequest request,
            UUID currentUserId
    )
    {
        if (request.memberUserId() == null || request.newRole() == null || currentUserId == null|| request.workspaceId() == null) {
            throw new IllegalArgumentException("All fields are required");
        }

        if (request.newRole() == WorkspaceRole.OWNER) {
            throw new IllegalArgumentException(
                    "Cannot assign OWNER role through this method"
            );
        }

        // 1. Find the current user's membership in this workspace
        WorkspaceMember currentMember =
                workspaceMemberRepository
                        .findByWorkspace_IdAndUserId(request.workspaceId(), currentUserId)
                        .orElseThrow(() ->
                                new WorkspaceAccessDeniedException("You are not a member of this workspace")
                        );

        // Check that the requester is active
        if (currentMember.getStatus() != MembershipStatus.ACTIVE) {
            throw new WorkspaceAccessDeniedException("Your membership is not active");
        }

        //  Check if the current user has permission to change roles
        if (currentMember.getRole() != WorkspaceRole.OWNER &&
                currentMember.getRole() != WorkspaceRole.ADMIN) {
            throw new WorkspaceAccessDeniedException(
                    "Only owners and admins can update the workspace"
            );
        }

        //  Prevent changing your own role
        if (currentUserId.equals(request.memberUserId())) {
            throw new CannotChangeOwnRoleException(
                    "You cannot change your own role"
            );
        }

        //  Find the member whose role is to be changed
        WorkspaceMember targetMember =
                workspaceMemberRepository
                        .findByWorkspace_IdAndUserId(request.workspaceId(), request.memberUserId())
                        .orElseThrow(() ->
                                new WorkspaceAccessDeniedException(
                                        "The member to update is not found in this workspace"                                )
                        );

        //  Check that the target member is active
        if (targetMember.getStatus() != MembershipStatus.ACTIVE) {
            throw new WorkspaceAccessDeniedException("Cannot update an inactive member");
        }

        // 7. Prevent changing the owner's role
        if (targetMember.getRole() == WorkspaceRole.OWNER) {
            throw new WorkspaceAccessDeniedException(
                    "The workspace owner's role cannot be changed"
            );
        }

        //  Only the owner can promote someone to ADMIN
        if (request.newRole() == WorkspaceRole.ADMIN &&
                currentMember.getRole() != WorkspaceRole.OWNER) {
            throw new WorkspaceAccessDeniedException(
                    "Only the workspace owner can assign the ADMIN role"
            );
        }

        //  Update and save the role
        targetMember.setRole(request.newRole());

        WorkspaceMember updatedMember =
                workspaceMemberRepository.save(targetMember);

        // 10. Retrieve the member's profile
        MemberProfile profile =
                memberProfileRepository.findById(request.memberUserId()).orElse(null);

        // 11. Return the updated member information
        return new WorkspaceMemberResponse(
                updatedMember.getId(),
                updatedMember.getUserId(),
                request.workspaceId(),
                profile != null ? profile.getFullName() : null,
                profile != null ? profile.getEmail() : null,
                profile != null ? profile.getAvatarUrl() : null,
                updatedMember.getRole(),
                updatedMember.getStatus(),
                updatedMember.getJoinedAt()
        );
    }

    public void removeMember(
            RemoveMemberRequest request,
            UUID currentUserId
    )
    {
        // 1. Find the user who is performing the action
        WorkspaceMember currentMember =
                workspaceMemberRepository
                        .findByWorkspace_IdAndUserId(request.workspaceId(), currentUserId)
                        .orElseThrow(() ->
                                new WorkspaceAccessDeniedException("You are not a member of this workspace")
                        );

        // 2. Verify that the changer is active
        if (currentMember.getStatus() != MembershipStatus.ACTIVE) {
            throw new WorkspaceAccessDeniedException("Your membership is not active");
        }

        // 3. Verify that the changer is OWNER or ADMIN
        if (currentMember.getRole() != WorkspaceRole.OWNER &&
                currentMember.getRole() != WorkspaceRole.ADMIN) {
            throw new WorkspaceAccessDeniedException("You don't have permission to remove members");
        }

        // 4. Prevent removing yourself through this method
        if (currentUserId.equals(request.memberUserId())) {
            throw new WorkspaceAccessDeniedException("You cannot remove yourself using this method");
        }

        // 5. Find the target member
        WorkspaceMember targetMember =
                workspaceMemberRepository
                        .findByWorkspace_IdAndUserId(request.workspaceId(), request.memberUserId())
                        .orElseThrow(() ->
                                new WorkspaceAccessDeniedException("Member not found in this workspace")
                        );

        // 6. Verify that the target is active
        if (targetMember.getStatus() != MembershipStatus.ACTIVE) {
            throw new WorkspaceAccessDeniedException("Member is already inactive");
        }

        // 7. Prevent removing the workspace owner
        if (targetMember.getRole() == WorkspaceRole.OWNER) {
            throw new WorkspaceAccessDeniedException("The workspace owner cannot be removed");
        }

        // 8. Prevent admins from removing other admins
        if (currentMember.getRole() == WorkspaceRole.ADMIN &&
                targetMember.getRole() == WorkspaceRole.ADMIN) {
            throw new WorkspaceAccessDeniedException("Admins cannot remove other admins");
        }

        // 9. Deactivate the target membership
        targetMember.setStatus(MembershipStatus.INACTIVE);

        workspaceMemberRepository.save(targetMember);
    }

    @Transactional
    public void leaveWorkspace(UUID workspaceId, UUID currentUserId) {

        // 1. Find the current user's membership
        WorkspaceMember member =
                workspaceMemberRepository
                        .findByWorkspace_IdAndUserId(workspaceId, currentUserId)
                        .orElseThrow(() ->
                                new RuntimeException("You are not a member of this workspace")
                        );

        // 2. Check that the membership is active
        if (member.getStatus() != MembershipStatus.ACTIVE) {
            throw new RuntimeException("You are not an active member of this workspace");
        }

        // 3. Prevent the workspace owner from leaving
        if (member.getRole() == WorkspaceRole.OWNER) {
            throw new RuntimeException(
                    "The workspace owner cannot leave before transferring ownership"
            );
        }

        // 4. Deactivate the membership
        member.setStatus(MembershipStatus.INACTIVE);

        workspaceMemberRepository.save(member);
    }
}
