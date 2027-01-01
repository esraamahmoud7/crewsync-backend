package com.example.workspace_service.mapper;

import com.example.workspace_service.dto.requests.CreateWorkspaceRequest;
import com.example.workspace_service.dto.requests.UpdateWorkspaceRequest;
import com.example.workspace_service.dto.responses.WorkspaceResponse;
import com.example.workspace_service.entity.Workspace;
import org.mapstruct.*;


@Mapper(componentModel = "spring")
public interface WorkspaceMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Workspace toEntity(CreateWorkspaceRequest request);
    WorkspaceResponse toResponse(Workspace workspace);

    // Without ignoring null values, in case corresponding fields isn't passed
    @BeanMapping(
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            UpdateWorkspaceRequest request,
            @MappingTarget Workspace workspace
    );
}
