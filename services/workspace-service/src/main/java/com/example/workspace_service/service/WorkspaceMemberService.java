package com.example.workspace_service.service;

import com.example.workspace_service.entity.WorkspaceMember;
import com.example.workspace_service.repository.WorkspaceMemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkspaceMemberService {

    private final WorkspaceMemberRepository workspaceMemberRepository;

    public WorkspaceMemberService(WorkspaceMemberRepository workspaceMemberRepository) {
        this.workspaceMemberRepository = workspaceMemberRepository;
    }

    List<WorkspaceMember> getWorkspaceMembers() {

    }
}
