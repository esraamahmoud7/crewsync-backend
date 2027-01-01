package com.example.workspace_service.service;

import com.example.workspace_service.dto.requests.CreateWorkspaceRequest;
import com.example.workspace_service.dto.requests.UpdateWorkspaceRequest;
import com.example.workspace_service.dto.responses.WorkspaceResponse;
import com.example.workspace_service.entity.Workspace;
import com.example.workspace_service.entity.WorkspaceMember;
import com.example.workspace_service.enums.MembershipStatus;
import com.example.workspace_service.enums.WorkspaceRole;
import com.example.workspace_service.exception.WorkspaceAccessDeniedException;
import com.example.workspace_service.exception.WorkspaceNotFoundException;
import com.example.workspace_service.mapper.WorkspaceMapper;
import com.example.workspace_service.repository.WorkspaceMemberRepository;
import com.example.workspace_service.repository.WorkspaceRepository;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class WorkspaceService {
    @Autowired
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final WorkspaceMapper workspaceMapper;

    public WorkspaceService(WorkspaceRepository workspaceRepository, WorkspaceMemberRepository workspaceMemberRepository, WorkspaceMapper workspaceMapper) {
        this.workspaceRepository = workspaceRepository;
        this.workspaceMemberRepository = workspaceMemberRepository;
        this.workspaceMapper = workspaceMapper;
    }

    @Transactional
    public WorkspaceResponse createWorkspace(CreateWorkspaceRequest request, UUID currentUserId)
    {
        Workspace workspace = workspaceMapper.toEntity(request);

        workspace.setCreatedBy(currentUserId);
        workspace.setStatus("ACTIVE");

        Workspace savedWorkspace =
                workspaceRepository.save(workspace);

        WorkspaceMember owner = new WorkspaceMember();

        owner.setWorkspace(savedWorkspace);
        owner.setUserId(currentUserId);
        owner.setRole(WorkspaceRole.OWNER);
        owner.setStatus(MembershipStatus.ACTIVE);

        workspaceMemberRepository.save(owner);

        return workspaceMapper.toResponse(savedWorkspace);
    }

    public WorkspaceResponse getWorkspaceById(UUID workspaceId,UUID currentUserId)
    {
        Workspace workspace = workspaceRepository
                .findById(workspaceId)
                .orElseThrow(() ->
                        new WorkspaceNotFoundException(
                                "Workspace not found with id: " + workspaceId
                        )
                );

        boolean isMember = workspaceMemberRepository
                .existsByWorkspaceIdAndUserIdAndStatus(
                        workspaceId,
                        currentUserId,
                        MembershipStatus.ACTIVE
                );

        if (!isMember) {
            throw new WorkspaceAccessDeniedException(
                    "Access denied to workspace with id: " + workspaceId
            );
        }

        return workspaceMapper.toResponse(workspace);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceResponse> getMyWorkspaces(UUID currentUserId) {
        // use the workspaceMemberRepository to find all active memberships for the current user
        //all memberships that this user has whatever the role
        List<WorkspaceMember> memberships =
                workspaceMemberRepository.findAllByUserIdAndStatus(
                        currentUserId,
                        MembershipStatus.ACTIVE
                );

        return memberships.stream()
                .map(WorkspaceMember::getWorkspace)
                .map(workspaceMapper::toResponse)
                .toList();
    }

    public WorkspaceResponse updateWorkspace(
            UUID workspaceId,
            UpdateWorkspaceRequest request,
            UUID currentUserId
    ) {

        Workspace workspace = workspaceRepository
                .findById(workspaceId)
                .orElseThrow(() ->
                        new WorkspaceNotFoundException(
                                "Workspace not found with id: " + workspaceId
                        )
                );

        WorkspaceMember member = workspaceMemberRepository
                .findByWorkspaceIdAndUserIdAndStatus(
                        workspaceId,
                        currentUserId,
                        MembershipStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new WorkspaceAccessDeniedException(
                                "You are not an active member of this workspace"
                        )
                );

        if (member.getRole() != WorkspaceRole.OWNER
                && member.getRole() != WorkspaceRole.ADMIN) {

            throw new WorkspaceAccessDeniedException(
                    "Only owners and admins can update the workspace"
            );
        }

        workspaceMapper.updateEntity(request, workspace);

        Workspace updatedWorkspace =
                workspaceRepository.save(workspace);

        return workspaceMapper.toResponse(updatedWorkspace);

    }
}
