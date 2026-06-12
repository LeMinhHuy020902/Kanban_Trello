package com.example.kanban_backend.dto.workspace;

import com.example.kanban_backend.domain.WorkspaceRole;

public record WorkspaceMemberResponse(Long userId, String email, String displayName, WorkspaceRole role) {
}
