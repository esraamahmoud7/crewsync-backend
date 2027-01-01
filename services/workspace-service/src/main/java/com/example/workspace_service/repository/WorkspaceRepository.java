package com.example.workspace_service.repository;

import com.example.workspace_service.entity.Workspace;
import com.example.workspace_service.entity.WorkspaceMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
    List<Workspace> findAllByCreatedBy(UUID createdBy);

    List<Workspace> findAllByStatus(String status);
}
