package com.example.kanban_backend.dto.workspace;

import com.example.kanban_backend.domain.WorkspaceRole;

import jakarta.validation.constraints.NotNull;

public record WorkspaceMemberRoleRequest(
        @NotNull WorkspaceRole role
) {
}
